package mars.selftest;

import mars.hull.StarterDome;
import mars.machines.MarsMachines;
import mars.machines.field.FieldComponents;
import mars.machines.field.SampleData;
import mars.planets.PlanetManager;
import mars.quest.QuestEvent;
import mars.quest.QuestStep;
import mars.quest.StepStatus;
import mars.story.quest.FieldKit;
import mars.story.quest.QuestService;
import mars.story.quest.SampleService;
import mars.story.quest.SiteAService;
import mars.story.quest.SuitAirService;
import mars.story.quest.SurveyData;
import mars.world.MarsTerrainBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Survey samples and Hana's bench (docs/design/sample-return-build-spec.md slice S3): the scoop and
 * the hammer with real blocks, the bench with the real block, Site A on real and on flat ground,
 * and the quest steps scoop and bench_a with fake players. Each test has its own batch: batches run
 * in parallel and share the one test planet.
 */
@GameTestHolder("mars")
@PrefixGameTestTemplate(false)
public final class SampleGameTests {
  private SampleGameTests() {}

  private static ServerPlayer survival(ServerLevel level, String name, int n) {
    ServerPlayer p = LandingGameTests.player(level, name, 50 + n);
    p.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
    p.getInventory().clearContent();
    p.removeAllEffects();
    // The main hand is the last hotbar slot, so the tool never replaces the tubes.
    p.getInventory().selected = 8;
    SurveyData.get(level).forgetForTest(p.getUUID());
    return p;
  }

  private static void freshJob(ServerLevel level) {
    PlanetManager.resetForSelfTest(level);
    SurveyData.get(level).clearForTest();
    SuitAirService.resetMemory();
  }

  private static void give(ServerPlayer p, int scoops, int tubes) {
    if (scoops > 0) {
      p.getInventory().add(new ItemStack(MarsMachines.SAMPLE_SCOOP.get(), scoops));
    }
    if (tubes > 0) {
      p.getInventory().add(new ItemStack(MarsMachines.SAMPLE_TUBE.get(), tubes));
    }
  }

  private static int count(ServerPlayer p, net.minecraft.world.item.Item item) {
    return FieldKit.count(p, item);
  }

  private static ItemStack firstSample(ServerPlayer p) {
    var inv = p.getInventory();
    for (int i = 0; i < inv.getContainerSize(); i++) {
      if (inv.getItem(i).is(MarsMachines.SAMPLE.get())) {
        return inv.getItem(i);
      }
    }
    return ItemStack.EMPTY;
  }

  private static InteractionResult use(
      ServerPlayer p, ServerLevel level, ItemStack tool, BlockPos pos) {
    p.setItemInHand(InteractionHand.MAIN_HAND, tool);
    var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
    return tool.useOn(new UseOnContext(level, p, InteractionHand.MAIN_HAND, tool, hit));
  }

  private static ItemStack sampleOf(String material, String planet) {
    ItemStack s = new ItemStack(MarsMachines.SAMPLE.get());
    s.set(FieldComponents.SAMPLE.get(), new SampleData(material, 120, 40, 3, 1, planet, "site_a"));
    return s;
  }

  /** A clean patch of ground around {@code at}: stone below, red sand on top, air above. */
  private static void flatGround(ServerLevel level, BlockPos at, int half) {
    for (int x = -half; x <= half; x++) {
      for (int z = -half; z <= half; z++) {
        for (int y = -3; y <= 14; y++) {
          BlockPos q = at.offset(x, y, z);
          level.setBlock(
              q,
              y < 0
                  ? Blocks.STONE.defaultBlockState()
                  : y == 0 ? Blocks.RED_SAND.defaultBlockState() : Blocks.AIR.defaultBlockState(),
              2);
        }
      }
    }
  }

