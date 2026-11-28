package mars.monitor.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Set;
import mars.TestData;
import mars.TestSims;
import mars.core.Guidance;
import mars.index.sim.Pace;
import mars.learning.LineRules;
import org.junit.jupiter.api.Test;

/** CR-F9 forecast wording and CR-T8 hiding for the storm and dust causes on the Power row. */
class StormRowTest {
  private static JsonObject lang() throws Exception {
    return JsonParser.parseString(
            Files.readString(
                TestData.pack().resolve("assets/mars/lang/en_us.json"), StandardCharsets.UTF_8))
        .getAsJsonObject();
  }

  @Test
  void theSunlightCutAndTheDustImpactAreHeldBackWhileSolarPowerIsAsked() throws Exception {
    LineRules rules =
        LineRules.parse(
            JsonParser.parseString(
                    Files.readString(TestData.data("monitor/lines.json"), StandardCharsets.UTF_8))
                .getAsJsonObject(),
            "lines.json");
    var sim = TestSims.withPanels(TestSims.hazardSim(Pace.STANDARD, 1), 1);
    sim.setPanelDust(1000L, 2, false, 0);
    assertTrue(sim.scheduleStorm(0.2, 0.75));
    sim.model().advanceSols(0.31);
    MonitorView raw = MonitorView.of(sim);
    assertTrue(raw.hasCause(MonitorView.STORM_ACTIVE));
    assertTrue(raw.hasCause(MonitorView.STORM_CUT));
    assertTrue(raw.hasCause(MonitorView.DUST_LINE));

    Set<String> asked = Set.of("mars:solar_power");
    MonitorView hidden = raw.hidingLines(k -> rules.visible(k, Guidance.STANDARD, asked));
    assertTrue(hidden.hasCause(MonitorView.STORM_ACTIVE), "the timing line stays");
    assertFalse(hidden.hasCause(MonitorView.STORM_CUT));
    assertFalse(hidden.hasCause(MonitorView.DUST_LINE));
    MonitorView shown = raw.hidingLines(k -> rules.visible(k, Guidance.STANDARD, Set.of()));
    assertTrue(shown.hasCause(MonitorView.STORM_CUT));
    assertTrue(shown.hasCause(MonitorView.DUST_LINE));
  }

  @Test
  void theWarningTextsDoNotGiveAwayTheForecast() throws Exception {
    JsonObject lang = lang();
    for (String key :
        List.of(
            "monitor.storm.expected", "log.storm.warn", "log.storm.remind", "log.storm.onset")) {
      String text = lang.get(key).getAsString().toLowerCase(java.util.Locale.ROOT);
      for (String banned : List.of("power", "solar", "sunlight", "panel", "dim", "less")) {
        assertFalse(text.contains(banned), key + " names '" + banned + "' (CR-F9)");
      }
    }
  }

  @Test
  void durationWordsAreShortAndPlural() {
    assertEquals("1 sol", Fmt.duration(1.0, 20));
    assertEquals("2 sols", Fmt.duration(2.0, 20));
    assertEquals("1.5 sols", Fmt.duration(1.5, 20));
    assertEquals("5 min", Fmt.duration(0.25, 20));
    assertEquals("10 min", Fmt.duration(0.5, 20));
    assertEquals("1 min", Fmt.duration(0.001, 20));
  }
}
