package mars.selftest;

import mars.hull.StarterDome;
import mars.landing.Step;
import mars.landing.Targets;
import mars.machines.MarsMachines;
import mars.planets.PlanetManager;
import mars.quest.QuestEvent;
import mars.quest.QuestStep;
import mars.quest.StepStatus;
import mars.story.quest.FieldKit;
import mars.story.quest.QuestService;
import mars.story.quest.SuitAirService;
import mars.story.quest.SurveyData;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The survey job's glue (docs/design/sample-return-build-spec.md slices S1 and S2): saved data, the
 * Field locker kit with its free re-issue, and the suit air counter, with real blocks and fake
 * players. Each test has its own batch: batches run in parallel and share the one test planet.
 */
@GameTestHolder("mars")
@PrefixGameTestTemplate(false)
public final class QuestGameTests {
  private QuestGameTests() {}

  private static ServerPlayer survival(ServerLevel level, String name, int n) {
    ServerPlayer p = LandingGameTests.player(level, name, 40 + n);
    p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
    p.getInventory().clearContent();
    p.removeAllEffects();
    SurveyData.get(level).forgetForTest(p.getUUID());
    return p;
  }

  private static void freshJob(ServerLevel level) {
    PlanetManager.resetForSelfTest(level);
    SurveyData.get(level).clearForTest();
    SuitAirService.resetMemory();
  }

  private static int tubes(ServerPlayer p) {
    return FieldKit.count(p, MarsMachines.SAMPLE_TUBE.get());
  }

  private static int scoops(ServerPlayer p) {
    return FieldKit.count(p, MarsMachines.SAMPLE_SCOOP.get());
  }

  @GameTest(template = "empty", batch = "mars_quest_state", timeoutTicks = 100)
  public static void stateSurvivesAnNbtRoundTrip(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    freshJob(level);
    ServerPlayer p = survival(level, "[Quest]", 1);
    SurveyData d = SurveyData.get(level);
    QuestService.apply(level, QuestEvent.of(QuestEvent.Kind.LANDING_DONE));
    QuestService.apply(level, QuestEvent.of(QuestEvent.Kind.NOTE_READ));
    QuestService.apply(
        level, QuestEvent.of(QuestEvent.Kind.SAMPLED, "regolith_beside_basalt", 3, 1));
    QuestService.apply(
        level, QuestEvent.of(QuestEvent.Kind.ANALYSED, "regolith_beside_basalt", 3, 1));
    d.quest().markNoteAnnounced();
    var rec = d.rec(p.getUUID());
    rec.kitIssued = true;
    rec.reissues = 2;
    rec.lastReissueTick = 1234L;
    rec.suit = new mars.suitair.SuitAir(360);
    rec.suit.tick(true, 17.0, 30.0, mars.story.quest.QuestDefinitions.require().suitAir());
    d.setLandingDoneTick(99);
    CompoundTag tag = d.save(new CompoundTag(), level.registryAccess());
    SurveyData back = SurveyData.loadForTest(tag, level.registryAccess());
    var r2 = back.rec(p.getUUID());
    boolean ok =
        SelfTest.check(
            "quest.state_survives_nbt",
            "the survey job and a player's kit ledger and suit air survive save and load",
            "quest="
                + back.quest().toSaved()
                + " kit="
                + r2.kitIssued
                + "/"
                + r2.reissues
                + "/"
                + r2.lastReissueTick
                + " air="
                + (r2.suit == null ? "none" : r2.suit.secondsLeft()),
            back.quest().toSaved().equals(d.quest().toSaved())
                && back.quest().status(QuestStep.BENCH_A) == StepStatus.DONE
                && back.quest().noteAnnounced()
                && back.landingDoneTick() == 99
                && r2.kitIssued
                && r2.reissues == 2
                && r2.lastReissueTick == 1234L
                && r2.suit != null
                && Math.abs(r2.suit.secondsLeft() - 343.0) < 1e-9
                && Math.abs(r2.suit.capacity() - 360.0) < 1e-9);
    // An unknown or missing part reads as the default (an older or newer save).
    SurveyData blank = SurveyData.loadForTest(new CompoundTag(), level.registryAccess());
    ok &=
        SelfTest.check(
            "quest.empty_save_reads_as_new_job",
            "an empty save loads as a job at step 1 with no players",
            "active=" + blank.quest().active() + " players=" + blank.playerCount(),
            blank.quest().active() == QuestStep.ASK && blank.playerCount() == 0);
    d.clearForTest();
    if (ok) {
      h.succeed();
    } else {
      h.fail("quest state checks failed; see MARS-SELFTEST lines");
    }
  }