  @GameTest(template = "empty", batch = "mars_sample_scoop", timeoutTicks = 200)
  public static void scoopAndHammerMakeSurveySamples(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    freshJob(level);
    BlockPos at = h.absolutePos(new BlockPos(2, 2, 2));
    flatGround(level, at, 10);
    BlockPos sand = at.offset(0, 0, 0);
    level.setBlock(sand, MarsTerrainBlocks.BASALTIC_SAND.get().defaultBlockState(), 2);
    level.setBlock(
        at.offset(3, 1, 0), MarsTerrainBlocks.VESICULAR_BASALT.get().defaultBlockState(), 2);
    QuestService.apply(level, QuestEvent.of(QuestEvent.Kind.LANDING_DONE));
    QuestService.apply(level, QuestEvent.of(QuestEvent.Kind.NOTE_READ));
    ServerPlayer p = survival(level, "[ScoopA]", 1);
    give(p, 0, 4);
    ItemStack scoop = new ItemStack(MarsMachines.SAMPLE_SCOOP.get());
    InteractionResult r = use(p, level, scoop, sand);
    ItemStack made = firstSample(p);
    SampleData d = made.get(FieldComponents.SAMPLE.get());
    boolean ok =
        SelfTest.check(
            "sample.scoop_beside_basalt",
            "the scoop on dark sand with basalt in 3 blocks fills one tube: one survey sample, one tube less, one use worn, the sand stays",
            "result="
                + r
                + " material="
                + (d == null ? "none" : d.material())
                + " tubes="
                + count(p, MarsMachines.SAMPLE_TUBE.get())
                + " wear="
                + scoop.getDamageValue()
                + " samples="
                + count(p, MarsMachines.SAMPLE.get())
                + " sand="
                + level.getBlockState(sand).is(MarsTerrainBlocks.BASALTIC_SAND.get()),
            d != null
                && d.material().equals("regolith_beside_basalt")
                && count(p, MarsMachines.SAMPLE_TUBE.get()) == 3
                && count(p, MarsMachines.SAMPLE.get()) == 1
                && scoop.getDamageValue() == 1
                && level.getBlockState(sand).is(MarsTerrainBlocks.BASALTIC_SAND.get()));
    ok &=
        SelfTest.check(
            "sample.is_anonymous_and_rounded",
            "the sample holds a Keeper number and a site rounded to 10 blocks, and nothing that names the player",
            "data=" + d,
            d != null
                && d.collector() == 1
                && d.east() % 10 == 0
                && d.south() % 10 == 0
                && !d.toString().contains("ScoopA")
                && !d.toString().contains(p.getUUID().toString())
                && d.planet().equals(level.dimension().location().toString()));
    ok &=
        SelfTest.check(
            "sample.quest_step_scoop_latches",
            "taking the quest sample latches the scoop step of the job",
            "scoop=" + SurveyData.get(level).quest().status(QuestStep.SCOOP),
            SurveyData.get(level).quest().status(QuestStep.SCOOP) == StepStatus.DONE);
    // The same soil with no basalt near is the comparison sample, and the job stays where it is.
    SurveyData.get(level).clearForTest();
    QuestService.apply(level, QuestEvent.of(QuestEvent.Kind.LANDING_DONE));
    QuestService.apply(level, QuestEvent.of(QuestEvent.Kind.NOTE_READ));
    level.setBlock(at.offset(3, 1, 0), Blocks.AIR.defaultBlockState(), 2);
    p.getInventory().clearContent();
    give(p, 0, 2);
    use(p, level, new ItemStack(MarsMachines.SAMPLE_SCOOP.get()), sand);
    SampleData loose = firstSample(p).get(FieldComponents.SAMPLE.get());
    ok &=
        SelfTest.check(
            "sample.scoop_loose_soil_alone",
            "the same soil with no basalt within 6 blocks gives loose soil, which does not latch the quest step",
            "material="
                + (loose == null ? "none" : loose.material())
                + " scoop="
                + SurveyData.get(level).quest().status(QuestStep.SCOOP),
            loose != null
                && loose.material().equals("loose_regolith")
                && SurveyData.get(level).quest().status(QuestStep.SCOOP) == StepStatus.PENDING);
    // A hammer chip from bare basalt, but not from rock with a block on top.
    BlockPos rock = at.offset(-3, 0, 0);
    level.setBlock(rock, MarsTerrainBlocks.VESICULAR_BASALT.get().defaultBlockState(), 2);
    p.getInventory().clearContent();
    give(p, 0, 3);
    ItemStack hammer = new ItemStack(MarsMachines.ROCK_HAMMER.get());
    use(p, level, hammer, rock);
    SampleData chip = firstSample(p).get(FieldComponents.SAMPLE.get());
    level.setBlock(rock.above(), Blocks.STONE.defaultBlockState(), 2);
    int before = count(p, MarsMachines.SAMPLE.get());
    use(p, level, hammer, rock);
    ok &=
        SelfTest.check(
            "sample.hammer_chip_from_bare_basalt",
            "the hammer on bare basalt with a tube makes a basalt chip and wears one use; rock under a block makes none",
            "chip="
                + (chip == null ? "none" : chip.material())
                + " wear="
                + hammer.getDamageValue()
                + " after covered="
                + count(p, MarsMachines.SAMPLE.get())
                + " (was "
                + before
                + ")",
            chip != null
                && chip.material().equals("basalt_chip")
                && hammer.getDamageValue() == 1
                && count(p, MarsMachines.SAMPLE.get()) == before);
    SurveyData.get(level).clearForTest();
    if (ok) {
      h.succeed();
    } else {
      h.fail("sample checks failed; see MARS-SELFTEST lines");
    }
  }

