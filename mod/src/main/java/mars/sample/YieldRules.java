package mars.sample;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Which block gives which survey sample (build spec 3.2), pure. The data is {@code
 * data/mars/samples/yields.json}: rules in order, the first that matches wins. A rule names a tool,
 * a target block category, optionally a category that must be near (within {@link #basaltRadius}
 * blocks) and optionally "open face" (bare rock with air above). A rule gives either a material or
 * a hint (no sample, and a line that says why). The glue maps a category to the block tag {@code
 * mars:sample_<category>}.
 */
public record YieldRules(int basaltRadius, int maxCarried, List<Rule> rules) {

  /** The two tools that take samples. */
  public enum Tool {
    SCOOP,
    HAMMER;

    public static Tool of(String name) {
      for (Tool t : values()) {
        if (t.name().equalsIgnoreCase(name)) {
          return t;
        }
      }
      throw new IllegalStateException("unknown sampling tool \"" + name + "\"");
    }
  }

  /** One row of the table. Exactly one of {@code material} and {@code hint} is set. */
  public record Rule(
      Tool tool, String target, String near, boolean openFace, String material, String hint) {}

  /** What a use of a tool on a block comes to. */
  public record Decision(Kind kind, SampleMaterial material, String hintKey) {
    public enum Kind {
      /** A survey sample is made. */
      SAMPLE,
      /** No sample, with a line that says why. */
      HINT,
      /** Not a sampling target at all. */
      NOTHING
    }

    static final Decision NOTHING = new Decision(Kind.NOTHING, null, null);
  }

  /**
   * Decide what using {@code tool} on a block does. {@code categories} are the categories the block
   * belongs to; {@code nearby} says whether a block of a category stands within the basalt radius
   * (asked only when a rule needs it); {@code openFace} says the block has air above it.
   */
  public Decision decide(
      Tool tool, Set<String> categories, Predicate<String> nearby, boolean openFace) {
    for (Rule r : rules) {
      if (r.tool() != tool || !categories.contains(r.target())) {
        continue;
      }
      if (r.near() != null && !nearby.test(r.near())) {
        continue;
      }
      if (r.openFace() && !openFace) {
        continue;
      }
      if (r.material() != null) {
        return new Decision(Decision.Kind.SAMPLE, SampleMaterial.byId(r.material()), null);
      }
      return new Decision(Decision.Kind.HINT, null, r.hint());
    }
    return Decision.NOTHING;
  }

  /** The block tag (in the mars namespace) of a category: {@code mars:sample_<category>}. */
  public static String tagName(String category) {
    return "sample_" + category;
  }

  /** Every category the table mentions (each one is a block tag in the pack). */
  public Set<String> categories() {
    var out = new java.util.LinkedHashSet<String>();
    for (Rule r : rules) {
      out.add(r.target());
      if (r.near() != null) {
        out.add(r.near());
      }
    }
    return out;
  }

  public static YieldRules parse(JsonObject o, String file) {
    JsonArray arr =
        o.has("rules") && o.get("rules").isJsonArray() ? o.getAsJsonArray("rules") : null;
    if (arr == null || arr.isEmpty()) {
      throw new IllegalStateException(file + ": missing list \"rules\"");
    }
    int radius = integer(o, "basalt_radius", file);
    int max = integer(o, "max_carried", file);
    if (radius < 1 || radius > 16 || max < 1) {
      throw new IllegalStateException(
          file + ": basalt_radius must be 1 to 16 and max_carried >= 1");
    }
    List<Rule> rules = new ArrayList<>();
    for (var e : arr) {
      JsonObject r = e.getAsJsonObject();
      String material = opt(r, "material");
      String hint = opt(r, "hint");
      if ((material == null) == (hint == null)) {
        throw new IllegalStateException(file + ": each rule needs a material or a hint, not both");
      }
      if (material != null && SampleMaterial.byId(material) == null) {
        throw new IllegalStateException(file + ": unknown material \"" + material + "\"");
      }
      rules.add(
          new Rule(
              Tool.of(opt(r, "tool")),
              req(r, "target", file),
              opt(r, "near"),
              r.has("open_face") && r.get("open_face").getAsBoolean(),
              material,
              hint));
    }
    return new YieldRules(radius, max, List.copyOf(rules));
  }

  private static String opt(JsonObject o, String key) {
    return o.has(key) && o.get(key).isJsonPrimitive() ? o.get(key).getAsString() : null;
  }

  private static String req(JsonObject o, String key, String file) {
    String v = opt(o, key);
    if (v == null) {
      throw new IllegalStateException(file + ": missing text \"" + key + "\"");
    }
    return v;
  }

  private static int integer(JsonObject o, String key, String file) {
    if (!o.has(key)
        || !o.get(key).isJsonPrimitive()
        || !o.get(key).getAsJsonPrimitive().isNumber()) {
      throw new IllegalStateException(file + ": missing number \"" + key + "\"");
    }
    return o.get(key).getAsInt();
  }
}
