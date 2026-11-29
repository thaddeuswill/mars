package mars.machines.field;

import java.util.List;
import mars.sample.SampleMaterial;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * The filled tube: a survey sample. Stacks to 1 and carries a {@link SampleData}. It is not a
 * crafting input and not a resource: the bench reads it and it is gone. Tooltip lines are honest
 * about what it is for and where it came from.
 */
public class SampleItem extends Item {
  public SampleItem(Item.Properties properties) {
    super(properties.stacksTo(1));
  }

  @Override
  public void appendHoverText(
      ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
    SampleData d = stack.get(FieldComponents.SAMPLE.get());
    if (d != null) {
      SampleMaterial m = SampleMaterial.byId(d.material());
      Component name =
          m == null
              ? Component.translatable("sample.material.unknown")
              : Component.translatable(mars.sample.ResultCards.nameKey(m));
      tooltip.add(name.copy().withStyle(ChatFormatting.GOLD));
      tooltip.add(
          Component.translatable("sample.tooltip.sol", d.sol()).withStyle(ChatFormatting.GRAY));
      tooltip.add(place(d).withStyle(ChatFormatting.GRAY));
      tooltip.add(label(d, name).withStyle(ChatFormatting.DARK_GRAY));
    }
    tooltip.add(Component.translatable("item.mars.sample.tooltip").withStyle(ChatFormatting.GRAY));
    tooltip.add(Component.translatable("item.mars.sample.real").withStyle(ChatFormatting.GRAY));
    tooltip.add(Component.translatable("item.mars.sample.game").withStyle(ChatFormatting.GRAY));
  }

  /** "About 120 blocks south and 70 blocks west of the airlock". */
  static net.minecraft.network.chat.MutableComponent place(SampleData d) {
    int e = Math.abs(d.east());
    int s = Math.abs(d.south());
    Component ew = Component.translatable(d.east() < 0 ? "landing.dir.west" : "landing.dir.east");
    Component ns =
        Component.translatable(d.south() < 0 ? "landing.dir.north" : "landing.dir.south");
    if (e == 0 && s == 0) {
      return Component.translatable("sample.tooltip.place0");
    }
    if (e == 0) {
      return Component.translatable("sample.tooltip.place1", s, ns);
    }
    if (s == 0) {
      return Component.translatable("sample.tooltip.place1", e, ew);
    }
    return Component.translatable("sample.tooltip.place2", s, ns, e, ew);
  }

  /** The auto label: sol, site, material. No free text. */
  static net.minecraft.network.chat.MutableComponent label(SampleData d, Component material) {
    Component site =
        d.site().isEmpty()
            ? Component.translatable("sample.site.none")
            : Component.translatable("sample.site." + d.site());
    return Component.translatable("sample.label.auto", d.sol(), site, material);
  }
}