  @GameTest(template = "empty", batch = "mars_sample_refuse", timeoutTicks = 200)
  public static void sampleRefusalsGiveALineAndLoseNothing(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    freshJob(level);
    BlockPos at = h.absolutePos(new BlockPos(2, 2, 2));
    flatGround(level, at, 10);
    ServerPlayer p = survival(level, "[Refuse]", 2);
    give(p, 0, 4);
    BlockPos crust = at.offset(0, 0, 0);
    BlockPos ice = at.offset(2, 0, 0);
    BlockPos sand = at.offset(4, 0, 0);
    level.setBlock(crust, MarsTerrainBlocks.DURICRUST.get().defaultBlockState(), 2);
    level.setBlock(ice, MarsTerrainBlocks.GROUND_ICE.get().defaultBlockState(), 2);
    level.setBlock(sand, MarsTerrainBlocks.BASALTIC_SAND.get().defaultBlockState(), 2);
    ItemStack scoop = new ItemStack(MarsMachines.SAMPLE_SCOOP.get());
    use(p, level, scoop, crust);
    use(p, level, scoop, ice);
    boolean ok =
        SelfTest.check(
            "sample.scoop_refuses_crust_and_ice",
            "the scoop on duricrust or ground ice makes no sample, keeps the tubes and wears nothing",
            "samples="
                + count(p, MarsMachines.SAMPLE.get())
                + " tubes="
                + count(p, MarsMachines.SAMPLE_TUBE.get())
                + " wear="
                + scoop.getDamageValue(),
            count(p, MarsMachines.SAMPLE.get()) == 0
                && count(p, MarsMachines.SAMPLE_TUBE.get()) == 4
                && scoop.getDamageValue() == 0);
    // No tube: a line, no sample.
    p.getInventory().clearContent();
    use(p, level, scoop, sand);
    ok &=
        SelfTest.check(
            "sample.scoop_needs_a_tube",
            "the scoop on soil with no empty tube makes no sample",
            "samples=" + count(p, MarsMachines.SAMPLE.get()),
            count(p, MarsMachines.SAMPLE.get()) == 0 && scoop.getDamageValue() == 0);
    // Eight samples carried: a ninth is refused and the tube is kept.
    p.getInventory().clearContent();
    for (int i = 0; i < 8; i++) {
      p.getInventory()
          .items
          .set(9 + i, sampleOf("loose_regolith", level.dimension().location().toString()));
    }
    give(p, 0, 2);
    p.getInventory().selected = 8;
    use(p, level, scoop, sand);
    ok &=
        SelfTest.check(
            "sample.carry_limit",
            "with 8 survey samples in the pack a ninth is refused and the tubes are kept",
            "samples="
                + count(p, MarsMachines.SAMPLE.get())
                + " tubes="
                + count(p, MarsMachines.SAMPLE_TUBE.get()),
            count(p, MarsMachines.SAMPLE.get()) == 8
                && count(p, MarsMachines.SAMPLE_TUBE.get()) == 2);
    // Breaking the outcrop with the hammer drops the block as before and makes no sample.
    p.getInventory().clearContent();
    give(p, 0, 2);
    BlockPos rock = at.offset(-3, 0, 0);
    level.setBlock(rock, MarsTerrainBlocks.VESICULAR_BASALT.get().defaultBlockState(), 2);
    level.destroyBlock(rock, true, p);
    ok &=
        SelfTest.check(
            "sample.breaking_rock_makes_no_sample",
            "breaking the outcrop makes no survey sample; only a tube use does",
            "samples=" + count(p, MarsMachines.SAMPLE.get()),
            count(p, MarsMachines.SAMPLE.get()) == 0
                && count(p, MarsMachines.SAMPLE_TUBE.get()) == 2);
    if (ok) {
      h.succeed();
    } else {
      h.fail("sample refusal checks failed; see MARS-SELFTEST lines");
    }
  }

