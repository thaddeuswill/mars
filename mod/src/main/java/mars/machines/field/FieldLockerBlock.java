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
 * The Field locker in the Suit Room (build spec 2.4): right-click fills the suit air, plays Hana's
 * recorded note the first time, and hands out the field kit or re-issues what is lost. It holds no
 * items, so nothing in it can run out. Sneak-click plays the note again. Cost: one saved-data
 * lookup per click.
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
      QuestService.useLocker(sp, sp.isShiftKeyDown());
    }
    return InteractionResult.sidedSuccess(level.isClientSide);
  }
}
