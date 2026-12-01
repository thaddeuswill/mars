package mars.station;

import com.google.gson.JsonObject;

/**
 * The ratings of the water station ({@code data/mars/field/water_station.json}), all INVENTED game
 * balance (see the {@code source} field of each value). Pure.
 */
public record StationParams(
    double solarPackKwhPerSol,
    double batchLitres,
    double batchKwh,
    double reserveKwh,
    int carryLimit,
    double targetLitres,
    double tolerance,
    Site siteN,
    Site siteF) {

  /** One station site. */
  public record Site(String name, double exposure, double distanceBlocks) {}

  public static StationParams parse(JsonObject o, String file) {
    JsonObject sites = obj(o, "sites", file);
    return new StationParams(
        value(o, "solar_pack_kwh_per_sol", file),
        value(o, "batch_litres", file),
        value(o, "batch_kwh", file),
        value(o, "reserve_kwh", file),
        (int) value(o, "carry_limit", file),
        value(o, "target_litres", file),
        value(o, "tolerance", file),
        site(obj(sites, "N", file), file),
        site(obj(sites, "F", file), file));
  }

  private static Site site(JsonObject s, String file) {
    return new Site(
        str(s, "name", file), num(s, "exposure", file), num(s, "distance_blocks", file));
  }

  private static double value(JsonObject o, String key, String file) {
    JsonObject v = obj(o, key, file);
    if (!v.has("source") || v.get("source").getAsString().isBlank()) {
      throw new IllegalStateException(file + ": '" + key + "' has no source");
    }
    return num(v, "value", file);
  }

  private static JsonObject obj(JsonObject o, String key, String file) {
    if (!o.has(key) || !o.get(key).isJsonObject()) {
      throw new IllegalStateException(file + ": missing object '" + key + "'");
    }
    return o.getAsJsonObject(key);
  }

  private static double num(JsonObject o, String key, String file) {
    if (!o.has(key) || !o.get(key).isJsonPrimitive()) {
      throw new IllegalStateException(file + ": missing number '" + key + "'");
    }
    return o.get(key).getAsDouble();
  }

  private static String str(JsonObject o, String key, String file) {
    if (!o.has(key)) {
      throw new IllegalStateException(file + ": missing text '" + key + "'");
    }
    return o.get(key).getAsString();
  }
}
