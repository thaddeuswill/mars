package mars.sample;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * The 20 L canister of station water (docs/design/water-station-plan.md 2.4). A player carries at
 * most {@link #CARRY_LIMIT}. Not used by the station yet: the pour into the habitat store is slice
 * W6. The limit is a compile-time constant so a unit test can compare it with {@code
 * data/mars/field/water_station.json}.
 */
public final class WaterCanister extends Item {
  public static final int CARRY_LIMIT = 2;

  WaterCanister() {
    super(new Item.Properties().stacksTo(CARRY_LIMIT));
  }

  @Override
  public void appendHoverText(
      ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
    tooltip.add(
        Component.translatable("item.mars.water_canister.tooltip").withStyle(ChatFormatting.GRAY));
    tooltip.add(
        Component.translatable("item.mars.water_canister.note").withStyle(ChatFormatting.GRAY));
  }
}