  @GameTest(template = "empty", batch = "mars_quest_kit", timeoutTicks = 200)
  public static void kitIsIssuedOnceAndLostItemsComeBackFree(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    freshJob(level);
    ServerPlayer a = survival(level, "[KitA]", 1);
    ServerPlayer b = survival(level, "[KitB]", 2);
    // Before the Landing is over the locker gives nothing and says so.
    QuestService.useLocker(a, false);
    boolean ok =
        SelfTest.check(
            "quest.kit_waits_for_landing",
            "before the Landing is over the locker issues no kit and the job stays at step 1",
            "scoops=" + scoops(a) + " tubes=" + tubes(a),
            scoops(a) == 0 && tubes(a) == 0);
    QuestService.apply(level, QuestEvent.of(QuestEvent.Kind.LANDING_DONE));
    QuestService.useLocker(a, false);
    QuestService.useLocker(a, false);
    QuestService.useLocker(a, false);
    var q = SurveyData.get(level).quest();
    ok &=
        SelfTest.check(
            "quest.kit_issued_once",
            "three locker clicks give one scoop and four tubes, play the note once, and latch steps 1 and 2",
            "scoops="
                + scoops(a)
                + " tubes="
                + tubes(a)
                + " ask="
                + q.status(QuestStep.ASK)
                + " kit="
                + q.status(QuestStep.KIT),
            scoops(a) == 1
                && tubes(a) == FieldKit.TUBES
                && q.status(QuestStep.ASK) == StepStatus.DONE
                && q.status(QuestStep.KIT) == StepStatus.DONE
                && SurveyData.get(level).rec(a.getUUID()).reissues == 0);
    QuestService.useLocker(b, false);
    ok &=
        SelfTest.check(
            "quest.kit_is_per_player",
            "a second player gets their own kit; the job result stays one per planet",
            "b scoops=" + scoops(b) + " tubes=" + tubes(b),
            scoops(b) == 1 && tubes(b) == FieldKit.TUBES && q.status(QuestStep.KIT).complete());
    // Lose the scoop and two tubes: the locker gives back exactly those, free.
    a.getInventory().clearContent();
    a.getInventory().add(new ItemStack(MarsMachines.SAMPLE_TUBE.get(), 2));
    QuestService.useLocker(a, false);
    var rec = SurveyData.get(level).rec(a.getUUID());
    ok &=
        SelfTest.check(
            "quest.reissue_free",
            "a lost scoop and two tubes are re-issued free: the missing ones only, no hammer",
            "scoops=" + scoops(a) + " tubes=" + tubes(a) + " reissues=" + rec.reissues,
            scoops(a) == 1
                && tubes(a) == FieldKit.TUBES
                && rec.reissues == 1
                && FieldKit.count(a, MarsMachines.ROCK_HAMMER.get()) == 0);
    // A second loss inside the same sol waits for the cooldown, but the operator and skip path
    // still gives the kit: nothing is ever a dead end.
    a.getInventory().clearContent();
    QuestService.useLocker(a, false);
    int heldDuringWait = scoops(a) + tubes(a);
    FieldKit.issue(a, true);
    ok &=
        SelfTest.check(
            "quest.reissue_never_a_dead_end",
            "a second loss in the same sol waits at the locker, and the forced path still gives the kit",
            "duringWait=" + heldDuringWait + " afterForced=" + scoops(a) + "/" + tubes(a),
            heldDuringWait == 0 && scoops(a) == 1 && tubes(a) == FieldKit.TUBES);
    // A full inventory: the items drop at the feet, they are never refused.
    a.setPos(
        h.absolutePos(new BlockPos(2, 2, 2)).getX() + 0.5,
        h.absolutePos(new BlockPos(2, 2, 2)).getY(),
        h.absolutePos(new BlockPos(2, 2, 2)).getZ() + 0.5);
    a.getInventory().clearContent();
    for (int i = 0; i < a.getInventory().items.size(); i++) {
      a.getInventory().items.set(i, new ItemStack(net.minecraft.world.item.Items.STICK, 64));
    }
    FieldKit.issue(a, true);
    int dropped = 0;
    for (ItemEntity e :
        level.getEntitiesOfClass(ItemEntity.class, new AABB(a.blockPosition()).inflate(4))) {
      if (e.getItem().is(MarsMachines.SAMPLE_SCOOP.get())
          || e.getItem().is(MarsMachines.SAMPLE_TUBE.get())) {
        dropped += e.getItem().getCount();
        e.discard();
      }
    }
    ok &=
        SelfTest.check(
            "quest.kit_overflow_drops",
            "with a full inventory the kit drops at the player's feet",
            "dropped=" + dropped,
            dropped == 1 + FieldKit.TUBES);
    // Skipping steps 1 and 2 still hands out the kit.
    SurveyData.get(level).clearForTest();
    QuestService.apply(level, QuestEvent.of(QuestEvent.Kind.LANDING_DONE));
    ServerPlayer c = survival(level, "[KitC]", 3);
    QuestStep skipped = QuestService.skipStep(c);
    ok &=
        SelfTest.check(
            "quest.skip_step_still_gives_the_kit",
            "skipping step 1 hands out the kit so nobody is stuck",
            "skipped=" + skipped + " scoops=" + scoops(c) + " tubes=" + tubes(c),
            skipped == QuestStep.ASK && scoops(c) == 1 && tubes(c) == FieldKit.TUBES);
    SurveyData.get(level).clearForTest();
    if (ok) {
      h.succeed();
    } else {
      h.fail("quest kit checks failed; see MARS-SELFTEST lines");
    }
  }

