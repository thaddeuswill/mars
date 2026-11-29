package mars.story.quest;

import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.Event;

/**
 * A survey sample was taken or read at the bench, posted on the NeoForge bus for the learning log
 * (Codex, {@code mars/learning}). {@code type} is "sample_collected" or "sample_analysed". It
 * carries the material id, the site as an offset from the home airlock rounded to 10 blocks, the
 * sol and the Keeper number. No name, no account id, no free text (build spec 3.3).
 */
public class SampleEvent extends Event {
  private final ServerLevel level;
  private final String type;
  private final String material;
  private final int east;
  private final int south;
  private final int sol;
  private final int collector;

  public SampleEvent(
      ServerLevel level,
      String type,
      String material,
      int east,
      int south,
      int sol,
      int collector) {
    this.level = level;
    this.type = type;
    this.material = material;
    this.east = east;
    this.south = south;
    this.sol = sol;
    this.collector = collector;
  }

  public ServerLevel level() {
    return level;
  }

  public String type() {
    return type;
  }

  public String material() {
    return material;
  }

  public int east() {
    return east;
  }

  public int south() {
    return south;
  }

  public int sol() {
    return sol;
  }

  public int collector() {
    return collector;
  }
}
