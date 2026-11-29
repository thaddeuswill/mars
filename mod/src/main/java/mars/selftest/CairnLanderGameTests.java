package mars.selftest;

import mars.dome.LanderTemplate;
import mars.hull.CairnLander;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("mars")
@PrefixGameTestTemplate(false)
public final class CairnLanderGameTests {
  private CairnLanderGameTests() {}

  @GameTest(template = "empty", batch = "mars_cairn_lander", timeoutTicks = 300)
  public static void onlyBuildsOnAClearSupportedApron(GameTestHelper helper) {
    var level = helper.getLevel();
    BlockPos origin = helper.absolutePos(new BlockPos(0, 66, 0));
    for (BlockPos floor :
        BlockPos.betweenClosed(
            origin, origin.offset(LanderTemplate.SIZE_X - 1, 0, LanderTemplate.SIZE_Z - 1))) {
      level.setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
    }
    var first = LanderTemplate.cells().getFirst();
    BlockPos firstPos = origin.offset(first.x(), first.y(), first.z());
    BlockPos obstruction = origin.offset(LanderTemplate.SIZE_X / 2, 7, LanderTemplate.SIZE_Z / 2);
    level.setBlockAndUpdate(obstruction, Blocks.OAK_PLANKS.defaultBlockState());
    boolean refused = !CairnLander.placeIfClear(level, origin);
    boolean ok =
        SelfTest.check(
            "cairn_lander.safe_refusal",
            "an occupied column preserves the player block and leaves the template unplaced",
            "refused=" + refused,
            refused
                && level.getBlockState(obstruction).is(Blocks.OAK_PLANKS)
                && level.getBlockState(firstPos).isAir());
    level.setBlockAndUpdate(obstruction, Blocks.AIR.defaultBlockState());
    boolean placed = CairnLander.placeIfClear(level, origin);
    long installed =
        LanderTemplate.cells().stream()
            .filter(
                cell -> !level.getBlockState(origin.offset(cell.x(), cell.y(), cell.z())).isAir())
            .count();
    ok &=
        SelfTest.check(
            "cairn_lander.complete_template",
            "the supported apron receives every template component",
            "placed=" + placed + " installed=" + installed,
            placed && installed == LanderTemplate.cells().size());
    boolean duplicated = CairnLander.placeIfClear(level, origin);
    ok &=
        SelfTest.check(
            "cairn_lander.no_second_write",
            "a second install leaves the existing ship in place",
            "duplicated=" + duplicated,
            !duplicated && !level.getBlockState(firstPos).isAir());
    if (ok) {
      helper.succeed();
    } else {
      helper.fail("Cairn lander placement checks failed");
    }
  }
}
