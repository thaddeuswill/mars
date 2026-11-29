package mars.sample;

import java.util.List;
import mars.monitor.view.Fmt;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;

final class SurfaceSampleItem extends Item {
  SurfaceSampleItem(Properties properties) {
    super(properties);
  }

  static ItemStack create(ServerLevel level, BlockPos site, Block block, double sol) {
    CompoundTag sample = new CompoundTag();
    sample.putString("planet", level.dimension().location().toString());
    sample.putLong("site", site.asLong());
    sample.putString("material", BuiltInRegistries.BLOCK.getKey(block).toString());
    sample.putDouble("sol", sol);
    ItemStack stack = new ItemStack(SampleReturn.SAMPLE.get());
    stack.set(DataComponents.CUSTOM_DATA, CustomData.of(sample));
    return stack;
  }

  static boolean fromSite(ItemStack stack, ServerLevel level, BlockPos site) {
    if (!stack.is(SampleReturn.SAMPLE.get()) || site == null) {
      return false;
    }
    CompoundTag label = label(stack);
    Block material = material(label);
    return label.contains("site", Tag.TAG_LONG)
        && label.getLong("site") == site.asLong()
        && label.getString("planet").equals(level.dimension().location().toString())
        && label.contains("sol", Tag.TAG_DOUBLE)
        && Double.isFinite(label.getDouble("sol"))
        && label.getDouble("sol") >= 0
        && material != null
        && material.defaultBlockState().is(SampleReturn.LOOSE_SOIL);
  }

  @Override
  public void appendHoverText(
      ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
    CompoundTag label = label(stack);
    Block material = material(label);
    if (material != null && label.contains("sol", Tag.TAG_DOUBLE)) {
      tooltip.add(
          Component.translatable(
                  "sample_return.tooltip",
                  Component.translatable(material.getDescriptionId()),
                  Component.translatable("sample_return.site_name"),
                  Fmt.number(label.getDouble("sol"), 1))
              .withStyle(ChatFormatting.GRAY));
    }
  }

  private static CompoundTag label(ItemStack stack) {
    return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
  }

  private static Block material(CompoundTag label) {
    ResourceLocation id = ResourceLocation.tryParse(label.getString("material"));
    return id == null || !BuiltInRegistries.BLOCK.containsKey(id)
        ? null
        : BuiltInRegistries.BLOCK.get(id);
  }
}
