package mars.sample;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.saveddata.SavedData;

/** The Cairn field station and each player's accepted sample, stored with the planet. */
public final class SampleReturnData extends SavedData {
  private final Set<UUID> completed = new HashSet<>();
  private final Set<UUID> invited = new HashSet<>();
  private BlockPos bench;
  private BlockPos site;
  private BlockPos drySite;
  private BlockPos iceSite;
  private boolean stationReserve;
  private double reserveUnits;
  private final mars.station.StationEnergy energy = new mars.station.StationEnergy();
  private final Set<UUID> waterDelivered = new HashSet<>();

  public boolean stationSolar() {
    return energy.installed();
  }

  /** The solar pack's energy store and dust (slice W3). */
  public mars.station.StationEnergy energy() {
    return energy;
  }

  public boolean stationReserve() {
    return stationReserve;
  }

  /** Reserve pack charge in kWh. */
  public double reserveUnits() {
    return reserveUnits;
  }

  void installSolar() {
    energy.install();
    setDirty();
  }

  void installReserve(double units) {
    stationReserve = true;
    reserveUnits = units;
    setDirty();
  }

  void spendReserve(double units) {
    reserveUnits = Math.max(0.0, reserveUnits - units);
    setDirty();
  }

  public boolean waterDelivered(UUID player) {
    return waterDelivered.contains(player);
  }

  void deliverWater(UUID player) {
    if (waterDelivered.add(player)) {
      setDirty();
    }
  }

  private final Set<UUID> dryFiled = new HashSet<>();
  private final Set<UUID> iceFiled = new HashSet<>();

  public BlockPos drySite() {
    return drySite;
  }

  public BlockPos iceSite() {
    return iceSite;
  }

  void setCoreSite(BlockPos pos, boolean ice) {
    if (ice) {
      iceSite = pos;
    } else {
      drySite = pos;
    }
    setDirty();
  }

  public boolean dryFiled(UUID player) {
    return dryFiled.contains(player);
  }

  public boolean iceFiled(UUID player) {
    return iceFiled.contains(player);
  }

  void fileCore(UUID player, boolean ice) {
    if ((ice ? iceFiled : dryFiled).add(player)) {
      setDirty();
    }
  }

  public BlockPos bench() {
    return bench;
  }

  public BlockPos site() {
    return site;
  }

  public boolean completed(UUID player) {
    return completed.contains(player);
  }

  void setBench(BlockPos pos) {
    bench = pos;
    setDirty();
  }

  void setSite(BlockPos pos) {
    site = pos;
    setDirty();
  }

  boolean markInvited(UUID player) {
    if (!invited.add(player)) {
      return false;
    }
    setDirty();
    return true;
  }

  void complete(UUID player) {
    if (completed.add(player)) {
      setDirty();
    }
  }

  public static SampleReturnData load(CompoundTag tag, HolderLookup.Provider registries) {
    SampleReturnData out = new SampleReturnData();
    if (tag.contains("bench", Tag.TAG_LONG)) {
      out.bench = BlockPos.of(tag.getLong("bench"));
    }
    if (tag.contains("site", Tag.TAG_LONG)) {
      out.site = BlockPos.of(tag.getLong("site"));
    }
    if (tag.contains("drySite", Tag.TAG_LONG)) {
      out.drySite = BlockPos.of(tag.getLong("drySite"));
    }
    if (tag.contains("iceSite", Tag.TAG_LONG)) {
      out.iceSite = BlockPos.of(tag.getLong("iceSite"));
    }
    // Saves from before slice W3 have only the fitted flag: the pack is fitted with an empty store.
    out.energy.restore(
        new mars.station.StationEnergy.Saved(
            tag.getBoolean("stationSolar"),
            tag.getDouble("solarKwh"),
            tag.getDouble("solarDust"),
            tag.getBoolean("solarDustPartly")));
    out.stationReserve = tag.getBoolean("stationReserve");
    // getDouble reads the old int tag too.
    out.reserveUnits = out.stationReserve ? Math.max(0, tag.getDouble("reserveUnits")) : 0;
    readPlayers(tag, "waterDelivered", out.waterDelivered);
    readPlayers(tag, "dryFiled", out.dryFiled);
    readPlayers(tag, "iceFiled", out.iceFiled);
    readPlayers(tag, "completed", out.completed);
    readPlayers(tag, "invited", out.invited);
    return out;
  }

  private static void readPlayers(CompoundTag tag, String key, Set<UUID> players) {
    for (Tag id : tag.getList(key, Tag.TAG_STRING)) {
      try {
        players.add(UUID.fromString(id.getAsString()));
      } catch (IllegalArgumentException ignored) {
        // Ignore an invalid identity without abandoning the rest of the save.
      }
    }
  }

  @Override
  public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
    if (bench != null) {
      tag.putLong("bench", bench.asLong());
    }
    if (site != null) {
      tag.putLong("site", site.asLong());
    }
    if (drySite != null) {
      tag.putLong("drySite", drySite.asLong());
    }
    if (iceSite != null) {
      tag.putLong("iceSite", iceSite.asLong());
    }
    var solar = energy.toSaved();
    tag.putBoolean("stationSolar", solar.installed());
    tag.putDouble("solarKwh", solar.storedKwh());
    tag.putDouble("solarDust", solar.dustProgress());
    tag.putBoolean("solarDustPartly", solar.partly());
    tag.putBoolean("stationReserve", stationReserve);
    tag.putDouble("reserveUnits", reserveUnits);
    writePlayers(tag, "waterDelivered", waterDelivered);
    writePlayers(tag, "dryFiled", dryFiled);
    writePlayers(tag, "iceFiled", iceFiled);
    writePlayers(tag, "completed", completed);
    writePlayers(tag, "invited", invited);
    return tag;
  }

  private static void writePlayers(CompoundTag tag, String key, Set<UUID> players) {
    ListTag ids = new ListTag();
    players.stream().sorted().forEach(id -> ids.add(StringTag.valueOf(id.toString())));
    tag.put(key, ids);
  }
}
