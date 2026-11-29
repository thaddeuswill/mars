package mars.selftest;

import mars.hull.StarterDome;
import mars.landing.Step;
import mars.landing.Targets;
import mars.machines.MarsMachines;
import mars.planets.PlanetManager;
import mars.story.quest.SuitAirService;
import mars.story.quest.SurveyData;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The suit air counter and the Field locker with real blocks and fake players (build spec 2.3).
 * These checks came from the sample-return slices S1 to S3 ({@code QuestGameTests}); the merge
 * removed the survey job but kept the suit air, so the {@code suitair.*} checks live here. Each
 * test has its own batch: batches run in parallel and share the one test planet.
 */
@GameTestHolder("mars")
@PrefixGameTestTemplate(false)
public final class SuitAirGameTests {
  private SuitAirGameTests() {}

  private static ServerPlayer survival(ServerLevel level, String name, int n) {
    ServerPlayer p = LandingGameTests.player(level, name, 40 + n);
    p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
    p.getInventory().clearContent();
    p.removeAllEffects();
    SurveyData.get(level).forgetForTest(p.getUUID());
    return p;
  }

  private static void useBlock(ServerPlayer p, ServerLevel level, BlockPos pos) {
    var hit = new BlockHitResult(Vec3.atCenterOf(pos), net.minecraft.core.Direction.UP, pos, false);
    level.getBlockState(pos).useWithoutItem(level, p, hit);
  }

  @GameTest(template = "empty", batch = "mars_suit_air", timeoutTicks = 300)
  public static void suitAirCountsDownRefillsAndRecalls(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    PlanetManager.resetForSelfTest(level);
    SuitAirService.resetMemory();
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
          p.getInventory().add(new ItemStack(Items.IRON_INGOT, 4));
          p.getInventory().add(new ItemStack(mars.sample.SampleReturn.SCOOP.get()));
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
                      + " iron="
                      + p.getInventory().countItem(Items.IRON_INGOT)
                      + " scoops="
                      + p.getInventory().countItem(mars.sample.SampleReturn.SCOOP.get()),
                  back
                      && SuitAirService.air(p).secondsLeft() == 60.0
                      && p.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN)
                      && p.getInventory().countItem(Items.IRON_INGOT) == 4
                      && p.getInventory().countItem(mars.sample.SampleReturn.SCOOP.get()) == 1);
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
          PlanetManager.resetForSelfTest(level);
          LandingGameTests.scrub(level, origin);
          if (ok) {
            h.succeed();
          } else {
            h.fail("suit air checks failed; see MARS-SELFTEST lines");
          }
        });
  }

  /**
   * The merged kit flow: the Field locker only fills the suit air; the scoop comes from Hana's
   * Sample Bench, so the locker must never hand out a second scoop. Also the save from the S3 build
   * (it holds a quest and a kit ledger) still loads and keeps the suit air.
   */
  @GameTest(template = "empty", batch = "mars_suit_locker", timeoutTicks = 200)
  public static void fieldLockerFillsAirAndIssuesNoKit(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    PlanetManager.resetForSelfTest(level);
    SuitAirService.resetMemory();
    BlockPos origin = h.absolutePos(new BlockPos(0, 1, 0));
    LandingGameTests.scrub(level, origin);
    StarterDome.place(level, origin, 3);
    StarterDome.data(level).setOriginForTest(origin);
    BlockPos pos =
        origin.offset(
            mars.dome.DomeTemplate.FIELD_LOCKER_X, 1, mars.dome.DomeTemplate.FIELD_LOCKER_Z);
    boolean placed = level.getBlockState(pos).is(MarsMachines.FIELD_LOCKER.get());
    ServerPlayer p = survival(level, "[Locker]", 6);
    SuitAirService.air(p).recall(40.0);
    useBlock(p, level, pos);
    boolean ok =
        SelfTest.check(
            "suitair.locker_fills_and_issues_no_kit",
            "the Field locker fills the suit and gives no scoop (the bench is the one kit flow)",
            "placed="
                + placed
                + " left="
                + SuitAirService.air(p).secondsLeft()
                + " scoops="
                + p.getInventory().countItem(mars.sample.SampleReturn.SCOOP.get()),
            placed
                && SuitAirService.air(p).secondsLeft() == 360.0
                && p.getInventory().countItem(mars.sample.SampleReturn.SCOOP.get()) == 0);

    // A save written by the S3 build: schema 1 with a quest, a kit ledger and a suit record.
    CompoundTag old = new CompoundTag();
    old.putInt("schema", 1);
    CompoundTag quest = new CompoundTag();
    quest.putBoolean("landingDone", true);
    old.put("quest", quest);
    old.putBoolean("siteAPlaced", true);
    CompoundTag players = new CompoundTag();
    CompoundTag rec = new CompoundTag();
    rec.putBoolean("kitIssued", true);
    rec.putInt("keeper", 2);
    rec.putDouble("airCapacity", 360.0);
    rec.putDouble("airLeft", 123.0);
    players.put(p.getUUID().toString(), rec);
    old.put("players", players);
    SurveyData loaded = SurveyData.loadForTest(old, level.registryAccess());
    CompoundTag again = loaded.save(new CompoundTag(), level.registryAccess());
    ok &=
        SelfTest.check(
            "suitair.s3_survey_save_loads",
            "a mars_survey save from the S3 build loads, keeps the suit air and drops the survey job",
            "players=" + loaded.playerCount() + " tag=" + again,
            loaded.playerCount() == 1
                && loaded.rec(p.getUUID()).suit.secondsLeft() == 123.0
                && !again.contains("quest"));
    PlanetManager.resetForSelfTest(level);
    LandingGameTests.scrub(level, origin);
    if (ok) {
      h.succeed();
    } else {
      h.fail("locker checks failed; see MARS-SELFTEST lines");
    }
  }
}
