package mars.planets;

import mars.core.Planets;
import mars.index.IndexDefinitions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Finds a level's planet and routes machine place/remove events to it (ARCHITECTURE.md 1.3, 6). A
 * level is a planet when its dimension is in the {@code mars} namespace. No state is kept here: the
 * data lives in the level's saved data.
 */
public final class PlanetManager {
  private static final Logger LOG = LoggerFactory.getLogger("mars");

  /** Test seam, set only by the gameTestServer run configuration (docs/tech/stage2-plan.md §4). */
  private static final boolean ANY_LEVEL_IS_PLANET =
      Boolean.getBoolean("mars.selftest.anyLevelIsPlanet");

  private PlanetManager() {}

  public static boolean isPlanet(Level level) {
    return Planets.isPlanetNamespace(
        level.dimension().location().getNamespace(), ANY_LEVEL_IS_PLANET);
  }

  /** The planet's data, created from the start values on first use. Only call for planet levels. */
  public static PlanetData data(ServerLevel level) {
    return level
        .getDataStorage()
        .computeIfAbsent(
            PlanetData.factory(level.dimension().location().toString(), pace(level), seed(level)),
            PlanetData.NAME);
  }

  /** The world seed, which seeds each planet's storm schedule (with the planet's name). */
  public static long seed(ServerLevel level) {
    return level.getSeed();
  }

  /** This world's pace (standard or classroom, chosen by an operator; default standard). */
  public static mars.index.sim.Pace pace(ServerLevel level) {
    return PaceData.get(level.getServer()).pace(IndexDefinitions.require().pace());
  }

  /**
   * Switch the world's pace and rebuild every loaded planet on it. The planet's numbers, gates and
   * machines are kept; only the rates, group size, hold lengths and bypass switch change. Never
   * touches a threshold.
   */
  private static final java.time.format.DateTimeFormatter PACE_STAMP =
      java.time.format.DateTimeFormatter.ofPattern("HHmmss");

  public static void setPace(
      net.minecraft.server.MinecraftServer server,
      mars.index.sim.PaceConfig.Mode mode,
      Integer groupSize) {
    PaceData pd = PaceData.get(server);
    mars.index.sim.PaceConfig cfg = IndexDefinitions.require().pace();
    mars.index.sim.Pace pace = cfg.pace(mode, groupSize); // validates the group size first
    // Safety net (slice 9): a checkpoint of every planet before the pace changes, so a teacher who
    // picks the wrong mode can go back. Bounded by the normal checkpoint list (oldest dropped).
    Checkpoints.takeAll(
        server, "before_pace_" + java.time.LocalTime.now().format(PACE_STAMP), "pace-change");
    pd.set(mode, pace.groupSize());
    for (ServerLevel level : server.getAllLevels()) {
      if (isPlanet(level)) {
        String id = level.dimension().location().toString();
        PlanetData rebuilt =
            PlanetData.fromState(id, data(level).sim().toState(), pace, seed(level));
        level.getDataStorage().set(PlanetData.NAME, rebuilt);
        rebuilt.setDirty();
      }
    }
  }

  /**
   * Self-test only: replace the level's planet with a fresh one, because the GameTest world keeps
   * its saved planet between runs and a latched gate cannot be undone. Refuses to run unless the
   * test seam property is on, so it can never reset a real planet.
   */
  public static PlanetData resetForSelfTest(ServerLevel level) {
    if (!ANY_LEVEL_IS_PLANET) {
      throw new IllegalStateException("resetForSelfTest is only for the GameTest server");
    }
    PlanetData fresh =
        PlanetData.factory(level.dimension().location().toString(), pace(level), seed(level))
            .constructor()
            .get();
    level.getDataStorage().set(PlanetData.NAME, fresh);
    fresh.setDirty();
    return fresh;
  }