  @GameTest(template = "empty", batch = "mars_sample_bench", timeoutTicks = 300)
  public static void questAdvancesScoopThenBench(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    freshJob(level);
    BlockPos at = h.absolutePos(new BlockPos(2, 2, 2));
    flatGround(level, at, 10);
    BlockPos sand = at.offset(0, 0, 0);
    BlockPos benchPos = at.offset(-4, 1, 0);
    level.setBlock(sand, MarsTerrainBlocks.BASALTIC_SAND.get().defaultBlockState(), 2);
    level.setBlock(
        at.offset(3, 1, 0), MarsTerrainBlocks.VESICULAR_BASALT.get().defaultBlockState(), 2);
    level.setBlock(benchPos, MarsMachines.SAMPLE_BENCH.get().defaultBlockState(), 2);
    ServerPlayer p = survival(level, "[Bench]", 3);
    QuestService.apply(level, QuestEvent.of(QuestEvent.Kind.LANDING_DONE));
    // The real path: the locker plays the note and gives the kit.
    QuestService.useLocker(p, false);
    var q = SurveyData.get(level).quest();
    boolean ok =
        SelfTest.check(
            "quest.scoop_and_bench.start",
            "the locker gives the kit and the job waits at the scoop step",
            "active=" + q.active() + " scoops=" + count(p, MarsMachines.SAMPLE_SCOOP.get()),
            q.active() == QuestStep.SITE_A
                || q.active() == QuestStep.KIT
                || q.active() == QuestStep.SCOOP);
    // The bench is shut before the sample exists.
    var early = SampleService.useBench(p, ItemStack.EMPTY);
    ok &=
        SelfTest.check(
            "sample.bench_empty_hand_before_any_result",
            "the bench with an empty hand and no result says so and changes nothing",
            "result=" + early,
            early == SampleService.BenchResult.EMPTY);
    ItemStack scoop =
        p.getInventory().items.stream()
            .filter(s -> s.is(MarsMachines.SAMPLE_SCOOP.get()))
            .findFirst()
            .orElse(ItemStack.EMPTY);
    use(p, level, scoop, sand);
    ok &=
        SelfTest.check(
            "quest.scoop_and_bench.scoop",
            "the scoop step latches when the survey sample is taken",
            "scoop=" + q.status(QuestStep.SCOOP) + " active=" + q.active(),
            q.status(QuestStep.SCOOP) == StepStatus.DONE && q.active() == QuestStep.SITE_A);
    // The real bench block, with the sample in the hand.
    ItemStack sample = firstSample(p);
    p.setItemInHand(InteractionHand.MAIN_HAND, sample);
    var hit = new BlockHitResult(Vec3.atCenterOf(benchPos), Direction.UP, benchPos, false);
    ItemInteractionResult ir =
        level.getBlockState(benchPos).useItemOn(sample, level, p, InteractionHand.MAIN_HAND, hit);
    ok &=
        SelfTest.check(
            "quest.scoop_and_bench",
            "the bench takes the sample, keeps the result and latches bench_a; the sample item is gone",
            "interaction="
                + ir
                + " samples="
                + count(p, MarsMachines.SAMPLE.get())
                + " bench_a="
                + q.status(QuestStep.BENCH_A)
                + " results="
                + q.results()
                + " active="
                + q.active(),
            ir.consumesAction()
                && count(p, MarsMachines.SAMPLE.get()) == 0
                && q.status(QuestStep.BENCH_A) == StepStatus.DONE
                && q.results().size() == 1
                && q.results().get(0).material().equals("regolith_beside_basalt")
                && q.results().get(0).collector() == 1
                && q.active() == QuestStep.SITE_A);
    // Hana's field notes arrive on the J screen: the fake player is not in level.players(), so the
    // late-joiner path catches the planet entry up.
    mars.story.landing.LandingService.arrive(p);
    var rec = mars.story.landing.LandingData.get(level).rec(p.getUUID());
    ok &=
        SelfTest.check(
            "sample.journal_entry_unlocks",
            "the soil result unlocks the field notes entry for a player who was not there",
            "unlocked=" + rec.journal.isUnlocked("journal.field.soil"),
            rec.journal.isUnlocked("journal.field.soil"));
    var again = SampleService.useBench(p, ItemStack.EMPTY);
    ok &=
        SelfTest.check(
            "sample.bench_repeats_last_card",
            "an empty hand at the bench shows the last result card again",
            "result=" + again,
            again == SampleService.BenchResult.REPEATED);
    // A sample from another planet is refused and kept.
    ItemStack foreign = sampleOf("loose_regolith", "mars:planet_99");
    var other = SampleService.useBench(p, foreign);
    ok &=
        SelfTest.check(
            "sample.bench_refuses_other_planet",
            "a sample from another planet is not read and is not used up",
            "result=" + other + " count=" + foreign.getCount(),
            other == SampleService.BenchResult.OTHER_PLANET && foreign.getCount() == 1);
    // The Keeper number is the only player mark, and it survives a save.
    SurveyData d = SurveyData.get(level);
    ServerPlayer p2 = survival(level, "[BenchTwo]", 4);
    int k1 = d.keeperNumber(p.getUUID());
    int k2 = d.keeperNumber(p2.getUUID());
    CompoundTag tag = d.save(new CompoundTag(), level.registryAccess());
    SurveyData back = SurveyData.loadForTest(tag, level.registryAccess());
    ok &=
        SelfTest.check(
            "sample.keeper_numbers",
            "Keeper numbers are 1, 2 in order, stay the same on a second ask, and survive a save",
            "k1="
                + k1
                + " k2="
                + k2
                + " again="
                + d.keeperNumber(p.getUUID())
                + " loaded="
                + back.keeperNumber(p2.getUUID()),
            k1 == 1
                && k2 == 2
                && d.keeperNumber(p.getUUID()) == 1
                && back.keeperNumber(p2.getUUID()) == 2);
    d.clearForTest();
    if (ok) {
      h.succeed();
    } else {
      h.fail("scoop and bench checks failed; see MARS-SELFTEST lines");
    }
  }

