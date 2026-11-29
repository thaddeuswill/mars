package mars.story.quest;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import mars.suitair.SuitAirParams;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/**
 * The suit air numbers ({@code data/mars/suit_air.json}), loaded by the datapack reload. The holder
 * is replaced whole on a reload.
 */
public final class QuestDefinitions {
  public record Defs(SuitAirParams suitAir) {}

  private static volatile Defs current;

  private QuestDefinitions() {}

  public static boolean isLoaded() {
    return current != null;
  }

  public static Defs require() {
    Defs d = current;
    if (d == null) {
      throw new IllegalStateException("Mars quest data is not loaded yet.");
    }
    return d;
  }

  public static final class Listener extends SimplePreparableReloadListener<Defs> {
    private static final Gson GSON = new Gson();

    private static JsonObject read(ResourceManager manager, String path) {
      try (java.io.Reader r =
          manager.openAsReader(ResourceLocation.fromNamespaceAndPath("mars", path))) {
        return GSON.fromJson(r, JsonObject.class);
      } catch (java.io.IOException e) {
        throw new IllegalStateException("Cannot read data/mars/" + path, e);
      }
    }

    @Override
    protected Defs prepare(ResourceManager manager, ProfilerFiller profiler) {
      return new Defs(
          SuitAirParams.parse(read(manager, "suit_air.json"), "data/mars/suit_air.json"));
    }

    @Override
    protected void apply(Defs defs, ResourceManager manager, ProfilerFiller profiler) {
      current = defs;
    }
  }
}
