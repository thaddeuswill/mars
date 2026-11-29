package mars.quest;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;

/**
 * The quest's data ({@code data/mars/quests/first_sample.json}): the numbers and sites the rules
 * read. Sites are offsets in blocks from the dome's floor corner (the {@code StarterDome} origin);
 * they are INVENTED and not built until slices S3 and S4. Pure.
 */
public record QuestDef(
    String id,
    String titleKey,
    int requestDelaySeconds,
    boolean requiresGreenhouseRepair,
    String questMaterial,
    int maxAttempts,
    int guidedAfterDry,
    int reissueCooldownSeconds,
    List<Site> sites) {

  /** A place in the world, relative to the dome origin, with the radius that counts as arrived. */
  public record Site(String id, int dx, int dz, int radius) {}

  public Site site(String siteId) {
    for (Site s : sites) {
      if (s.id().equals(siteId)) {
        return s;
      }
    }
    return null;
  }

  public static QuestDef parse(JsonObject o, String file) {
    JsonArray steps = array(o, "steps", file);
    if (steps.size() != QuestStep.values().length) {
      throw new IllegalStateException(file + ": expected 8 steps, found " + steps.size());
    }
    for (int i = 0; i < steps.size(); i++) {
      JsonObject s = steps.get(i).getAsJsonObject();
      QuestStep expected = QuestStep.of(i + 1);
      if (!expected.id().equals(text(s, "id", file))
          || !expected.textKey().equals(text(s, "key", file))) {
        throw new IllegalStateException(file + ": step " + (i + 1) + " must be " + expected.id());
      }
    }
    List<Site> sites = new ArrayList<>();
    for (var e : array(o, "sites", file)) {
      JsonObject s = e.getAsJsonObject();
      sites.add(
          new Site(
              text(s, "id", file), integer(s, "dx", file), integer(s, "dz", file), pos(s, file)));
    }
    int max = integer(o, "max_attempts", file);
    int guided = integer(o, "guided_after_dry", file);
    if (max < 1 || guided < 1 || guided >= max) {
      throw new IllegalStateException(file + ": need 1 <= guided_after_dry < max_attempts");
    }
    return new QuestDef(
        text(o, "id", file),
        text(o, "title_key", file),
        integer(o, "request_delay_seconds", file),
        bool(o, "requires_greenhouse_repair", file),
        text(o, "quest_material", file),
        max,
        guided,
        integer(o, "reissue_cooldown_seconds", file),
        List.copyOf(sites));
  }

  private static int pos(JsonObject s, String file) {
    int r = integer(s, "radius", file);
    if (r < 1) {
      throw new IllegalStateException(file + ": site radius must be positive");
    }
    return r;
  }

  private static JsonArray array(JsonObject o, String key, String file) {
    if (!o.has(key) || !o.get(key).isJsonArray()) {
      throw new IllegalStateException(file + ": missing list \"" + key + "\"");
    }
    return o.getAsJsonArray(key);
  }

  private static String text(JsonObject o, String key, String file) {
    if (!o.has(key)
        || !o.get(key).isJsonPrimitive()
        || !o.get(key).getAsJsonPrimitive().isString()) {
      throw new IllegalStateException(file + ": missing text \"" + key + "\"");
    }
    return o.get(key).getAsString();
  }

  private static int integer(JsonObject o, String key, String file) {
    if (!o.has(key)
        || !o.get(key).isJsonPrimitive()
        || !o.get(key).getAsJsonPrimitive().isNumber()) {
      throw new IllegalStateException(file + ": missing number \"" + key + "\"");
    }
    return o.get(key).getAsInt();
  }

  private static boolean bool(JsonObject o, String key, String file) {
    if (!o.has(key)
        || !o.get(key).isJsonPrimitive()
        || !o.get(key).getAsJsonPrimitive().isBoolean()) {
      throw new IllegalStateException(file + ": missing true/false \"" + key + "\"");
    }
    return o.get(key).getAsBoolean();
  }
}
