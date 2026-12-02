package mars.station;

import mars.hazards.dust.PanelDustModel;
import mars.hazards.dust.PanelDustTuning;

/**
 * Energy of the water station's solar pack over time (docs/design/water-station-plan.md 2.2 and
 * slice W3). The pack makes {@code rating x exposure x dust factor x (1 - storm cut)} kWh per sol;
 * the planet clock calls {@link #advance} once per simulation step, so the pack freezes with the
 * pause (I-3) and a batch can only start from energy already stored. The dust is the same model and
 * the same stage table as a grid panel ({@link PanelDustModel}, {@link PanelDustTuning}); the
 * station pack is one panel with its own progress. Pure Java: no Minecraft classes.
 *
 * <p>The store holds at most {@link StationParams#reserveKwh} (the station's reserve size, so no
 * new number). Cost: one small model object, one add and one multiply per step (every 5 s of play).
 */
public final class StationEnergy {
  /** Saved form (the world save stores these four values). */
  public record Saved(boolean installed, double storedKwh, double dustProgress, boolean partly) {}

  private static final long KEY = 0L;
  private static final double EPS = 1e-9;

  private boolean installed;
  private double stored;
  private double dustProgress;
  private boolean partly;

  public boolean installed() {
    return installed;
  }

  public void install() {
    installed = true;
  }

  public double storedKwh() {
    return stored;
  }

  private PanelDustModel model(PanelDustTuning t) {
    PanelDustModel m = new PanelDustModel(t.maxStage());
    m.restore(KEY, new PanelDustModel.Saved(dustProgress, partly));
    return m;
  }

  private void keep(PanelDustModel m) {
    PanelDustModel.Saved s = m.toSaved().get(KEY);
    dustProgress = s.progress();
    partly = s.partlyCleaned();
  }

  /** The dust stage of the pack, 0 (clean) to the table's maximum. */
  public int dustStage(PanelDustTuning t) {
    return model(t).stage(KEY);
  }

  /** Output fraction of the dust alone (0 to 1), from the shared stage table. */
  public double dustFraction(PanelDustTuning t) {
    PanelDustModel m = model(t);
    return t.outputFraction(m.stage(KEY), m.partlyCleaned(KEY));
  }

  /** kWh per sol the pack makes now (0 if not fitted). */
  public double outputPerSol(StationParams p, PanelDustTuning t, double exposure, double stormCut) {
    return installed ? p.solarPackKwhPerSol() * exposure * dustFraction(t) * (1.0 - stormCut) : 0.0;
  }

  /**
   * One simulation step of {@code dtSols}. Dust first (as the grid does), then the energy made with
   * the new dust stage and the storm cut of this same step. {@code dustIntervalSols} is the
   * planet's sols per dust stage (infinity for no dust). A pack that is not fitted does nothing.
   */
  public void advance(
      StationParams p,
      PanelDustTuning t,
      double exposure,
      double stormCut,
      double dtSols,
      double dustIntervalSols) {
    if (!installed) {
      return;
    }
    PanelDustModel m = model(t);
    m.advance(dtSols, dustIntervalSols);
    keep(m);
    double made = outputPerSol(p, t, exposure, stormCut) * dtSols;
    stored = Math.min(p.reserveKwh(), stored + made);
  }

  /** Storm-end deposit: {@code stages} more dust stages on the pack. */
  public void deposit(PanelDustTuning t, int stages) {
    if (!installed) {
      return;
    }
    PanelDustModel m = model(t);
    m.deposit(stages);
    keep(m);
  }

  /** The brush: back to clean. Returns the stage before, or -1 when the pack was already clean. */
  public int brush(PanelDustTuning t) {
    PanelDustModel m = model(t);
    if (!installed || (m.stage(KEY) == 0 && !m.partlyCleaned(KEY))) {
      return -1;
    }
    int before = m.clean(KEY);
    keep(m);
    return before;
  }

  /** Start a batch from stored solar energy only. False (and nothing spent) if not enough. */
  public boolean takeBatch(double batchKwh) {
    if (stored + EPS < batchKwh) {
      return false;
    }
    stored = Math.max(0.0, stored - batchKwh);
    return true;
  }

  public Saved toSaved() {
    return new Saved(installed, stored, dustProgress, partly);
  }

  public void restore(Saved s) {
    installed = s.installed();
    stored = Math.max(0.0, s.storedKwh());
    dustProgress = Math.max(0.0, s.dustProgress());
    partly = s.partly();
  }
}
