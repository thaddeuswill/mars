package mars.station;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import mars.TestData;
import org.junit.jupiter.api.Test;

/** The station data file against the balance sheet 2f (AGENTS.md rule 7) and the plan's rules. */
class StationDataTest {
  private static JsonObject json() throws Exception {
    return JsonParser.parseString(
            Files.readString(TestData.data("field/water_station.json"), StandardCharsets.UTF_8))
        .getAsJsonObject();
  }

  private static StationParams params() throws Exception {
    return StationParams.parse(json(), "water_station.json");
  }

  private static String sheet() throws Exception {
    return Files.readString(
        TestData.pack().resolve("../docs/design/balance-sheet.md").normalize(),
        StandardCharsets.UTF_8);
  }

  private static String row(String start) throws Exception {
    return sheet()
        .lines()
        .filter(l -> l.startsWith(start))
        .findFirst()
        .orElseThrow(() -> new AssertionError("balance sheet 2f has no row '" + start + "'"));
  }

  private static String n(double v) {
    return v == Math.rint(v) ? Long.toString((long) v) : Double.toString(v);
  }

  @Test
  void sheetRowsMatchTheData() throws Exception {
    StationParams p = params();
    assertTrue(
        row("| Field solar pack rating")
            .contains("| " + n(p.solarPackKwhPerSol()) + " kWh per sol"));
    assertTrue(row("| Batch size").contains("| " + n(p.batchLitres()) + " L"));
    assertTrue(row("| Batch energy").contains("| " + n(p.batchKwh()) + " kWh"));
    assertTrue(row("| Reserve pack").contains("| " + n(p.reserveKwh()) + " kWh"));
    assertTrue(row("| Carry limit").contains("| " + p.carryLimit() + " canisters"));
    assertTrue(row("| Delivery target").contains("| " + n(p.targetLitres()) + " L"));
    assertTrue(row("| Plan tolerance").contains("| " + n(p.tolerance() * 100) + " %"));
    assertTrue(
        row("| Site N exposure")
            .contains("| " + String.format("%.1f", p.siteN().exposure()) + " |"));
    assertTrue(row("| Site N exposure").contains(n(p.siteN().distanceBlocks()) + " blocks"));
    assertTrue(
        row("| Site F exposure")
            .contains("| " + String.format("%.1f", p.siteF().exposure()) + " |"));
    assertTrue(row("| Site F exposure").contains(n(p.siteF().distanceBlocks()) + " blocks"));
  }

  @Test
  void everyNumberCarriesASourceAndIsMarkedInvented() throws Exception {
    JsonObject o = json();
    for (String k :
        new String[] {
          "solar_pack_kwh_per_sol",
          "batch_litres",
          "batch_kwh",
          "reserve_kwh",
          "carry_limit",
          "target_litres",
          "tolerance"
        }) {
      String src = o.getAsJsonObject(k).get("source").getAsString();
      assertTrue(src.startsWith("INVENTED"), k + " source must say INVENTED");
    }
    for (String s : new String[] {"N", "F"}) {
      String src = o.getAsJsonObject("sites").getAsJsonObject(s).get("source").getAsString();
      assertTrue(src.contains("INVENTED"), "site " + s);
    }
  }

  @Test
  void planArithmeticFollowsFromTheData() throws Exception {
    StationParams p = params();
    // Plan 2.1: site supplies with one pack.
    assertEquals(1.8, p.solarPackKwhPerSol() * p.siteN().exposure(), 1e-9);
    assertEquals(3.0, p.solarPackKwhPerSol() * p.siteF().exposure(), 1e-9);
    // Plan 2.2: the reserve is two batches; 3 canisters of 20 L are the 60 L target.
    assertEquals(2 * p.batchKwh(), p.reserveKwh(), 1e-9);
    assertEquals(p.targetLitres(), 3 * p.batchLitres(), 1e-9);
  }

  @Test
  void carryLimitMatchesTheItem() throws Exception {
    assertEquals(params().carryLimit(), mars.sample.WaterCanister.CARRY_LIMIT);
  }

  @Test
  void playerTextNamesTheDataNumbers() throws Exception {
    JsonObject lang =
        JsonParser.parseString(
                Files.readString(
                    TestData.pack().resolve("assets/mars/lang/en_us.json"), StandardCharsets.UTF_8))
            .getAsJsonObject();
    StationParams p = params();
    assertTrue(
        lang.get("field_water.reserve_ready").getAsString().contains(n(p.reserveKwh()) + " kWh"));
    assertTrue(
        lang.get("item.mars.water_canister.tooltip")
            .getAsString()
            .contains(n(p.batchLitres()) + " liters"));
    assertTrue(
        lang.get("item.mars.water_canister.note")
            .getAsString()
            .startsWith("Game invention, not real"));
  }
}