  @GameTest(template = "empty", batch = "mars_sample_skip", timeoutTicks = 200)
  public static void benchDoesNothingIfTheJobHasNotReachedIt(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    freshJob(level);
    ServerPlayer p = survival(level, "[Skip]", 5);
    var q = SurveyData.get(level).quest();
    QuestService.apply(level, QuestEvent.of(QuestEvent.Kind.LANDING_DONE));
    String planet = level.dimension().location().toString();
    ItemStack sample = sampleOf("regolith_beside_basalt", planet);
    var shut = SampleService.useBench(p, sample);
    boolean ok =
        SelfTest.check(
            "quest.fails_if_skipped.bench_shut",
            "with the note unread the bench reads nothing: the sample stays, bench_a stays pending",
            "result="
                + shut
                + " count="
                + sample.getCount()
                + " bench_a="
                + q.status(QuestStep.BENCH_A),
            shut == SampleService.BenchResult.NOT_READY
                && sample.getCount() == 1
                && q.status(QuestStep.BENCH_A) == StepStatus.PENDING
                && q.results().isEmpty());
    // Leave one step out at a time: the ones that must hold, hold.
    // 1. The note is never read: a sample and a bench result cannot latch anything.
    SurveyData.get(level).clearForTest();
    QuestService.apply(level, QuestEvent.of(QuestEvent.Kind.LANDING_DONE));
    QuestService.apply(
        level, QuestEvent.of(QuestEvent.Kind.SAMPLED, "regolith_beside_basalt", 1, 1));
    QuestService.apply(
        level, QuestEvent.of(QuestEvent.Kind.ANALYSED, "regolith_beside_basalt", 1, 1));
    boolean noNote =
        q.status(QuestStep.BENCH_A) == StepStatus.PENDING
            && q.status(QuestStep.SCOOP) == StepStatus.PENDING;
    // 2. The scoop step is left out: a bench result alone cannot latch bench_a.
    SurveyData.get(level).clearForTest();
    QuestService.apply(level, QuestEvent.of(QuestEvent.Kind.LANDING_DONE));
    QuestService.apply(level, QuestEvent.of(QuestEvent.Kind.NOTE_READ));
    QuestService.apply(
        level, QuestEvent.of(QuestEvent.Kind.ANALYSED, "regolith_beside_basalt", 1, 1));
    boolean noScoop = q.status(QuestStep.BENCH_A) == StepStatus.PENDING;
    var shut2 = SampleService.useBench(p, sample);
    // 3. The kit and the walk to Site A are order-free by the spec (1.1): leaving them out does not
    // block the bench.
    SurveyData.get(level).clearForTest();
    QuestService.apply(level, QuestEvent.of(QuestEvent.Kind.LANDING_DONE));
    QuestService.apply(level, QuestEvent.of(QuestEvent.Kind.NOTE_READ));
    QuestService.apply(
        level, QuestEvent.of(QuestEvent.Kind.SAMPLED, "regolith_beside_basalt", 1, 1));
    QuestService.apply(
        level, QuestEvent.of(QuestEvent.Kind.ANALYSED, "regolith_beside_basalt", 1, 1));
    boolean orderFree = q.status(QuestStep.BENCH_A) == StepStatus.DONE;
    ok &=
        SelfTest.check(
            "quest.fails_if_skipped",
            "leaving out the note or the scoop step stops bench_a from latching; the kit and Site A walk are order-free",
            "noNote="
                + noNote
                + " noScoop="
                + noScoop
                + " benchShut="
                + shut2
                + " orderFree="
                + orderFree,
            noNote && noScoop && shut2 == SampleService.BenchResult.NOT_READY && orderFree);
    SurveyData.get(level).clearForTest();
    if (ok) {
      h.succeed();
    } else {
      h.fail("skip checks failed; see MARS-SELFTEST lines");
    }
  }

