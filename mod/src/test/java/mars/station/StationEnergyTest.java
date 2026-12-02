package mars.station;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import mars.TestData;
import mars.hazards.dust.PanelDustTuning;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Energy over time for the station pack (plan slice W3), with the real data files. */
class StationEnergyTest {
  /** A 5 s step of a 20 minute sol. */
  private static final double STEP = 5.0 / 1200.0;

  private static final double NO_DUST = Double.POSITIVE_INFINITY;
  private static StationParams p;
  private static PanelDustTuning dust;

  @BeforeAll
  static void load() throws Exception {
    p =
        StationParams.parse(
            JsonParser.parseString(
                    Files.readString(
                        TestData.data("field/water_station.json"), StandardCharsets.UTF_8))
                .getAsJsonObject(),
            "water_station.json");
    try (Reader r =
        Files.newBufferedReader(TestData.data("hazards/panel_dust.json"), StandardCharsets.UTF_8)) {
      dust = PanelDustTuning.parse(r, "panel_dust.json");
    }
  }

  private static StationEnergy fitted() {
    StationEnergy e = new StationEnergy();
    e.install();
    return e;
  }

  private static double run(StationEnergy e, double exposure, double cut, double sols) {
    long steps = Math.round(sols / STEP);
    for (long i = 0; i < steps; i++) {
      e.advance(p, dust, exposure, cut, STEP, NO_DUST);
    }
    return steps * STEP;
  }

  @Test
  void nothingIsMadeBeforeThePackIsFitted() {
    StationEnergy e = new StationEnergy();
    run(e, 1.0, 0, 3);
    assertEquals(0.0, e.storedKwh(), 0.0);
    assertFalse(e.takeBatch(p.batchKwh()));
  }

  @Test
  void aBatchNeedsStoredEnergy() {
    StationEnergy e = fitted();
    assertFalse(e.takeBatch(p.batchKwh()), "a fresh pack has made nothing yet");
    run(e, p.siteN().exposure(), 0, 0.5); // 0.9 kWh, under one batch
    assertFalse(e.takeBatch(p.batchKwh()));
    assertEquals(0.9, e.storedKwh(), 1e-6, "a refused batch spends nothing");
  }

  @Test
  void twoSolsAtSiteNGiveTheCalculatedBatchCount() {
    StationEnergy e = fitted();
    int batches = 0;
    for (long i = 0, n = Math.round(2.0 / STEP); i < n; i++) {
      e.advance(p, dust, p.siteN().exposure(), 0, STEP, NO_DUST);
      if (e.takeBatch(p.batchKwh())) {
        batches++;
      }
    }
    // Plan: 1 pack x 3 x 0.6 = 1.8 kWh per sol; 2 sols = 3.6 kWh = 1.8 batches of 2 kWh.
    double calc = 2.0 * p.solarPackKwhPerSol() * p.siteN().exposure() / p.batchKwh();
    assertEquals(1.8, calc, 1e-9);
    assertEquals(1, batches);
    assertTrue(Math.abs(batches - calc) <= 1.0);
    assertEquals(3.6 - 2.0, e.storedKwh(), 1e-6);
  }

  @Test
  void siteFMakesOneAndAHalfBatchesPerSol() {
    StationEnergy e = fitted();
    run(e, p.siteF().exposure(), 0, 1.0);
    assertEquals(3.0, e.storedKwh(), 1e-6);
  }

  @Test
  void dustStageFourMakesSixtyPercent() {
    StationEnergy e = fitted();
    e.restore(new StationEnergy.Saved(true, 0.0, 4.0, false));
    assertEquals(4, e.dustStage(dust));
    assertEquals(0.6, e.dustFraction(dust), 1e-9);
    assertEquals(p.solarPackKwhPerSol() * 1.0 * 0.6, e.outputPerSol(p, dust, 1.0, 0), 1e-9);
    run(e, 1.0, 0, 0.5);
    assertEquals(0.5 * 1.8, e.storedKwh(), 1e-6);
  }

  @Test
  void theStormCutsOutputInTheStepItStarts() {
    StationEnergy clean = fitted();
    StationEnergy storm = fitted();
    clean.advance(p, dust, 1.0, 0.0, STEP, NO_DUST);
    storm.advance(p, dust, 1.0, 0.6, STEP, NO_DUST);
    assertEquals(0.4, storm.storedKwh() / clean.storedKwh(), 1e-9);
    assertTrue(storm.storedKwh() > 0);
  }

  @Test
  void theStoreStopsAtTheReserveSize() {
    StationEnergy e = fitted();
    run(e, 1.0, 0, 5);
    assertEquals(p.reserveKwh(), e.storedKwh(), 1e-9);
  }

  @Test
  void aPausedClockMakesNothing() {
    StationEnergy e = fitted();
    e.advance(p, dust, 1.0, 0, 0.0, 3.0);
    assertEquals(0.0, e.storedKwh(), 0.0);
    assertEquals(0, e.dustStage(dust));
  }

  @Test
  void dustBuildsBrushCleansAndStormEndDeposits() {
    StationEnergy e = fitted();
    double interval = 1.0; // one stage per sol, for the test
    for (long i = 0, n = Math.round(2.0 / STEP); i < n; i++) {
      e.advance(p, dust, 1.0, 0, STEP, interval);
    }
    assertEquals(2, e.dustStage(dust));
    e.deposit(dust, 1);
    assertEquals(3, e.dustStage(dust));
    assertEquals(3, e.brush(dust));
    assertEquals(0, e.dustStage(dust));
    assertEquals(-1, e.brush(dust), "a clean pack is not brushed");
  }

  @Test
  void saveAndRestoreKeepEverything() {
    StationEnergy e = fitted();
    e.restore(new StationEnergy.Saved(true, 1.25, 2.5, true));
    StationEnergy back = new StationEnergy();
    back.restore(e.toSaved());
    assertEquals(e.toSaved(), back.toSaved());
    assertEquals(2, back.dustStage(dust));
  }
}
