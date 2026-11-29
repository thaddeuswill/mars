package mars.machines.field;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * A field item with a plain tooltip: its own {@code .tooltip} line and, when the language file has
 * one, a {@code .real} line naming the real tool it is based on. Honest about what works: the
 * {@code .soon} line says what the build does not do yet.
 */
public class FieldItem extends Item {
  private final String id;

  public FieldItem(String id, Item.Properties properties) {
    super(properties);
    this.id = id;
  }

  @Override
  public void appendHoverText(
      ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
    for (String suffix : new String[] {".tooltip", ".real", ".soon"}) {
      tooltip.add(
          Component.translatable("item.mars." + id + suffix).withStyle(ChatFormatting.GRAY));
    }
  }
}
