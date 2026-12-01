package mars.station;

import static org.junit.jupiter.api.Assertions.assertEquals;

import mars.station.StationLayout.Input;
import mars.station.StationLayout.Result;
import mars.station.StationLayout.Verdict;
import org.junit.jupiter.api.Test;

/**
 * Every worked row of docs/design/water-station-plan.md 2.3 (storm 0.75 sol, cut 0.6, 1 batch per
 * sol, 2 kWh per batch, rating 3), plus the verdict boundaries.
 */
class StationLayoutTest {
  private static final double EPS = 1e-9;

  private static Input layout(double exposure, int packs, double dust, double reserve) {
    return new Input(exposure, packs, 3.0, dust, 1.0, 2.0, reserve, 0.6, 0.75);
  }

  private static void row(
      Result r, double s, double d, double balance, double draw, double margin, Verdict v) {
    assertEquals(s, r.supplyPerSol(), EPS, "supply");
    assertEquals(d, r.demandPerSol(), EPS, "demand");
    assertEquals(balance, r.dailyBalance(), EPS, "daily balance");
    assertEquals(draw, r.stormDraw(), EPS, "storm draw");
    assertEquals(margin, r.margin(), EPS, "margin");
    assertEquals(v, r.verdict());
  }

  @Test
  void rowSiteN_onePack() {
    row(StationLayout.check(layout(0.6, 1, 1.0, 4)), 1.8, 2.0, -0.2, 0.96, 3.04, Verdict.HOLDS);
  }

  @Test
  void rowSiteN_twoPacks() {
    row(StationLayout.check(layout(0.6, 2, 1.0, 4)), 3.6, 2.0, 1.6, 0.42, 3.58, Verdict.HOLDS);
  }

  @Test
  void rowSiteF_onePack() {
    row(StationLayout.check(layout(1.0, 1, 1.0, 4)), 3.0, 2.0, 1.0, 0.60, 3.40, Verdict.HOLDS);
  }

  @Test
  void rowSiteN_reserveNotRecharged_fails() {
    row(StationLayout.check(layout(0.6, 1, 1.0, 0)), 1.8, 2.0, -0.2, 0.96, -0.96, Verdict.FAILS);
  }

  @Test
  void rowSiteF_dustStage4() {
    row(StationLayout.check(layout(1.0, 1, 0.6, 4)), 1.8, 2.0, -0.2, 0.96, 3.04, Verdict.HOLDS);
  }

  @Test
  void stormDrawIsNeverNegative() {
    // Plenty of sun: supply 9 x 0.4 x 0.75 = 2.7 beats demand 1.5, so no draw and margin = reserve.
    Result r = StationLayout.check(layout(1.0, 3, 1.0, 4));
    assertEquals(0.0, r.stormDraw(), EPS);
    assertEquals(4.0, r.margin(), EPS);
  }

  @Test
  void verdictBoundaries() {
    assertEquals(Verdict.FAILS, StationLayout.verdict(-0.01, 2.0));
    assertEquals(Verdict.THIN, StationLayout.verdict(0.0, 2.0), "M = 0 is thin, not fails");
    assertEquals(Verdict.THIN, StationLayout.verdict(1.99, 2.0));
    assertEquals(Verdict.HOLDS, StationLayout.verdict(2.0, 2.0), "M = one batch cost holds");
    assertEquals(Verdict.HOLDS, StationLayout.verdict(3.04, 2.0));
  }

  @Test
  void boundaryThroughTheFullCheck() {
    // Reserve exactly equal to the draw gives margin 0: thin. Reserve = draw + one batch: holds.
    double draw = StationLayout.check(layout(0.6, 1, 1.0, 0)).stormDraw();
    assertEquals(Verdict.THIN, StationLayout.check(layout(0.6, 1, 1.0, draw)).verdict());
    assertEquals(Verdict.HOLDS, StationLayout.check(layout(0.6, 1, 1.0, draw + 2.0)).verdict());
  }
}
