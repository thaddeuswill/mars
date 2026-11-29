package mars.selftest;

import mars.hull.HullBlocks;
import mars.hull.StarterDome;
import mars.sample.SampleReturn;
import mars.sample.SampleReturnData;
import mars.story.landing.LandingService;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The sample-return loop through the Cairn bench and actual scoop item. */
@GameTestHolder("mars")
@PrefixGameTestTemplate(false)
public final class SampleReturnGameTests {
  private SampleReturnGameTests() {}

  @GameTest(template = "empty", batch = "mars_sample_return", timeoutTicks = 300)
  public static void collectAndFileSurfaceSample(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos origin = helper.absolutePos(new BlockPos(0, 2, 0));
    BlockPos previousOrigin = StarterDome.data(level).origin();
    var previousQuest = SampleReturn.data(level);
    level.getDataStorage().set("mars_sample_return", new SampleReturnData());
    StarterDome.data(level).setOriginForTest(origin);
    try {
      runSampleReturn(helper, level, origin);
    } finally {
      level.getDataStorage().set("mars_sample_return", previousQuest);
      StarterDome.data(level).setOriginForTest(previousOrigin);
    }
  }

  private static void runSampleReturn(GameTestHelper helper, ServerLevel level, BlockPos origin) {
    BlockPos site = origin.offset(11, 0, 20);
    for (BlockPos surface : new BlockPos[] {site, site.east()}) {
      level.setBlockAndUpdate(surface.below(), Blocks.STONE.defaultBlockState());
      level.setBlockAndUpdate(surface, Blocks.RED_SAND.defaultBlockState());
      level.setBlockAndUpdate(surface.above(), Blocks.AIR.defaultBlockState());
      level.setBlockAndUpdate(surface.above(2), Blocks.AIR.defaultBlockState());
    }
    for (BlockPos pad : new BlockPos[] {origin.offset(6, 0, 32), origin.offset(16, 0, 37)}) {
      for (BlockPos floor : BlockPos.betweenClosed(pad.offset(-1, 0, -1), pad.offset(1, 0, 1))) {
        level.setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
        for (int y = 1; y <= 3; y++) {
          level.setBlockAndUpdate(floor.above(y), Blocks.AIR.defaultBlockState());
        }
      }
    }
    var player = LandingGameTests.player(level, "[Sample]", 9);
    mars.story.landing.LandingData.get(level).forgetForTest(player.getUUID());
    BlockPos crack = origin.offset(0, 2, 12);
    level.setBlockAndUpdate(crack, HullBlocks.HULL_PLATE.get().defaultBlockState());
    BlockPos furnished = origin.offset(2, 1, 12);
    level.setBlockAndUpdate(furnished, Blocks.OAK_PLANKS.defaultBlockState());
    SampleReturn.install(level, origin);
    var quest = SampleReturn.data(level);
    BlockPos bench = quest.bench();
    boolean ok =
        SelfTest.check(
            "sample_return.landmarks",
            "the bench fits beside existing furniture and the marked patch is installed",
            "bench=" + bench + " site=" + quest.site(),
            origin.offset(3, 1, 12).equals(bench)
                && site.equals(quest.site())
                && level.getBlockState(furnished).is(Blocks.OAK_PLANKS));
    if (!ok) {
      helper.fail("Sample Return landmarks are missing");
      return;
    }
    placePlayer(player, bench.south());
    SampleReturn.interact(player, bench);
    boolean withheld = inventoryItem(player, "hand_scoop").isEmpty();
    LandingService.arrive(player);
    LandingService.skipAll(player);
    SampleReturn.interact(player, bench);
    ItemStack scoop = inventoryItem(player, "hand_scoop");
    ok &=
        SelfTest.check(
            "sample_return.briefing_issues_scoop",
            "the bench waits for Landing, then issues the scoop",
            "withheld=" + withheld + " scoop=" + scoop,
            withheld && !scoop.isEmpty());
    if (!scoop.isEmpty()) {
      placePlayer(player, site.above());
      useScoop(player, scoop, site.east().above());
      boolean wrongTargetRejected = inventoryItem(player, "surface_sample").isEmpty();
      useScoop(player, scoop, site);
      ItemStack sample = inventoryItem(player, "surface_sample");
      ok &=
          SelfTest.check(
              "sample_return.only_the_marked_patch",
              "the landmark yields nothing and the marked soil yields a sample without breaking",
              "wrongTargetRejected=" + wrongTargetRejected + " sample=" + sample,
              wrongTargetRejected
                  && !sample.isEmpty()
                  && level.getBlockState(site).is(Blocks.RED_SAND));
      placePlayer(player, bench.south());
      SampleReturn.interact(player, bench);
      ok &=
          SelfTest.check(
              "sample_return.filed_once",
              "the bench accepts the sample and records completion",
              "completed=" + quest.completed(player.getUUID()),
              quest.completed(player.getUUID())
                  && inventoryItem(player, "surface_sample").isEmpty());
      SampleReturn.interact(player, bench);
      var reloaded =
          SampleReturnData.load(
              quest.save(new CompoundTag(), level.registryAccess()), level.registryAccess());
      ok &=
          SelfTest.check(
              "sample_return.save_roundtrip",
              "the bench, collection site and accepted report survive saving",
              "bench=" + reloaded.bench() + " site=" + reloaded.site(),
              bench.equals(reloaded.bench())
                  && site.equals(reloaded.site())
                  && reloaded.completed(player.getUUID()));
      ok &=
          SelfTest.check(
              "sample_return.repeat_brief",
              "returning to the bench preserves completion and gives no second sample",
              "completed=" + quest.completed(player.getUUID()),
              quest.completed(player.getUUID())
                  && inventoryItem(player, "surface_sample").isEmpty());
      ItemStack drill = inventoryItem(player, "core_drill");
      boolean coreSites = !drill.isEmpty() && quest.drySite() != null && quest.iceSite() != null;
      ok &=
          SelfTest.check(
              "core_survey.kit",
              "filing the surface sample issues the drill and establishes two core sites",
              "dry=" + quest.drySite() + " ice=" + quest.iceSite(),
              coreSites);
      if (coreSites) {
        placePlayer(player, quest.drySite().south());
        useScoop(player, drill, quest.drySite());
        boolean dryCollected = !inventoryItem(player, "survey_core").isEmpty();
        placePlayer(player, bench.south());
        SampleReturn.interact(player, bench);
        ok &=
            SelfTest.check(
                "core_survey.dry_recovery",
                "filing a dry core consumes it and keeps the second site open",
                "dry=" + quest.dryFiled(player.getUUID()),
                dryCollected
                    && quest.dryFiled(player.getUUID())
                    && !quest.iceFiled(player.getUUID())
                    && inventoryItem(player, "survey_core").isEmpty());
        placePlayer(player, quest.iceSite().south());
        useScoop(player, drill, quest.iceSite());
        boolean iceCollected = !inventoryItem(player, "survey_core").isEmpty();
        placePlayer(player, bench.south());
        SampleReturn.interact(player, bench);
        var coreSave =
            SampleReturnData.load(
                quest.save(new CompoundTag(), level.registryAccess()), level.registryAccess());
        ok &=
            SelfTest.check(
                "core_survey.confirmed_saved",
                "the second core confirms ice and the result survives a save round trip",
                "ice=" + coreSave.iceFiled(player.getUUID()),
                iceCollected
                    && coreSave.dryFiled(player.getUUID())
                    && coreSave.iceFiled(player.getUUID())
                    && inventoryItem(player, "survey_core").isEmpty());
      }
    }
    if (ok) {
      helper.succeed();
    } else {
      helper.fail("Sample Return checks failed");
    }
  }

  private static void placePlayer(ServerPlayer player, BlockPos pos) {
    player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
  }

  private static ItemStack inventoryItem(ServerPlayer player, String path) {
    var item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("mars", path));
    for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
      ItemStack stack = player.getInventory().getItem(i);
      if (stack.is(item)) {
        return stack;
      }
    }
    return ItemStack.EMPTY;
  }

  private static void useScoop(ServerPlayer player, ItemStack scoop, BlockPos pos) {
    var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
    scoop.useOn(
        new UseOnContext(player.serverLevel(), player, InteractionHand.MAIN_HAND, scoop, hit));
  }
}
