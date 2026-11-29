package mars.machines;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.Reader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What the Assembly Bench builds and what it costs, read from {@code data/mars/recipe_costs.json}
 * (the single source of machine costs). Pure Java: parsing only. A recipe is the result item id,
 * the counted stacks it takes (item id to count) and the standard-pace counts only: classroom
 * counts are data for a later switch and are never read here.
 */
public record BenchCosts(List<Recipe> recipes) {
  /** One bench recipe: result id and counted inputs (material item id to count). */
  public record Recipe(String result, Map<String, Integer> inputs) {}

  public static BenchCosts parse(Reader reader, String source) {
    JsonObject o = JsonParser.parseReader(reader).getAsJsonObject();
    JsonObject mats = o.getAsJsonObject("materials");
    JsonObject items = o.getAsJsonObject("items");
    JsonArray bench = o.getAsJsonArray("benchRecipes");
    if (bench == null || bench.isEmpty()) {
      throw new IllegalArgumentException(source + ": benchRecipes must not be empty");
    }
    List<Recipe> out = new ArrayList<>();
    for (var idEl : bench) {
      String id = idEl.getAsString();
      JsonObject item = items.getAsJsonObject(id);
      if (item == null) {
        throw new IllegalArgumentException(source + ": no cost for " + id);
      }
      Map<String, Integer> in = new LinkedHashMap<>();
      JsonObject std = item.getAsJsonObject("standard");
      for (String key : std.keySet()) {
        int n = std.get(key).getAsInt();
        if (n > 0) {
          in.merge(mats.get(key).getAsString(), n, Integer::sum);
        }
      }
      JsonObject parts = item.getAsJsonObject("parts");
      if (parts != null) {
        for (String key : parts.keySet()) {
          in.merge(key, parts.get(key).getAsInt(), Integer::sum);
        }
      }
      out.add(new Recipe(id, in));
    }
    return new BenchCosts(List.copyOf(out));
  }
}
