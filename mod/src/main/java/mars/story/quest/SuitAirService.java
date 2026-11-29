package mars.story.quest;

import mars.hull.StarterDome;
import mars.landing.Step;
import mars.landing.Targets;
import mars.machines.TankReadEvent;
import mars.planets.PlanetManager;
import mars.story.landing.LandingService;
import mars.suitair.Alert;
import mars.suitair.SuitAir;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The Minecraft side of the short-trip suit air (build spec 2.3): once a second it counts the
 * player's air down while they are outside the dome, warns near the walk home, and at zero calls
 * them back to the airlock with nothing lost. The server is the authority; the client only draws
 * the bar it is sent. Refill is free at the wall tank and the Field locker.
 *
 * <p>Cost: one saved-data lookup and a few doubles per player per second, a payload only while the
 * player is outside or when the bar changes.
 */
public final class SuitAirService {
  private SuitAirService() {}

  private static final java.util.Map<java.util.UUID, QuestPayloads.SuitAir> LAST =
      new java.util.HashMap<>();

  /** The size of a suit tank in seconds for this planet now: tier 2 once Dome stable is latched. */
  public static double capacity(ServerLevel level) {
    var sim = PlanetManager.data(level).sim();
    var defs = QuestDefinitions.require().suitAir();
    var life = sim.life();
    double t1 = life == null ? 6 : life.params().suitO2Tier1();
    double t2 = life == null ? 10 : life.params().suitO2Tier2();
    return defs.capacitySeconds(sim.gates().isLatched("mars:dome_stable") ? t2 : t1);
  }

  /** The player's counter, created full on first use. */
  public static SuitAir air(ServerPlayer p) {
    var rec = SurveyData.get(p.serverLevel()).rec(p.getUUID());
    if (rec.suit == null) {
      rec.suit = new SuitAir(capacity(p.serverLevel()));
    }
    return rec.suit;
  }

  /** Blocks from the player to the home airlock's outer door (horizontal). */
  public static double homeBlocks(ServerPlayer p, BlockPos origin) {
    int[] t = Targets.of(Step.AIRLOCK);
    double dx = origin.getX() + t[0] + 0.5 - p.getX();
    double dz = origin.getZ() + t[2] + 0.5 - p.getZ();
    return Math.sqrt(dx * dx + dz * dz);
  }

  /** One second for one player. Public so a GameTest can drive it. */
  public static void second(ServerPlayer p) {
    ServerLevel level = p.serverLevel();
    if (!PlanetManager.isPlanet(level) || !QuestDefinitions.isLoaded()) {
      return;
    }
    BlockPos origin = StarterDome.data(level).origin();
    if (origin == null || p.isCreative() || p.isSpectator()) {
      send(p, QuestPayloads.SuitAir.hidden());
      return;
    }
    var params = QuestDefinitions.require().suitAir();
    SuitAir air = air(p);
    boolean outside = LandingService.outside(p, origin);
    double home = homeBlocks(p, origin);
    Alert alert = air.tick(outside, 1.0, home, params);
    switch (alert) {
      case WARN1 -> {
        p.sendSystemMessage(LandingService.bell(Component.translatable("suit.air.warn1")));
        level.playSound(
            null,
            p.blockPosition(),
            SoundEvents.NOTE_BLOCK_BELL.value(),
            SoundSource.PLAYERS,
            0.8f,
            1.0f);
      }
      case WARN2 -> {
        p.sendSystemMessage(LandingService.bell(Component.translatable("suit.air.warn2")));
        level.playSound(
            null,
            p.blockPosition(),
            SoundEvents.NOTE_BLOCK_PLING.value(),
            SoundSource.PLAYERS,
            0.8f,
            0.8f);
      }
      case EMPTY -> recall(p, origin);
      default -> {}
    }
    if (outside || air.secondsLeft() < air.capacity()) {
      SurveyData.get(level).setDirty();
    }
    sendBar(p, air, outside, home);
  }

  /** Soft failure at zero: back to the airlock, a little air, a short slowdown, nothing lost. */
  static void recall(ServerPlayer p, BlockPos origin) {
    var params = QuestDefinitions.require().suitAir();
    air(p).recall(params.recallRefillUnits() * params.unitSeconds());
    int[] t = Targets.of(Step.AIRLOCK);
    p.stopRiding();
    p.teleportTo(
        p.serverLevel(),
        origin.getX() + t[0] + 0.5,
        origin.getY() + 1.0,
        origin.getZ() + t[2] - 1.5,
        p.getYRot(),
        p.getXRot());
    if (p.distanceToSqr(origin.getX() + t[0] + 0.5, origin.getY() + 1.0, origin.getZ() + t[2] - 1.5)
        > 4.0) {
      // A connection that does not move the player (a test player): set the position directly.
      p.setPos(origin.getX() + t[0] + 0.5, origin.getY() + 1.0, origin.getZ() + t[2] - 1.5);
    }
    p.fallDistance = 0;
    p.addEffect(
        new MobEffectInstance(
            MobEffects.MOVEMENT_SLOWDOWN, params.recallSlownessSeconds() * 20, 1));
    p.sendSystemMessage(LandingService.bell(Component.translatable("suit.air.empty")));
    SurveyData.get(p.serverLevel()).setDirty();
    send(p, QuestPayloads.SuitAir.hidden());
  }

  private static void sendBar(ServerPlayer p, SuitAir air, boolean outside, double home) {
    var params = QuestDefinitions.require().suitAir();
    QuestPayloads.SuitAir payload =
        outside
            ? new QuestPayloads.SuitAir(
                true,
                (int) Math.ceil(air.secondsLeft()),
                (int) Math.round(air.capacity()),
                (int) Math.round(params.reserveSeconds(params.homeSeconds(home))),
                air.level().ordinal(),
                (int) Math.round(params.homeSeconds(home)))
            : QuestPayloads.SuitAir.hidden();
    send(p, payload);
  }

  private static void send(ServerPlayer p, QuestPayloads.SuitAir payload) {
    if (!payload.equals(LAST.put(p.getUUID(), payload))) {
      PacketDistributor.sendToPlayer(p, payload);
    }
  }

  /** Test seam: forget what each client was last sent. */
  public static void resetMemory() {
    LAST.clear();
  }

  /**
   * Fill the player's tank (free at the habitat). Returns false when the dome has no air to give,
   * which the player is told.
   */
  public static boolean refill(ServerPlayer p) {
    ServerLevel level = p.serverLevel();
    if (!PlanetManager.isPlanet(level) || !QuestDefinitions.isLoaded()) {
      return false;
    }
    var sim = PlanetManager.data(level).sim();
    var params = QuestDefinitions.require().suitAir();
    if (params.requiresTankAir() && sim.life() != null && sim.life().o2() <= 0.0) {
      p.sendSystemMessage(LandingService.bell(Component.translatable("suit.air.tank_empty")));
      return false;
    }
    SuitAir air = air(p);
    boolean changed = air.secondsLeft() < capacity(level) || air.capacity() < capacity(level);
    air.refill(capacity(level));
    SurveyData.get(level).setDirty();
    if (changed) {
      p.sendSystemMessage(
          LandingService.bell(
              Component.translatable("suit.air.refilled", (int) Math.round(air.capacity()))));
    }
    send(p, QuestPayloads.SuitAir.hidden());
    return true;
  }

  /** Reading the wall tank also fills the suit: the dock is the tank in the Suit Room. */
  @SubscribeEvent
  public static void onTankRead(TankReadEvent e) {
    refill(e.player());
  }
}
