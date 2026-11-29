package mars.story.quest;

import mars.planets.PlanetManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The Minecraft side of the field fixtures that are not the sample return: the once-a-second suit
 * air pass and the Field locker. The sample return itself (bench, scoop, samples, cores, water) is
 * {@link mars.sample.SampleReturn} (merge decision 2026-11-29: one sample return, the one that
 * carries the Cairn campaign).
 *
 * <p>Cost: a once-a-second pass per player on a planet: one saved-data lookup and the suit air
 * counter ({@link SuitAirService}).
 */
public final class QuestService {
  private QuestService() {}

  public static SurveyData data(ServerLevel level) {
    return SurveyData.get(level);
  }

  @SubscribeEvent
  public static void onPlayerTick(PlayerTickEvent.Post e) {
    if (e.getEntity() instanceof ServerPlayer p
        && p.tickCount % 20 == 0
        && PlanetManager.isPlanet(p.serverLevel())
        && QuestDefinitions.isLoaded()) {
      secondFor(p);
    }
  }

  /** One second for one player; public so a GameTest can drive it. */
  public static void secondFor(ServerPlayer p) {
    SuitAirService.second(p);
  }

  /**
   * A player used the Field locker: fills the suit air (free, never refused for good). The locker
   * issues no kit: the scoop and the drill come from Hana's Sample Bench, so there is one kit flow.
   */
  public static void useLocker(ServerPlayer p) {
    ServerLevel level = p.serverLevel();
    if (!PlanetManager.isPlanet(level) || !QuestDefinitions.isLoaded()) {
      return;
    }
    if (SuitAirService.refill(p)) {
      p.displayClientMessage(Component.translatable("suit.air.locker_full"), true);
    }
  }
}
