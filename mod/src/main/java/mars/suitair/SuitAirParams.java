package mars.suitair;

import com.google.gson.JsonObject;

/**
 * The numbers of the suit air counter ({@code data/mars/suit_air.json}), all INVENTED game rules.
 * One unit is {@code unitSeconds} outside; the tier sizes in units come from {@code
 * life_support.json} ({@code suitO2Tier1}, {@code suitO2Tier2}) and are never copied here. Pure.
 */
public record SuitAirParams(
    double unitSeconds,
    double walkSpeed,
    double warn1Multiplier,
    double warn1ExtraSeconds,
    double warn2ExtraSeconds,
    double repeatAfterSeconds,
    double recallRefillUnits,
    int recallSlownessSeconds,
    boolean requiresTankAir) {

  /** The size of a suit tank in seconds for a tier size in units. */
  public double capacitySeconds(double tierUnits) {
    return tierUnits * unitSeconds;
  }

  /** Seconds to walk {@code blocks} home at the data walking speed. */
  public double homeSeconds(double blocks) {
    return Math.max(0.0, blocks) / walkSpeed;
  }

  /** Air at or below which "turn back soon" shows. */
  public double warn1At(double homeSeconds) {
    return warn1Multiplier * homeSeconds + warn1ExtraSeconds;
  }

  /** Air at or below which "turn back now" shows. */
  public double warn2At(double homeSeconds) {
    return homeSeconds + warn2ExtraSeconds;
  }

  /** The reserve line drawn on the bar: the walk home plus the last seconds. */
  public double reserveSeconds(double homeSeconds) {
    return warn2At(homeSeconds);
  }

  public static SuitAirParams parse(JsonObject o, String file) {
    JsonObject w1 = obj(o, "warn1", file);
    JsonObject w2 = obj(o, "warn2", file);
    JsonObject recall = obj(o, "recall", file);
    SuitAirParams p =
        new SuitAirParams(
            num(o, "unit_seconds", file),
            num(o, "walk_speed_blocks_per_second", file),
            num(w1, "multiplier", file),
            num(w1, "extra_seconds", file),
            num(w2, "extra_seconds", file),
            num(o, "repeat_after_seconds", file),
            num(recall, "refill_units", file),
            (int) num(recall, "slowness_seconds", file),
            o.has("refill_needs_tank_air") && o.get("refill_needs_tank_air").getAsBoolean());
    if (p.unitSeconds <= 0 || p.walkSpeed <= 0 || p.repeatAfterSeconds <= 0) {
      throw new IllegalStateException(file + ": unit, speed and repeat must be positive");
    }
    return p;
  }

  private static JsonObject obj(JsonObject o, String key, String file) {
    if (!o.has(key) || !o.get(key).isJsonObject()) {
      throw new IllegalStateException(file + ": missing object \"" + key + "\"");
    }
    return o.getAsJsonObject(key);
  }

  private static double num(JsonObject o, String key, String file) {
    if (!o.has(key)
        || !o.get(key).isJsonPrimitive()
        || !o.get(key).getAsJsonPrimitive().isNumber()) {
      throw new IllegalStateException(file + ": missing number \"" + key + "\"");
    }
    return o.get(key).getAsDouble();
  }
}