  public static void machinePlaced(ServerLevel level, String type, BlockPos pos) {
    PlanetData d = data(level);
    if (d.sim().addMachine(type, pos.asLong())) {
      d.setDirty();
      MachineStateSync.sync(level, d.sim());
      LOG.info(
          "{} placed at {} in {}: {} on this planet",
          type,
          pos.toShortString(),
          level.dimension().location(),
          d.sim().machineCount(type));
    }
  }

  public static void machineRemoved(ServerLevel level, String type, BlockPos pos) {
    PlanetData d = data(level);
    if (d.sim().removeMachine(type, pos.asLong())) {
      d.setDirty();
      MachineStateSync.sync(level, d.sim());
      LOG.info(
          "{} removed at {} in {}: {} left",
          type,
          pos.toShortString(),
          level.dimension().location(),
          d.sim().machineCount(type));
    }
  }

  /**
   * May this player place the machine here? Survival players need every gate that unlocks it to
   * have latched. Creative players pass while the pace's creative bypass is on (standard; off in
   * classroom; logged). Not a planet: yes. On refusal the player is told why.
   */
  public static boolean placementAllowed(
      net.minecraft.world.level.Level level,
      net.minecraft.world.entity.player.Player player,
      String type) {
    if (!(level instanceof ServerLevel server) || !isPlanet(server)) {
      return true;
    }
    mars.gates.GateDef lock = data(server).sim().gates().lockedBy(type);
    if (lock == null) {
      return true;
    }
    if (player != null
        && player.isCreative()
        && data(server).sim().pace().creativeGateBypass()
        && mars.MarsServerConfig.CREATIVE_GATE_BYPASS.get()) {
      LOG.info(
          "{} placed {} in creative before gate {} (admin route)",
          player.getName().getString(),
          type,
          lock.id());
      return true;
    }
    if (player != null) {
      player.displayClientMessage(
          net.minecraft.network.chat.Component.translatable(
              "gate.locked.placement",
              net.minecraft.network.chat.Component.translatable(lock.nameKey())),
          true);
    }
    return false;
  }

