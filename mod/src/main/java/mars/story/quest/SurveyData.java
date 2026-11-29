package mars.story.quest;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import mars.suitair.SuitAir;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Each player's suit air, saved with the planet's dimension. Keyed by UUID like the Landing's; the
 * learning log never sees it. Read and written on the server thread only. Cost: one map lookup per
 * use; a few bytes per player.
 *
 * <p>Schema 1, kept from slices S1 to S3 (the merge removed the survey job, so only the suit air is
 * read; the other fields an older save holds are ignored, never an error).
 */
public final class SurveyData extends SavedData {
  static final String NAME = "mars_survey";
  static final int SCHEMA = 1;

  /** One player's suit air. */
  public static final class PlayerRec {
    /** Created on first use with the tier size; null until then. */
    public SuitAir suit;
  }

  private final Map<UUID, PlayerRec> players = new LinkedHashMap<>();

  public static SurveyData get(ServerLevel level) {
    return level
        .getDataStorage()
        .computeIfAbsent(new SavedData.Factory<>(SurveyData::new, SurveyData::load), NAME);
  }

  /** The player's record, created empty on first use. */
  public PlayerRec rec(UUID id) {
    setDirty();
    return players.computeIfAbsent(id, k -> new PlayerRec());
  }

  public int playerCount() {
    return players.size();
  }

  /** Test seam: drop a player's record. */
  public void forgetForTest(UUID id) {
    players.remove(id);
    setDirty();
  }

  /** Test seam for the save round trip. */
  public static SurveyData loadForTest(CompoundTag tag, HolderLookup.Provider registries) {
    return load(tag, registries);
  }

  static SurveyData load(CompoundTag tag, HolderLookup.Provider registries) {
    SurveyData d = new SurveyData();
    CompoundTag all = tag.getCompound("players");
    for (String key : all.getAllKeys()) {
      UUID id;
      try {
        id = UUID.fromString(key);
      } catch (IllegalArgumentException e) {
        continue;
      }
      CompoundTag t = all.getCompound(key);
      PlayerRec r = new PlayerRec();
      if (t.contains("airCapacity")) {
        r.suit =
            SuitAir.fromSaved(
                new SuitAir.Saved(t.getDouble("airCapacity"), t.getDouble("airLeft")));
      }
      d.players.put(id, r);
    }
    return d;
  }

  @Override
  public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
    tag.putInt("schema", SCHEMA);
    CompoundTag all = new CompoundTag();
    players.forEach(
        (id, r) -> {
          CompoundTag t = new CompoundTag();
          if (r.suit != null) {
            t.putDouble("airCapacity", r.suit.capacity());
            t.putDouble("airLeft", r.suit.secondsLeft());
          }
          all.put(id.toString(), t);
        });
    tag.put("players", all);
    return tag;
  }
}
