package mars.station;

/**
 * The layout check of the water station: daily supply and demand, the storm draw on the reserve,
 * the reserve margin and a verdict (docs/design/water-station-plan.md 2.3). A preview, never a
 * block: a layout that fails can still be built. Pure; all units are kWh and sols.
 */
public final class StationLayout {
  private StationLayout() {}

  /** The verdict word. Each also has a shape in the UI so colour is never the only cue. */
  public enum Verdict {
    HOLDS,
    THIN,
    FAILS
  }

  /** What the player chose or the site gave. */
  public record Input(
      double exposure,
      int packs,
      double rating,
      double dust,
      double batchesPerSol,
      double batchCost,
      double reserveKwh,
      double stormCut,
      double stormSols) {}

  /** The numbers shown to the player, in the order of the plan's table. */
  public record Result(
      double supplyPerSol,
      double demandPerSol,
      double dailyBalance,
      double stormDraw,
      double margin,
      Verdict verdict) {}

  public static Result check(Input in) {
    double supply = in.packs() * in.rating() * in.exposure() * in.dust();
    double demand = in.batchesPerSol() * in.batchCost();
    double draw =
        Math.max(0.0, demand * in.stormSols() - supply * (1.0 - in.stormCut()) * in.stormSols());
    double margin = in.reserveKwh() - draw;
    return new Result(
        supply, demand, supply - demand, draw, margin, verdict(margin, in.batchCost()));
  }

  /** Holds at or above one batch of margin, thin from 0 up to one batch, fails below 0. */
  public static Verdict verdict(double margin, double batchCost) {
    // A tiny tolerance so that 4.0 - 2.0 style sums that land on the boundary do not flip.
    double eps = 1e-9;
    if (margin < -eps) {
      return Verdict.FAILS;
    }
    return margin < batchCost - eps ? Verdict.THIN : Verdict.HOLDS;
  }
}
