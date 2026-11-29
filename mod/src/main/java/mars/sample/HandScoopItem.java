package mars.sample;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

final class HandScoopItem extends Item {
  HandScoopItem(Properties properties) {
    super(properties);
  }

  @Override
  public InteractionResult useOn(UseOnContext context) {
    if (context.getPlayer() instanceof ServerPlayer player) {
      return SampleReturn.scoop(player, context.getClickedPos());
    }
    return InteractionResult.PASS;
  }
}
