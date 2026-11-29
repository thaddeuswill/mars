package mars.sample;

import java.util.List;
import mars.planets.PlanetManager;
import mars.world.MarsTerrainBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

/** Two shallow core sites for the early survey. Only the returned core counts as evidence. */
final class CoreSurvey {
  private CoreSurvey() {}

  static void atBench(ServerPlayer player, SampleReturnData data, BlockPos origin) {
    var level = player.serverLevel();
    var id = player.getUUID();
    if (data.iceFiled(id)) {
      FieldWater.atBench(player, data);
      return;
    }
    if (origin != null) {
      if (data.drySite() == null) {
        install(level, origin, data, false);
      }
      if (data.iceSite() == null) {
        install(level, origin, data, true);
      }
    }
    if (data.drySite() == null || data.iceSite() == null) {
      tell(player, "unavailable");
      return;
    }

    // If both cores are carried, file the ice result first so a dry result cannot delay completion.
    if (file(player, data, data.iceSite(), true)) {
      tell(player, "confirmed");
      FieldWater.atBench(player, data);
      return;
    }
    if (!data.dryFiled(id) && file(player, data, data.drySite(), false)) {
      tell(player, "dry", coords(data.iceSite()));
      return;
    }
    boolean hasDrill = player.getInventory().contains(new ItemStack(SampleReturn.DRILL.get()));
    if (!hasDrill && !player.getInventory().add(new ItemStack(SampleReturn.DRILL.get()))) {
      player.sendSystemMessage(Component.translatable("sample_return.inventory_full"));
      return;
    }
    if (data.dryFiled(id)) {
      tell(player, "retry", coords(data.iceSite()));
    } else {
      tell(player, "briefing", coords(data.drySite()), coords(data.iceSite()));
    }
  }

  private static boolean file(
      ServerPlayer player, SampleReturnData data, BlockPos site, boolean ice) {
    var inventory = player.getInventory();
    for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
      ItemStack stack = inventory.getItem(slot);
      if (matches(stack, player.serverLevel(), site, ice)) {
        stack.shrink(1);
        inventory.setChanged();
        data.fileCore(player.getUUID(), ice);
        return true;
      }
    }
    return false;
  }

  /** Author shallow deposits in vacant space. Existing terrain and player blocks stay intact. */
  private static void install(
      ServerLevel level, BlockPos origin, SampleReturnData data, boolean ice) {
    for (int shift : new int[] {0, 4, 8}) {
      var column = origin.offset(ice ? 16 + shift : 6 - shift, 0, ice ? 37 : 32);
      level.getChunkAt(column.offset(-1, 0, -1));
      level.getChunkAt(column.offset(1, 0, 1));
      BlockPos base = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, column);
      if (Math.abs(base.getY() - origin.getY()) > 6
          || !level.getBlockState(base.below()).isSolidRender(level, base.below())) {
        continue;
      }
      boolean clear = true;
      for (BlockPos pos : BlockPos.betweenClosed(base.offset(-1, 0, -1), base.offset(1, 2, 1))) {
        clear &= level.getBlockState(pos).isAir();
      }
      if (!clear) {
        continue;
      }
      for (BlockPos pos : BlockPos.betweenClosed(base.offset(-1, 0, -1), base.offset(1, 0, 1))) {
        level.setBlockAndUpdate(pos, Blocks.RED_SANDSTONE.defaultBlockState());
      }
      if (ice) {
        level.setBlockAndUpdate(base, MarsTerrainBlocks.GROUND_ICE.get().defaultBlockState());
      }
      BlockPos cap = base.above();
      level.setBlockAndUpdate(cap, MarsTerrainBlocks.VESICULAR_BASALT.get().defaultBlockState());
      data.setCoreSite(cap, ice);
      return;
    }
  }

  private static boolean matches(ItemStack stack, ServerLevel level, BlockPos site, boolean ice) {
    if (!stack.is(SampleReturn.CORE.get())) {
      return false;
    }
    CompoundTag label = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    return label.contains("site", Tag.TAG_LONG)
        && label.getLong("site") == site.asLong()
        && label.getString("planet").equals(level.dimension().location().toString())
        && label.contains("ice", Tag.TAG_BYTE)
        && label.getBoolean("ice") == ice;
  }

  private static String coords(BlockPos pos) {
    return pos.toShortString();
  }

  private static void tell(ServerPlayer player, String key, Object... args) {
    player.sendSystemMessage(Component.translatable("core_survey." + key, args));
  }

  static final class Drill extends Item {
    Drill(Properties properties) {
      super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
      if (!(context.getPlayer() instanceof ServerPlayer player)) {
        return InteractionResult.PASS;
      }
      var level = player.serverLevel();
      if (!PlanetManager.isPlanet(level)) {
        return InteractionResult.PASS;
      }
      var data = SampleReturn.data(level);
      var id = player.getUUID();
      if (!data.completed(id) || data.iceFiled(id)) {
        return InteractionResult.PASS;
      }
      BlockPos target = context.getClickedPos();
      boolean ice = target.equals(data.iceSite());
      if ((!ice && !target.equals(data.drySite()))
          || !level.getBlockState(target).is(MarsTerrainBlocks.VESICULAR_BASALT.get())
          || !level
              .getBlockState(target.below())
              .is(ice ? MarsTerrainBlocks.GROUND_ICE.get() : Blocks.RED_SANDSTONE)) {
        tell(player, "wrong_site");
        return InteractionResult.FAIL;
      }
      if (!ice && data.dryFiled(id)) {
        tell(player, "retry", coords(data.iceSite()));
        return InteractionResult.CONSUME;
      }
      var inventory = player.getInventory();
      for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
        if (matches(inventory.getItem(slot), level, target, ice)) {
          tell(player, "collected");
          return InteractionResult.CONSUME;
        }
      }
      CompoundTag label = new CompoundTag();
      label.putString("planet", level.dimension().location().toString());
      label.putLong("site", target.asLong());
      label.putBoolean("ice", ice);
      label.putString(
          "layer",
          BuiltInRegistries.BLOCK
              .getKey(level.getBlockState(target.below()).getBlock())
              .toString());
      ItemStack stack = new ItemStack(SampleReturn.CORE.get());
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(label));
      if (!inventory.add(stack)) {
        player.sendSystemMessage(Component.translatable("sample_return.inventory_full"));
        return InteractionResult.FAIL;
      }
      tell(player, "collected");
      return InteractionResult.CONSUME;
    }
  }

  static final class Core extends Item {
    Core(Properties properties) {
      super(properties);
    }

    @Override
    public void appendHoverText(
        ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      CompoundTag label =
          stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
      if (label.contains("site", Tag.TAG_LONG)) {
        tooltip.add(
            Component.translatable(
                "core_survey.label", coords(BlockPos.of(label.getLong("site")))));
      }
    }
  }
}