  /** Tell every player on the planet about gates that latched since the last call. */
  public static void announceGates(ServerLevel level, PlanetData d) {
    for (String id : d.sim().drainNewlyLatched()) {
      mars.gates.GateDef def =
          d.sim().gates().defs().stream().filter(g -> g.id().equals(id)).findFirst().orElse(null);
      if (def == null) {
        continue;
      }
      LOG.info(
          "Gate {} latched on {} at sol {} (cause {})",
          id,
          level.dimension().location(),
          d.sim().model().sols(),
          d.sim().gates().state(id).cause());
      var name = net.minecraft.network.chat.Component.translatable(def.nameKey());
      for (var player : level.players()) {
        player.sendSystemMessage(
            net.minecraft.network.chat.Component.translatable("gate.reached", name));
        for (String m : def.unlocks()) {
          player.sendSystemMessage(
              net.minecraft.network.chat.Component.translatable(
                  "gate.unlocked",
                  net.minecraft.network.chat.Component.translatable(
                      "block." + m.replace(':', '.'))));
        }
      }
      GateCaches.onGateLatched(level, def);
      LearningService.onGateLatched(level, id);
      d.setDirty();
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new GateLatchedEvent(level, id));
    }
  }

  /**
   * A solar panel block now shows this dust state (placed, {@code /setblock}, or the game's own
   * sync write). The planet takes it when it disagrees with its own record.
   */
  public static void panelState(
      ServerLevel level, BlockPos pos, int stage, boolean partlyCleaned, double fraction) {
    PlanetData d = data(level);
    d.sim().setPanelDust(pos.asLong(), stage, partlyCleaned, fraction);
    d.setDirty();
  }

  /**
   * Write the planet's dust stage into a panel's block when it differs (a stage change in a loaded
   * chunk, or a chunk that has just loaded). Flag 2: tell clients, no neighbour updates.
   */
  static void syncPanelBlock(ServerLevel level, mars.hazards.dust.PanelDustModel.View v) {
    BlockPos pos = BlockPos.of(v.pos());
    if (!level.isLoaded(pos)) {
      return; // the chunk gets it when it loads
    }
    var state = level.getBlockState(pos);
    if (!(state.getBlock() instanceof mars.machines.SolarPanelBlock)) {
      return;
    }
    if (state.getValue(mars.machines.SolarPanelBlock.DUST_STAGE) != v.stage()
        || state.getValue(mars.machines.SolarPanelBlock.PARTLY_CLEANED) != v.partlyCleaned()) {
      level.setBlock(
          pos,
          state
              .setValue(mars.machines.SolarPanelBlock.DUST_STAGE, v.stage())
              .setValue(mars.machines.SolarPanelBlock.PARTLY_CLEANED, v.partlyCleaned()),
          2);
    }
  }

  /** Write every pending panel stage change into the loaded blocks. One list copy per call. */
  public static void syncPanels(ServerLevel level, PlanetData d) {
    if (!d.sim().hasBlockSync()) {
      return;
    }
    for (var v : d.sim().drainBlockSync()) {
      syncPanelBlock(level, v);
    }
  }

  /** A chunk just loaded: bring its panels to the stage the planet says (they may be older). */
  public static void onChunkLoad(net.neoforged.neoforge.event.level.ChunkEvent.Load e) {
    if (!(e.getLevel() instanceof ServerLevel level) || !isPlanet(level)) {
      return;
    }
    PlanetData d = data(level);
    if (!d.sim().hasHazards()) {
      return;
    }
    // Queue only: the blocks are written on the next planet tick, not inside the load event.
    d.sim().queueChunkSync(e.getChunk().getPos().toLong());
  }

  /**
   * Hand the sim the one fact it cannot know: has any player finished or skipped the Landing (the
   * storm guard). Cheap: one saved-data lookup; call about once a second.
   */
  public static void updateLandingGuard(ServerLevel level, PlanetData d) {
    d.sim().setLandingDone(mars.story.landing.LandingData.get(level).anyOver());
  }

  /**
   * Tell the players about the storm's steps since the last call and post them on the bus. Chat
   * goes only to players whose Landing is over (no warning for a player still in the checklist);
   * the warning, reminder, onset and end lines are in the language file (draft text, spec 2.2 and
   * 2.6). Fast-forwarded events are posted but make no chat noise.
   */
  public static void announceStorm(ServerLevel level, PlanetData d) {
    for (var note : d.sim().drainStormEvents()) {
      var ev = note.event();
      String key =
          switch (ev.kind()) {
            case WARNED -> "log.storm.warn";
            case REMINDER -> "log.storm.remind";
            case ONSET -> "log.storm.onset";
            case ENDED -> "log.storm.end";
            default -> null;
          };
      LOG.info(
          "storm {} at tick {} (onset {}) on {}{}{}",
          ev.kind(),
          ev.tick(),
          ev.onsetTick(),
          level.dimension().location(),
          ev.voided() ? " VOID" : "",
          note.fastForward() ? " FAST-FORWARD" : "");
      if (key != null && !note.fastForward()) {
        for (var player : level.players()) {
          if (mars.story.landing.LandingService.landingOver(player)) {
            player.sendSystemMessage(
                mars.story.landing.LandingService.bell(
                    net.minecraft.network.chat.Component.translatable(key)));
          }
        }
      }
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(
          new StormEvent(
              level, ev.kind(), ev.tick(), ev.onsetTick(), ev.voided(), note.fastForward()));
      d.setDirty();
    }
  }

  /** Tell the planet a machine's output changed (a dusty solar panel). Fraction is 0 to 1. */
  public static void machineOutput(ServerLevel level, BlockPos pos, double fraction) {
    PlanetData d = data(level);
    d.sim().setEfficiency(pos.asLong(), fraction);
    d.setDirty();
  }
}
