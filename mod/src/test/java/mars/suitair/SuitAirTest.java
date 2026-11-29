package mars.suitair;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import mars.TestData;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The suit air counter (build spec 2.3): units, warning thresholds, empty, refill. */
class SuitAirTest {
  private static SuitAirParams p;
  private static JsonObject life;

  private static JsonObject json(Path path) throws Exception {
    return JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8)).getAsJsonObject();
  }

  @BeforeAll
  static void load() throws Exception {
    p = SuitAirParams.parse(json(TestData.data("suit_air.json")), "suit_air.json");
    life = json(TestData.data("life_support.json"));
  }

  @Test
  void tiersReadLifeSupportAndOneUnitIsSixtySeconds() {
    assertEquals(60.0, p.unitSeconds());
    assertEquals(360.0, p.capacitySeconds(life.get("suitO2Tier1").getAsDouble()), "tier 1 = 6 min");
    assertEquals(
        600.0, p.capacitySeconds(life.get("suitO2Tier2").getAsDouble()), "tier 2 = 10 min");
  }

  @Test
  void warningThresholdsAtAHomeTimeOf28Seconds() {
    double home = p.homeSeconds(120.4); // 28.0 s at 4.3 blocks per second
    assertEquals(28.0, home, 1e-9);
    assertEquals(132.0, p.warn1At(home), 1e-9);
    assertEquals(73.0, p.warn2At(home), 1e-9);
    assertEquals(73.0, p.reserveSeconds(home), 1e-9);
  }

  @Test
  void countsDownOnlyOutside() {
    SuitAir a = new SuitAir(360);
    for (int i = 0; i < 100; i++) {
      a.tick(false, 1.0, 50, p);
    }
    assertEquals(360.0, a.secondsLeft(), 1e-9);
    for (int i = 0; i < 10; i++) {
      a.tick(true, 1.0, 50, p);
    }
    assertEquals(350.0, a.secondsLeft(), 1e-9);
  }

  @Test
  void warn1AtTheFormulaValueThenWarn2ThenEmptyOnce() {
    SuitAir a = new SuitAir(360);
    int warn1At = -1;
    int warn2At = -1;
    int emptyAt = -1;
    for (int t = 1; t <= 400; t++) {
      Alert al = a.tick(true, 1.0, 120.4, p);
      if (al == Alert.WARN1 && warn1At < 0) {
        warn1At = t;
      }
      if (al == Alert.WARN2 && warn2At < 0) {
        warn2At = t;
      }
      if (al == Alert.EMPTY) {
        assertEquals(-1, emptyAt, "EMPTY is said once");
        emptyAt = t;
      }
    }
    assertEquals(360 - 132, warn1At, "warn 1 when 132 s are left");
    assertEquals(360 - 73, warn2At, "warn 2 when 73 s are left");
    assertEquals(360, emptyAt);
  }

  @Test
  void aWarningRepeatsEveryThirtySecondsWhileItHolds() {
    SuitAir a = new SuitAir(360);
    int warn1s = 0;
    for (int t = 1; t <= 360 - 73 - 1; t++) {
      if (a.tick(true, 1.0, 120.4, p) == Alert.WARN1) {
        warn1s++;
      }
    }
    // From 132 s left down to 74 s left: at 132, 102 and 72 would be next; 132 and 102 here.
    assertEquals(2, warn1s);
  }

  @Test
  void walkingHomeLowersTheLevelAndInsideSaysNothing() {
    SuitAir a = new SuitAir(80);
    assertEquals(Alert.WARN2, a.tick(true, 1.0, 200, p), "far away with little air");
    assertEquals(SuitAir.Level.WARN2, a.level());
    a.tick(false, 1.0, 0, p);
    assertEquals(SuitAir.Level.NONE, a.level());
  }

  @Test
  void refillFillsTheTankAndRecallGivesOneUnit() {
    SuitAir a = new SuitAir(360);
    for (int i = 0; i < 400; i++) {
      a.tick(true, 1.0, 100, p);
    }
    assertTrue(a.empty());
    a.recall(p.recallRefillUnits() * p.unitSeconds());
    assertEquals(60.0, a.secondsLeft(), 1e-9);
    // The 90 s of extra air in the formula is absolute, so 59 s left always reads "turn back soon".
    assertEquals(Alert.WARN1, a.tick(true, 1.0, 5, p));
    a.refill(600);
    assertEquals(600.0, a.secondsLeft(), 1e-9);
    assertEquals(600.0, a.capacity(), 1e-9);
  }

  @Test
  void theSavedFormKeepsAirAndClampsBadValues() {
    SuitAir a = new SuitAir(360);
    a.tick(true, 100.0, 10, p);
    SuitAir b = SuitAir.fromSaved(a.toSaved());
    assertEquals(260.0, b.secondsLeft(), 1e-9);
    SuitAir odd = SuitAir.fromSaved(new SuitAir.Saved(-5, 9999));
    assertTrue(odd.secondsLeft() <= odd.capacity());
  }

  @Test
  void dataKeepsTheRecallAndRepeatNumbers() {
    assertEquals(1.0, p.recallRefillUnits());
    assertEquals(10, p.recallSlownessSeconds());
    assertEquals(30.0, p.repeatAfterSeconds());
    assertEquals(4.3, p.walkSpeed());
    assertTrue(p.requiresTankAir());
  }
}
