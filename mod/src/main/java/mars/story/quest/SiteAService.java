package mars.story.quest;

import java.util.ArrayList;
import java.util.List;
import mars.sample.SiteALayout;
import mars.world.MarsTerrainBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Builds Site A (build spec 3.4) the first time the survey job needs it: two dark basalt outcrops,
 * dark sand around them and a marker cairn with an orange flag, at the offset in {@code
 * quests/first_sample.json}. It works on the ground as it finds it, column by column, so it does
 * not depend on the terrain mode: on the old flat world and on the noise terrain alike. It only
 * sets blocks at or one block under the ground surface (never inside the dome and never under what
 * a player built), and only once per planet ({@link SurveyData#siteAPlaced()}).
 *
 * <p>Cost: once per planet, about 170 columns, a few chunks loaded or generated, a few milliseconds
 * to tens of milliseconds; then nothing.
 */
public final class SiteAService {
  private static final Logger LOG = LoggerFactory.getLogger("mars");

  private SiteAService() {}

  /** Place Site A if this planet has not got it yet. Returns true when it was placed now. */
  public static boolean ensure(ServerLevel level) {
    SurveyData d = SurveyData.get(level);
    if (d.siteAPlaced()) {
      return false;
    }
    place(level);
    d.setSiteAPlaced(true);
    return true;
  }

  /** The blocks of the site, placed on the ground. Public for tests. */
  public static void place(ServerLevel level) {
    var site = QuestDefinitions.require().quest().site("site_a");
    placeAt(level, SampleService.siteWorld(level, site));
  }

  /** The same, centred on {@code c} (x and z are used). Public so a test can use flat ground. */
  public static void placeAt(ServerLevel level, BlockPos c) {
    List<SiteALayout.Column> cols = SiteALayout.columns();
    // First read every column's ground, then build, so a column's own blocks never raise another's.
    List<Integer> tops = new ArrayList<>();
    for (SiteALayout.Column col : cols) {
      int x = c.getX() + col.dx();
      int z = c.getZ() + col.dz();
      level.getChunk(x >> 4, z >> 4);
      tops.add(level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z));
    }
    BlockState basalt = MarsTerrainBlocks.VESICULAR_BASALT.get().defaultBlockState();
    BlockState sand = MarsTerrainBlocks.BASALTIC_SAND.get().defaultBlockState();
    for (int i = 0; i < cols.size(); i++) {
      SiteALayout.Column col = cols.get(i);
      int top = tops.get(i);
      BlockPos g = new BlockPos(c.getX() + col.dx(), top, c.getZ() + col.dz());
      switch (col.part()) {
        case BASALT -> {
          for (int h = 0; h < col.height(); h++) {
            level.setBlock(g.above(h), basalt, Block.UPDATE_CLIENTS);
          }
        }
        case SAND -> {
          // The ground itself turns dark when it is loose; otherwise a block of sand lies on it.
          BlockState under = level.getBlockState(g.below());
          if (under.is(SampleServiceTags.LOOSE)) {
            level.setBlock(g.below(), sand, Block.UPDATE_CLIENTS);
          } else if (level.getBlockState(g).isAir()) {
            level.setBlock(g, sand, Block.UPDATE_CLIENTS);
          }
        }
        case CAIRN -> {
          for (int h = 0; h < col.height(); h++) {
            level.setBlock(g.above(h), basalt, Block.UPDATE_CLIENTS);
          }
          level.setBlock(
              g.above(col.height()),
              Blocks.ORANGE_BANNER.defaultBlockState(),
              Block.UPDATE_CLIENTS);
        }
      }
    }
    int cairnGround = c.getY();
    for (int i = 0; i < cols.size(); i++) {
      if (cols.get(i).part() == SiteALayout.Part.CAIRN) {
        cairnGround = tops.get(i);
      }
    }
    LOG.info(
        "Survey Site A placed at x {} z {} (cairn ground y {}) in {}",
        c.getX(),
        c.getZ(),
        cairnGround,
        level.dimension().location());
  }

  /** Where the marker cairn stands, for a test or a command: x and z of the world. */
  public static BlockPos cairn(ServerLevel level) {
    var site = QuestDefinitions.require().quest().site("site_a");
    BlockPos c = SampleService.siteWorld(level, site);
    return new BlockPos(c.getX() + SiteALayout.CAIRN_X, 0, c.getZ() + SiteALayout.CAIRN_Z);
  }
}