  @GameTest(template = "empty", batch = "mars_sample_site", timeoutTicks = 400)
  public static void siteAIsBuiltOnFlatGroundAndOnTheRealTerrain(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    freshJob(level);
    // The pre-terrain flat slab: stone with red sand on top, nothing else (the legacy_flat shape).
    BlockPos at = h.absolutePos(new BlockPos(2, 2, 2)).offset(0, 0, 0);
    flatGround(level, at, 14);
    SiteAService.placeAt(level, at);
    int basalt = 0;
    int sand = 0;
    boolean banner = false;
    for (int x = -10; x <= 10; x++) {
      for (int z = -10; z <= 10; z++) {
        for (int y = -1; y <= 6; y++) {
          var s = level.getBlockState(at.offset(x, y, z));
          if (s.is(MarsTerrainBlocks.VESICULAR_BASALT.get())) {
            basalt++;
          } else if (s.is(MarsTerrainBlocks.BASALTIC_SAND.get())) {
            sand++;
          } else if (s.is(Blocks.ORANGE_BANNER)) {
            banner = true;
          }
        }
      }
    }
    boolean ok =
        SelfTest.check(
            "sample.site_a_on_flat_ground",
            "Site A on flat red sand: two outcrops (24 basalt blocks) and a cairn (3), dark sand around them, an orange flag, nothing in the sky",
            "basalt=" + basalt + " sand=" + sand + " banner=" + banner,
            basalt == 27 && sand >= 40 && banner);
    // A scoop on the new sand finds soil beside basalt: the site really serves the quest.
    ServerPlayer p = survival(level, "[SiteA]", 6);
    give(p, 0, 2);
    BlockPos patch = null;
    for (int x = -8; x <= 8 && patch == null; x++) {
      for (int z = -6; z <= 7 && patch == null; z++) {
        if (level.getBlockState(at.offset(x, 0, z)).is(MarsTerrainBlocks.BASALTIC_SAND.get())) {
          patch = at.offset(x, 0, z);
        }
      }
    }
    if (patch != null) {
      use(p, level, new ItemStack(MarsMachines.SAMPLE_SCOOP.get()), patch);
    }
    SampleData d = firstSample(p).get(FieldComponents.SAMPLE.get());
    ok &=
        SelfTest.check(
            "sample.site_a_serves_the_quest",
            "a scoop on Site A's sand makes soil beside basalt",
            "material=" + (d == null ? "none" : d.material()),
            d != null && d.material().equals("regolith_beside_basalt"));
    // The real coordinates from the quest data, on the real generated terrain.
    SurveyData sd = SurveyData.get(level);
    boolean placedNow = SiteAService.ensure(level);
    boolean placedTwice = SiteAService.ensure(level);
    BlockPos cairn = SiteAService.cairn(level);
    int top =
        level.getHeight(
            net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            cairn.getX(),
            cairn.getZ());
    boolean flagUp =
        level
            .getBlockState(new BlockPos(cairn.getX(), top - 1, cairn.getZ()))
            .is(Blocks.ORANGE_BANNER);
    boolean cairnUp =
        level
            .getBlockState(new BlockPos(cairn.getX(), top - 2, cairn.getZ()))
            .is(MarsTerrainBlocks.VESICULAR_BASALT.get());
    ok &=
        SelfTest.check(
            "sample.site_a_real_terrain_once",
            "ensure() builds Site A at the data coordinates once: the cairn stands with its flag, and a second call builds nothing",
            "now="
                + placedNow
                + " again="
                + placedTwice
                + " flag="
                + flagUp
                + " cairn="
                + cairnUp
                + " flagged="
                + sd.siteAPlaced(),
            placedNow && !placedTwice && flagUp && cairnUp && sd.siteAPlaced());
    // Walking there latches the site step, once the note is read.
    QuestService.apply(level, QuestEvent.of(QuestEvent.Kind.LANDING_DONE));
    QuestService.apply(level, QuestEvent.of(QuestEvent.Kind.NOTE_READ));
    var site = mars.story.quest.QuestDefinitions.require().quest().site("site_a");
    BlockPos c = SampleService.siteWorld(level, site);
    p.setPos(c.getX() + 60.5, 100, c.getZ() + 0.5);
    QuestService.secondFor(p);
    boolean farAway = sd.quest().status(QuestStep.SITE_A) == StepStatus.PENDING;
    p.setPos(c.getX() + 3.5, 100, c.getZ() + 2.5);
    QuestService.secondFor(p);
    ok &=
        SelfTest.check(
            "quest.site_a_arrival",
            "60 blocks from Site A the walk does not count; inside its radius the site step latches",
            "far=" + farAway + " near=" + sd.quest().status(QuestStep.SITE_A),
            farAway && sd.quest().status(QuestStep.SITE_A) == StepStatus.DONE);
    sd.clearForTest();
    if (ok) {
      h.succeed();
    } else {
      h.fail("Site A checks failed; see MARS-SELFTEST lines");
    }
  }

