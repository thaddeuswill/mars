package mars.story.quest;

import mars.machines.MarsMachines;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The field kit: one sampling scoop and four sample tubes per player (data {@code
 * field_tools.json}, "kit"). It never includes a rock hammer: the Lander stock already has one and
 * the hammer can be crafted. Nothing is ever refused outright: a lost item is re-issued free, at
 * most once per cooldown (120 s, data) per player; the operator and skip commands give the kit at
 * any time. Items that do not fit are dropped at the player's feet.
 */
public final class FieldKit {
  private FieldKit() {}

  /** Tubes in a full kit (INVENTED; field_tools.json "kit.tubes"). */
  public static final int TUBES = 4;

  public enum Result {
    /** The first kit for this player. */
    ISSUED,
    /** Missing items were given again. */
    REISSUED,
    /** Nothing was missing. */
    COMPLETE,
    /** Something is missing but the re-issue for this sol was used. */
    WAIT
  }

  public static int count(ServerPlayer p, Item item) {
    int n = 0;
    var inv = p.getInventory();
    for (int i = 0; i < inv.getContainerSize(); i++) {
      ItemStack s = inv.getItem(i);
      if (s.is(item)) {
        n += s.getCount();
      }
    }
    return n;
  }

  public static boolean holdsKit(ServerPlayer p) {
    return count(p, MarsMachines.SAMPLE_SCOOP.get()) >= 1
        && count(p, MarsMachines.SAMPLE_TUBE.get()) >= 1;
  }

  /** How many of each item are missing from a full kit: {scoops, tubes}. */
  public static int[] missing(ServerPlayer p) {
    return new int[] {
      Math.max(0, 1 - count(p, MarsMachines.SAMPLE_SCOOP.get())),
      Math.max(0, TUBES - count(p, MarsMachines.SAMPLE_TUBE.get()))
    };
  }

  /**
   * Give the kit. {@code force} skips the cooldown (operator and skip commands). The first kit is
   * always given. Tells the player what happened (BELL line).
   */
  public static Result issue(ServerPlayer p, boolean force) {
    var level = p.serverLevel();
    var rec = SurveyData.get(level).rec(p.getUUID());
    int[] miss = missing(p);
    long now = level.getServer().getTickCount();
    long cooldown = (long) QuestDefinitions.require().quest().reissueCooldownSeconds() * 20L;
    Result result;
    if (!rec.kitIssued) {
      result = Result.ISSUED;
    } else if (miss[0] + miss[1] == 0) {
      result = Result.COMPLETE;
    } else if (force || rec.lastReissueTick < 0 || now - rec.lastReissueTick >= cooldown) {
      result = Result.REISSUED;
    } else {
      result = Result.WAIT;
    }
    switch (result) {
      case ISSUED, REISSUED -> {
        give(p, miss);
        if (result == Result.ISSUED) {
          rec.kitIssued = true;
        } else {
          rec.reissues++;
          rec.lastReissueTick = now;
        }
        SurveyData.get(level).setDirty();
        Component what = describe(miss);
        p.sendSystemMessage(
            mars.story.landing.LandingService.bell(
                result == Result.ISSUED
                    ? Component.translatable("quest.bell.kit")
                    : Component.translatable("quest.bell.kit_reissued", what)));
      }
      case COMPLETE ->
          p.sendSystemMessage(
              mars.story.landing.LandingService.bell(
                  Component.translatable("quest.bell.kit_complete")));
      case WAIT -> {
        long left = Math.max(1, (cooldown - (now - rec.lastReissueTick) + 19) / 20);
        p.sendSystemMessage(
            mars.story.landing.LandingService.bell(
                Component.translatable("quest.bell.kit_wait", left)));
      }
    }
    return result;
  }

  private static Component describe(int[] miss) {
    if (miss[0] > 0 && miss[1] > 0) {
      return Component.translatable("quest.kit.both", miss[1]);
    }
    return miss[0] > 0
        ? Component.translatable("quest.kit.scoop")
        : Component.translatable("quest.kit.tubes", miss[1]);
  }

  private static void give(ServerPlayer p, int[] miss) {
    if (miss[0] > 0) {
      ItemHandlerHelper.giveItemToPlayer(
          p, new ItemStack(MarsMachines.SAMPLE_SCOOP.get(), miss[0]));
    }
    if (miss[1] > 0) {
      ItemHandlerHelper.giveItemToPlayer(p, new ItemStack(MarsMachines.SAMPLE_TUBE.get(), miss[1]));
    }
  }
}
