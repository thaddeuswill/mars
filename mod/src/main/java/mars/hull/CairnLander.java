package mars.hull;

import java.util.ArrayList;
import java.util.List;
import mars.dome.LanderTemplate;
import mars.dome.LanderTemplate.Cell;
import mars.dome.LanderTemplate.Kind;
import mars.habitat.HabitatBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Installs the parked cargo lander without changing anything except checked air cells. */
public final class CairnLander {
  // Invented placement within Cairn's flat pad. Keep the southeast survey route and east solar
  // apron free. The south-facing ramp of the north site points toward the Ops windows.
  private static final BlockPos NORTH_OFFSET = new BlockPos(4, 0, -24);
  private static final BlockPos WEST_OFFSET = new BlockPos(-24, 0, 2);

  private CairnLander() {}

  /** Tries the north apron first, then the west. Returns null if neither footprint is free. */
  public static BlockPos install(ServerLevel level, BlockPos domeOrigin) {
    BlockPos north = domeOrigin.offset(NORTH_OFFSET);
    if (placeIfClear(level, north)) {
      return north;
    }
    BlockPos west = domeOrigin.offset(WEST_OFFSET);
    return placeIfClear(level, west) ? west : null;
  }

  /**
   * Place at an exact ground-level origin after checking the full ship envelope and its approach.
   * An obstruction never results in a partly placed structure.
   */
  public static boolean placeIfClear(ServerLevel level, BlockPos origin) {
    BlockPos top =
        origin.offset(
            LanderTemplate.SIZE_X - 1, LanderTemplate.SIZE_Y - 1, LanderTemplate.SIZE_Z - 1);
    if (level.isOutsideBuildHeight(origin)
        || level.isOutsideBuildHeight(top)
        || !level.getWorldBorder().isWithinBounds(origin)
        || !level.getWorldBorder().isWithinBounds(top)) {
      return false;
    }
    for (int cx = origin.getX() >> 4; cx <= top.getX() >> 4; cx++) {
      for (int cz = origin.getZ() >> 4; cz <= top.getZ() >> 4; cz++) {
        level.getChunk(cx, cz);
      }
    }

    var target = new BlockPos.MutableBlockPos();
    for (int x = origin.getX(); x <= top.getX(); x++) {
      for (int z = origin.getZ(); z <= top.getZ(); z++) {
        for (int y = origin.getY() + 1; y <= top.getY(); y++) {
          if (!level.getBlockState(target.set(x, y, z)).isAir()) {
            return false;
          }
        }
      }
    }

    List<Cell> cells = LanderTemplate.cells();
    for (Cell cell : cells) {
      if (cell.y() == 1 && !supports(level, origin.offset(cell.x(), 0, cell.z()))) {
        return false;
      }
    }
    // Flat ground before the first stair, at the south edge of the clear envelope.
    for (int x = 6; x <= 8; x++) {
      for (int z = 17; z < LanderTemplate.SIZE_Z; z++) {
        if (!supports(level, origin.offset(x, 0, z))) {
          return false;
        }
      }
    }

    List<PreviousCell> placed = new ArrayList<>(cells.size());
    for (Cell cell : cells) {
      BlockPos pos = origin.offset(cell.x(), cell.y(), cell.z());
      BlockState original = level.getBlockState(pos);
      if (!original.isAir() || !level.setBlock(pos, stateFor(cell.kind()), Block.UPDATE_CLIENTS)) {
        for (PreviousCell previous : placed.reversed()) {
          level.setBlock(previous.pos(), previous.state(), Block.UPDATE_CLIENTS);
        }
        return false;
      }
      placed.add(new PreviousCell(pos, original));
    }
    for (Cell cell : cells) {
      if (cell.kind() == Kind.SALVAGE) {
        nameSalvage(level, origin.offset(cell.x(), cell.y(), cell.z()));
      }
    }
    return true;
  }

  private record PreviousCell(BlockPos pos, BlockState state) {}

  private static boolean supports(ServerLevel level, BlockPos ground) {
    return level.getBlockState(ground).isFaceSturdy(level, ground, Direction.UP);
  }

  private static BlockState stateFor(Kind kind) {
    return switch (kind) {
      case HULL -> HullBlocks.HULL_PLATE.get().defaultBlockState();

      case GLASS -> HullBlocks.HULL_GLASS.get().defaultBlockState();
      case DARK, FRAME -> HullBlocks.STATION_FRAME.get().defaultBlockState();
      case FOOT, DECK -> HullBlocks.STATION_TREAD.get().defaultBlockState();
      case STRIPE -> HullBlocks.STATION_SAFETY.get().defaultBlockState();
      case HATCH -> HullBlocks.STATION_HATCH.get().defaultBlockState();
      case RAMP ->
          HullBlocks.STATION_RAMP
              .get()
              .defaultBlockState()
              .setValue(StairBlock.FACING, Direction.NORTH);
      case LIGHT -> HullBlocks.HULL_LIGHT.get().defaultBlockState();
      case MAST -> HullBlocks.STATION_MAST.get().defaultBlockState();
      case CARGO -> HullBlocks.STATION_CARGO.get().defaultBlockState();
      case DISH -> HullBlocks.ROOF_DISH.get().defaultBlockState();
      case INSIGNIA -> HullBlocks.STATION_INSIGNIA.get().defaultBlockState();
      case SALVAGE -> HabitatBlocks.STOWAGE_CRATE.get().defaultBlockState();
    };
  }

  private static void nameSalvage(ServerLevel level, BlockPos pos) {
    if (level.getBlockEntity(pos) instanceof BaseContainerBlockEntity crate) {
      crate.applyComponents(
          DataComponentMap.EMPTY,
          DataComponentPatch.builder()
              .set(
                  DataComponents.CUSTOM_NAME,
                  Component.translatableWithFallback("lander.salvage_name", "Cairn Salvage"))
              .build());
      crate.setChanged();
    }
  }
}