  @GameTest(template = "empty", batch = "mars_sample_dome", timeoutTicks = 200)
  public static void theDomeHasHanasBenchAndOlderDomesGetOne(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    freshJob(level);
    BlockPos origin = h.absolutePos(new BlockPos(0, 1, 0));
    LandingGameTests.scrub(level, origin);
    StarterDome.place(level, origin, 3);
    BlockPos bench =
        origin.offset(
            mars.dome.DomeTemplate.SAMPLE_BENCH_X, 1, mars.dome.DomeTemplate.SAMPLE_BENCH_Z);
    boolean placed = level.getBlockState(bench).is(MarsMachines.SAMPLE_BENCH.get());
    boolean inGreenhouse =
        mars.dome.DomeTemplate.roomAt(
                mars.dome.DomeTemplate.SAMPLE_BENCH_X, 1, mars.dome.DomeTemplate.SAMPLE_BENCH_Z)
            == mars.dome.DomeTemplate.Room.GREENHOUSE;
    // A dome placed before this slice has no bench: arrival adds it in the empty cell only.
    level.setBlock(bench, Blocks.AIR.defaultBlockState(), 2);
    StarterDome.ensureSampleBench(level, origin);
    boolean added = level.getBlockState(bench).is(MarsMachines.SAMPLE_BENCH.get());
    level.setBlock(bench, Blocks.STONE.defaultBlockState(), 2);
    StarterDome.ensureSampleBench(level, origin);
    boolean kept = level.getBlockState(bench).is(Blocks.STONE);
    boolean ok =
        SelfTest.check(
            "sample.dome_has_bench",
            "the starting dome has Hana's bench in the Greenhouse annex; an older dome gets one in the empty cell and nothing is overwritten",
            "placed="
                + placed
                + " greenhouse="
                + inGreenhouse
                + " added="
                + added
                + " keptOtherBlock="
                + kept,
            placed && inGreenhouse && added && kept);
    LandingGameTests.scrub(level, origin);
    if (ok) {
      h.succeed();
    } else {
      h.fail("dome bench checks failed; see MARS-SELFTEST lines");
    }
  }
}
