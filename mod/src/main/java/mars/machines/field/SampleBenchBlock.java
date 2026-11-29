package mars.machines.field;

import mars.story.quest.SampleService;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Hana's bench (build spec 4.1), in the dome's Greenhouse. Right-click with a survey sample: the
 * bench reads it, keeps the result and shows a result card. Right-click with an empty hand: the
 * last result card again. Game-sized version of a real idea: Phoenix carried tiny ovens and a
 * portable lab to Mars (NTRS 20170001700, docs/science/machine-references.md); the bench itself is
 * game design. Unpowered and menu-free: nothing here can block a Blackout or a save. Cost: one
 * saved-data lookup per click.
 */
public class SampleBenchBlock extends Block {
  public SampleBenchBlock(Properties properties) {
    super(properties);
  }

  @Override
  protected ItemInteractionResult useItemOn(
      ItemStack stack,
      BlockState state,
      Level level,
      BlockPos pos,
      Player player,
      InteractionHand hand,
      BlockHitResult hit) {
    if (stack.get(FieldComponents.SAMPLE.get()) == null) {
      return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    if (player instanceof ServerPlayer sp) {
      SampleService.useBench(sp, stack);
    }
    return ItemInteractionResult.sidedSuccess(level.isClientSide);
  }

  @Override
  protected InteractionResult useWithoutItem(
      BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
    if (player instanceof ServerPlayer sp) {
      SampleService.useBench(sp, ItemStack.EMPTY);
    }
    return InteractionResult.sidedSuccess(level.isClientSide);
  }
}
