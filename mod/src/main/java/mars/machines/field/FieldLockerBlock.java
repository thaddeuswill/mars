package mars.machines.field;

import com.mojang.serialization.MapCodec;
import mars.story.quest.QuestService;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Field locker in the Suit Room: right-click fills the suit air. It holds no items, so nothing
 * in it can run out. It issues no kit: Hana's Sample Bench issues the scoop and the drill. Cost:
 * one saved-data lookup per click.
 */
public class FieldLockerBlock extends HorizontalDirectionalBlock {
  public static final MapCodec<FieldLockerBlock> CODEC = simpleCodec(FieldLockerBlock::new);

  public FieldLockerBlock(Properties properties) {
    super(properties);
    registerDefaultState(
        stateDefinition.any().setValue(FACING, net.minecraft.core.Direction.NORTH));
  }

  @Override
  protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
    return CODEC;
  }

  @Override
  protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
    builder.add(FACING);
  }

  @Override
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
  }

  @Override
  protected InteractionResult useWithoutItem(
      BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
    if (player instanceof ServerPlayer sp) {
      QuestService.useLocker(sp);
    }
    return InteractionResult.sidedSuccess(level.isClientSide);
  }
}
