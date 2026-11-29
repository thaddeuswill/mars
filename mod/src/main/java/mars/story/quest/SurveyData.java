package mars.story.quest;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import mars.quest.QuestState;
import mars.quest.StepStatus;
import mars.sample.SampleMaterial;
import mars.suitair.SuitAir;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * The survey job of one planet and each player's kit and suit air, saved with the planet's
 * dimension (build spec Q-1: the result is per planet, the kit and the air are per player). The
 * per-player map is keyed by UUID like the Landing's; the learning log never sees it. Read and
 * written on the server thread only. Cost: one map lookup per use; a few hundred bytes per player.
 *
 * <p>Schema 1. Slice S3 added three optional fields (siteAPlaced, a player's keeper number); an
 * older save reads them as false and 0, so no migration is needed.
 */
public final class SurveyData extends SavedData {
  static final String NAME = "mars_survey";
  static final int SCHEMA = 1;

  /** One player's kit ledger and suit air. */
  public static final class PlayerRec {
    /** The kit has been handed out to this player once. */
    public boolean kitIssued;

    public int reissues;

    /** Server tick of the last free re-issue, or -1. */
    public long lastReissueTick = -1;

    /** Created on first use with the tier size; null until then. */
    public SuitAir suit;

    /** The Keeper number on this planet (1, 2, 3 ...), or 0 until first needed. */
    public int keeper;
  }

  private final QuestState quest = new QuestState();
  private long landingDoneTick = -1;
  private boolean siteAPlaced;
  private final Map<UUID, PlayerRec> players = new LinkedHashMap<>();

  public static SurveyData get(ServerLevel level) {
    return level
        .getDataStorage()
        .computeIfAbsent(new SavedData.Factory<>(SurveyData::new, SurveyData::load), NAME);
  }

  /** The planet's quest state. Callers that change it must call {@link #setDirty()}. */
  public QuestState quest() {
    return quest;
  }

  public long landingDoneTick() {
    return landingDoneTick;
  }

  public void setLandingDoneTick(long tick) {
    landingDoneTick = tick;
    setDirty();
  }

  /** The player's record, created empty on first use. */
  public PlayerRec rec(UUID id) {
    setDirty();
    return players.computeIfAbsent(id, k -> new PlayerRec());
  }

  /**
   * The player's Keeper number on this planet: 1, 2, 3 in the order players first needed one. It is
   * the only player mark on a survey sample and in the learning events; it says nothing about who
   * the player is. Saved with the player's record.
   */
  public int keeperNumber(UUID id) {
    PlayerRec r = rec(id);
    if (r.keeper == 0) {
      int max = 0;
      for (PlayerRec o : players.values()) {
        max = Math.max(max, o.keeper);
      }
      r.keeper = max + 1;
    }
    return r.keeper;
  }

  /** True once Site A has been built in the world (once per planet). */
  public boolean siteAPlaced() {
    return siteAPlaced;
  }

  public void setSiteAPlaced(boolean placed) {
    siteAPlaced = placed;
    setDirty();
  }

  public int playerCount() {
    return players.size();
  }

  /** Test seam: drop a player's record. */
  public void forgetForTest(UUID id) {
    players.remove(id);
    setDirty();
  }

  /** Test seam: forget the whole job. */
  public void clearForTest() {
    quest.restore(new QuestState().toSaved());
    landingDoneTick = -1;
    siteAPlaced = false;
    players.clear();
    setDirty();
  }

  /** Test seam for the save round trip. */
  public static SurveyData loadForTest(CompoundTag tag, HolderLookup.Provider registries) {
    return load(tag, registries);
  }

  static SurveyData load(CompoundTag tag, HolderLookup.Provider registries) {
    SurveyData d = new SurveyData();
    CompoundTag q = tag.getCompound("quest");
    java.util.List<StepStatus> steps = new java.util.ArrayList<>();
    for (Tag s : q.getList("steps", Tag.TAG_STRING)) {
      steps.add(parse(StepStatus.class, s.getAsString(), StepStatus.PENDING));
    }
    java.util.List<QuestState.Result> results = new java.util.ArrayList<>();
    for (Tag t : q.getList("results", Tag.TAG_COMPOUND)) {
      CompoundTag r = (CompoundTag) t;
      String material = r.getString("material");
      if (SampleMaterial.byId(material) != null) {
        results.add(new QuestState.Result(material, r.getInt("collector"), r.getInt("sol")));
      }
    }
    d.quest.restore(
        new QuestState.Saved(
            steps,
            q.getBoolean("landingDone"),
            q.getBoolean("noteAnnounced"),
            q.getInt("dryCores"),
            q.getBoolean("iceConfirmed"),
            results));
    d.landingDoneTick = tag.contains("landingDoneTick") ? tag.getLong("landingDoneTick") : -1;
    d.siteAPlaced = tag.getBoolean("siteAPlaced");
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
      r.kitIssued = t.getBoolean("kitIssued");
      r.reissues = t.getInt("reissues");
      r.lastReissueTick = t.contains("lastReissue") ? t.getLong("lastReissue") : -1;
      r.keeper = Math.max(0, t.getInt("keeper"));
      if (t.contains("airCapacity")) {
        r.suit =
            SuitAir.fromSaved(
                new SuitAir.Saved(t.getDouble("airCapacity"), t.getDouble("airLeft")));
      }
      d.players.put(id, r);
    }
    return d;
  }

  private static <E extends Enum<E>> E parse(Class<E> type, String name, E fallback) {
    try {
      return Enum.valueOf(type, name);
    } catch (IllegalArgumentException e) {
      return fallback;
    }
  }

  @Override
  public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
    tag.putInt("schema", SCHEMA);
    var s = quest.toSaved();
    CompoundTag q = new CompoundTag();
    ListTag steps = new ListTag();
    s.steps().forEach(x -> steps.add(StringTag.valueOf(x.name())));
    q.put("steps", steps);
    q.putBoolean("landingDone", s.landingDone());
    q.putBoolean("noteAnnounced", s.noteAnnounced());
    q.putInt("dryCores", s.dryCores());
    q.putBoolean("iceConfirmed", s.iceConfirmed());
    ListTag results = new ListTag();
    for (QuestState.Result r : s.results()) {
      CompoundTag t = new CompoundTag();
      t.putString("material", r.material());
      t.putInt("collector", r.collector());
      t.putInt("sol", r.sol());
      results.add(t);
    }
    q.put("results", results);
    tag.put("quest", q);
    tag.putLong("landingDoneTick", landingDoneTick);
    tag.putBoolean("siteAPlaced", siteAPlaced);
    CompoundTag all = new CompoundTag();
    players.forEach(
        (id, r) -> {
          CompoundTag t = new CompoundTag();
          t.putBoolean("kitIssued", r.kitIssued);
          t.putInt("reissues", r.reissues);
          t.putLong("lastReissue", r.lastReissueTick);
          t.putInt("keeper", r.keeper);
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