  private static void useBlock(ServerPlayer p, ServerLevel level, BlockPos pos) {
    var hit = new BlockHitResult(Vec3.atCenterOf(pos), net.minecraft.core.Direction.UP, pos, false);
    level.getBlockState(pos).useWithoutItem(level, p, hit);
  }

  @GameTest(template = "empty", batch = "mars_quest_air", timeoutTicks = 300)
  public static void suitAirCountsDownRefillsAndRecalls(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    freshJob(level);
    BlockPos origin = h.absolutePos(new BlockPos(0, 1, 0));
    LandingGameTests.scrub(level, origin);
    StarterDome.place(level, origin, 3);
    StarterDome.data(level).setOriginForTest(origin);
    ServerPlayer p = survival(level, "[Air]", 4);
    h.runAfterDelay(
        5,
        () -> {
          int[] t = Targets.of(Step.AIRLOCK);
          // Inside the dome the counter does not move.
          p.setPos(origin.getX() + 8.5, origin.getY() + 1.0, origin.getZ() + 5.5);
          double start = SuitAirService.air(p).secondsLeft();
          for (int i = 0; i < 30; i++) {
            SuitAirService.second(p);
          }
          boolean ok =
              SelfTest.check(
                  "suitair.starts_full_and_waits_inside",
                  "a new suit holds tier 1 (6 units of 60 s = 360 s) and does not count inside",
                  "start=" + start + " after=" + SuitAirService.air(p).secondsLeft(),
                  start == 360.0 && SuitAirService.air(p).secondsLeft() == 360.0);
          // Outside, 60 blocks from the airlock: it counts down once a second.
          p.setPos(origin.getX() + t[0] + 0.5, origin.getY() + 1.0, origin.getZ() + t[2] + 60.5);
          for (int i = 0; i < 20; i++) {
            SuitAirService.second(p);
          }
          double after20 = SuitAirService.air(p).secondsLeft();
          ok &=
              SelfTest.check(
                  "suitair.counts_down_outside",
                  "20 seconds outside use 20 s of air",
                  "left=" + after20,
                  Math.abs(after20 - 340.0) < 1e-6);
          // A refill at the real wall tank (the tank click also reads the level).
          BlockPos tank = origin.offset(1, 1, 7);
          boolean isTank = level.getBlockState(tank).is(MarsMachines.O2_TANK.get());
          p.setPos(origin.getX() + 3.5, origin.getY() + 1.0, origin.getZ() + 6.5);
          useBlock(p, level, tank);
          ok &=
              SelfTest.check(
                  "suitair.counts_down_and_refills",
                  "clicking the wall tank refills the suit to its full size, free",
                  "isTank=" + isTank + " left=" + SuitAirService.air(p).secondsLeft(),
                  isTank && SuitAirService.air(p).secondsLeft() == 360.0);
          // An empty wall tank gives no refill and says so.
          SuitAirService.air(p).recall(100.0);
          var life = PlanetManager.data(level).sim().life();
          var keep = life.toState();
          life.restore(new mars.life.LifeSupport.State(0.0, keep.water()));
          boolean refilled = SuitAirService.refill(p);
          life.restore(keep);
          ok &=
              SelfTest.check(
                  "suitair.empty_tank_gives_no_air",
                  "with no oxygen in the wall tanks the refill is refused and the suit keeps what it has",
                  "refilled=" + refilled + " left=" + SuitAirService.air(p).secondsLeft(),
                  !refilled && SuitAirService.air(p).secondsLeft() == 100.0);
          // Running out: back to the airlock, 1 unit, slowness, every item kept.
          p.getInventory().add(new ItemStack(MarsMachines.SAMPLE_SCOOP.get()));
          p.getInventory().add(new ItemStack(MarsMachines.SAMPLE_TUBE.get(), 4));
          p.setPos(origin.getX() + t[0] + 0.5, origin.getY() + 1.0, origin.getZ() + t[2] + 120.5);
          SuitAirService.air(p).recall(2.0);
          SuitAirService.second(p);
          SuitAirService.second(p);
          boolean back = !mars.story.landing.LandingService.outside(p, origin);
          ok &=
              SelfTest.check(
                  "suitair.empty_recalls_and_loses_nothing",
                  "at 0 the player is back at the airlock with 60 s of air, slowed, and keeps every item",
                  "outside="
                      + !back
                      + " left="
                      + SuitAirService.air(p).secondsLeft()
                      + " slow="
                      + p.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN)
                      + " scoops="
                      + scoops(p)
                      + " tubes="
                      + tubes(p)
                      + " x="
                      + p.getX()
                      + " z="
                      + p.getZ(),
                  back
                      && SuitAirService.air(p).secondsLeft() == 60.0
                      && p.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN)
                      && scoops(p) == 1
                      && tubes(p) == 4);
          // Creative players are never counted or recalled.
          ServerPlayer c = survival(level, "[Creative]", 5);
          c.gameMode.changeGameModeForPlayer(GameType.CREATIVE);
          c.setPos(origin.getX() + 11.5, origin.getY() + 1.0, origin.getZ() + 300.5);
          double before = SuitAirService.air(c).secondsLeft();
          for (int i = 0; i < 20; i++) {
            SuitAirService.second(c);
          }
          ok &=
              SelfTest.check(
                  "suitair.creative_is_not_counted",
                  "a creative player outside loses no air",
                  "before=" + before + " after=" + SuitAirService.air(c).secondsLeft(),
                  SuitAirService.air(c).secondsLeft() == before);
          SurveyData.get(level).clearForTest();
          PlanetManager.resetForSelfTest(level);
          LandingGameTests.scrub(level, origin);
          if (ok) {
            h.succeed();
          } else {
            h.fail("suit air checks failed; see MARS-SELFTEST lines");
          }
        });
  }
}
