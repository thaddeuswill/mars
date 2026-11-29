package mars.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import mars.TestData;
import org.junit.jupiter.api.Test;

class ShaderOverlayTest {
  private static final double[] STEPS = {0.6, 5, 15, 30, 75};

  private static SkyKeyframes kf() throws Exception {
    return SkyKeyframes.parse(
        JsonParser.parseString(
                Files.readString(TestData.pack().resolve("assets/mars/keyframes/sky.json")))
            .getAsJsonObject());
  }

  @Test
  void tintAlphaRisesWithPressureAndStaysInTheBand() {
    double last = 0;
    for (double kpa = 0.1; kpa < 200; kpa *= 1.05) {
      for (double storm : new double[] {0, 0.5, 1}) {
        double a = ShaderOverlay.tintAlpha(kpa, storm);
        assertTrue(a >= ShaderOverlay.TINT_MIN && a <= ShaderOverlay.TINT_MAX, "alpha " + a);
      }
      double calm = ShaderOverlay.tintAlpha(kpa, 0);
      assertTrue(calm >= last - 1e-12, "monotonic with pressure at " + kpa);
      last = calm;
    }
    assertEquals(0.06, ShaderOverlay.tintAlpha(0.6, 0), 1e-9);
    assertEquals(0.12, ShaderOverlay.tintAlpha(75, 0), 1e-9);
    assertTrue(ShaderOverlay.tintAlpha(30, 1) > ShaderOverlay.tintAlpha(30, 0));
  }

  @Test
  void badInputsGiveTheLowestAlphaNotAnException() {
    assertEquals(0.06, ShaderOverlay.tintAlpha(Double.NaN, Double.NaN), 1e-9);
    assertEquals(0.06, ShaderOverlay.tintAlpha(-5, -1), 1e-9);
    assertEquals(0.14, ShaderOverlay.tintAlpha(1e9, 9), 1e-9);
  }

  @Test
  void eachPressureStepGivesADifferentTintColour() throws Exception {
    SkyKeyframes k = kf();
    int prev = -1;
    for (double kpa : STEPS) {
      ShaderOverlay.Params p = ShaderOverlay.compute(k.sample(kpa), kpa, 0, 1);
      assertNotEquals(prev, p.tintRgb(), "tint differs at " + kpa);
      prev = p.tintRgb();
    }
  }

  @Test
  void hazeStaysBoundedAndAStormAddsHaze() throws Exception {
    SkyKeyframes k = kf();
    for (double kpa : STEPS) {
      SkyKeyframes.Look calm = k.sample(kpa);
      double h0 = ShaderOverlay.compute(calm, kpa, 0, 1).hazeAlpha();
      double h1 = ShaderOverlay.compute(k.withStorm(calm, 1, 0), kpa, 1, 1).hazeAlpha();
      assertTrue(h0 > 0 && h0 <= 0.5 && h1 <= 0.5, "bounded at " + kpa);
      assertTrue(h1 > h0, "storm increases haze at " + kpa);
    }
  }

  @Test
  void nightDarkensTheColoursTowardTheNightColour() throws Exception {
    SkyKeyframes.Look look = kf().sample(30);
    ShaderOverlay.Params night = ShaderOverlay.compute(look, 30, 0, 0);
    assertEquals(look.night(), night.tintRgb());
    assertEquals(look.night(), night.hazeRgb());
  }

  @Test
  void drawRules() {
    for (ShaderOverlay.Mode m : ShaderOverlay.Mode.values()) {
      assertFalse(ShaderOverlay.shouldDraw(m, true, false, false), "never off Mars: " + m);
      assertFalse(ShaderOverlay.shouldDraw(m, true, true, true), "never in a screen: " + m);
    }
    assertFalse(ShaderOverlay.shouldDraw(ShaderOverlay.Mode.OFF, true, true, false));
    assertTrue(ShaderOverlay.shouldDraw(ShaderOverlay.Mode.ON, false, true, false));
    assertFalse(ShaderOverlay.shouldDraw(ShaderOverlay.Mode.AUTO, false, true, false));
    assertTrue(ShaderOverlay.shouldDraw(ShaderOverlay.Mode.AUTO, true, true, false));
  }

  @Test
  void modeParsing() {
    assertEquals(ShaderOverlay.Mode.ON, ShaderOverlay.Mode.parse(" On "));
    assertEquals(ShaderOverlay.Mode.OFF, ShaderOverlay.Mode.parse("OFF"));
    assertEquals(ShaderOverlay.Mode.AUTO, ShaderOverlay.Mode.parse("auto"));
    assertEquals(ShaderOverlay.Mode.AUTO, ShaderOverlay.Mode.parse("banana"));
    assertEquals(ShaderOverlay.Mode.AUTO, ShaderOverlay.Mode.parse(null));
  }

  @Test
  void argbPacksAlpha() {
    assertEquals(0x1FABCDEF, ShaderOverlay.argb(0xABCDEF, 0.12));
    assertEquals(0x00ABCDEF, ShaderOverlay.argb(0xABCDEF, -1));
    assertEquals(0xFFABCDEF, ShaderOverlay.argb(0xABCDEF, 2));
  }
}
