package mars.sample;

import mars.planets.PlanetManager;
import mars.world.MarsTerrainBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Local commissioning equipment for the first water haul. It does not join the planet grid. */
final class FieldWater {
  // Invented commissioning units. A battery supplies two batches without solar.
  private static final int BATCH_COST = 2;
  private static final int SOLAR_OUTPUT = 3;
  private static final int START_RESERVE = 4;

  private FieldWater() {}

  static void atBench(ServerPlayer player, SampleReturnData data) {
    var id = player.getUUID();
    if (data.waterDelivered(id)) {
      tell(player, "already_delivered");
      return;
    }
    var inventory = player.getInventory();
    BlockPos site = data.iceSite();
    if (site == null) {
      return;
    }
    for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
      ItemStack stack = inventory.getItem(slot);
      if (waterFromSite(stack, player.serverLevel(), site)) {
        inventory.setItem(slot, new ItemStack(Items.WATER_BUCKET));
        inventory.setChanged();
        data.deliverWater(id);
        tell(player, "delivered");
        return;
      }
    }
    boolean room = true;
    if (!player.serverLevel().getBlockState(site.above()).is(SampleReturn.WATER_STATION.get())) {
      room = issue(player, SampleReturn.STATION_KIT.get());
    }
    if (!data.stationSolar()) {
      room &= issue(player, SampleReturn.SOLAR_PACK.get());
    }
    if (!data.stationReserve()) {
      room &= issue(player, SampleReturn.RESERVE_PACK.get());
    }
    if (!room) {
      player.sendSystemMessage(Component.translatable("sample_return.inventory_full"));
    }
    tell(player, "briefing", site.toShortString());
  }

  private static boolean issue(ServerPlayer player, Item item) {
    var inventory = player.getInventory();
    ItemStack stack = new ItemStack(item);
    return inventory.contains(stack) || inventory.add(stack);
  }

  private static boolean intactIce(ServerLevel level, BlockPos site) {
    return site != null
        && level.getBlockState(site).is(MarsTerrainBlocks.VESICULAR_BASALT.get())
        && level.getBlockState(site.below()).is(MarsTerrainBlocks.GROUND_ICE.get());
  }

  private static boolean waterFromSite(ItemStack stack, ServerLevel level, BlockPos site) {
    if (!stack.is(SampleReturn.FIELD_WATER.get())) {
      return false;
    }
    var label = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    return label.contains("site", Tag.TAG_LONG)
        && label.getLong("site") == site.asLong()
        && label.getString("planet").equals(level.dimension().location().toString());
  }

  private static ItemStack batch(ServerLevel level, BlockPos site) {
    var label = new CompoundTag();
    label.putLong("site", site.asLong());
    label.putString("planet", level.dimension().location().toString());
    var water = new ItemStack(SampleReturn.FIELD_WATER.get());
    water.set(DataComponents.CUSTOM_DATA, CustomData.of(label));
    return water;
  }

  private static void tell(ServerPlayer player, String key, Object... args) {
    player.sendSystemMessage(Component.translatable("field_water." + key, args));
  }

  static final class Kit extends Item {
    Kit() {
      super(new Item.Properties().stacksTo(1));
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
      BlockPos site = data.iceSite();
      if (!data.iceFiled(player.getUUID())
          || !context.getClickedPos().equals(site)
          || !intactIce(level, site)
          || !level.isEmptyBlock(site.above())) {
        tell(player, "placement");
        return InteractionResult.FAIL;
      }
      if (!level.setBlockAndUpdate(
          site.above(), SampleReturn.WATER_STATION.get().defaultBlockState())) {
        return InteractionResult.FAIL;
      }
      context.getItemInHand().shrink(1);
      tell(player, "mount");
      return InteractionResult.CONSUME;
    }
  }

  static final class Station extends Block {
    Station() {
      super(Properties.ofFullCopy(Blocks.IRON_BLOCK));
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
      boolean solar = stack.is(SampleReturn.SOLAR_PACK.get());
      if (!solar && !stack.is(SampleReturn.RESERVE_PACK.get())) {
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
      }
      if (player instanceof ServerPlayer serverPlayer) {
        var data = authorized(serverPlayer, pos);
        if (data == null) {
          tell(serverPlayer, "placement");
          return ItemInteractionResult.FAIL;
        }
        if (solar ? data.stationSolar() : data.stationReserve()) {
          tell(serverPlayer, "installed");
          return ItemInteractionResult.CONSUME;
        }
        if (solar) {
          data.installSolar();
        } else {
          data.installReserve(START_RESERVE);
        }
        stack.shrink(1);
        tell(serverPlayer, solar ? "solar_ready" : "reserve_ready");
      }
      return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(
        BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (player instanceof ServerPlayer serverPlayer) {
        extract(serverPlayer, pos);
      }
      return InteractionResult.sidedSuccess(level.isClientSide);
    }
  }

  private static SampleReturnData authorized(ServerPlayer player, BlockPos station) {
    var level = player.serverLevel();
    if (!PlanetManager.isPlanet(level)) {
      return null;
    }
    var data = SampleReturn.data(level);
    return data.iceFiled(player.getUUID())
            && station.below().equals(data.iceSite())
            && intactIce(level, data.iceSite())
        ? data
        : null;
  }

  private static void extract(ServerPlayer player, BlockPos station) {
    var data = authorized(player, station);
    if (data == null) {
      tell(player, "placement");
      return;
    }
    if (data.waterDelivered(player.getUUID())) {
      tell(player, "already_delivered");
      return;
    }
    var level = player.serverLevel();
    var inventory = player.getInventory();
    for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
      if (waterFromSite(inventory.getItem(slot), level, data.iceSite())) {
        tell(player, "carry");
        return;
      }
    }

    long time = Math.floorMod(level.getDayTime(), 24000);
    boolean sunlight = time < 12000 && level.canSeeSky(station.above());
    double solar =
        data.stationSolar() && sunlight
            ? SOLAR_OUTPUT * (1 - PlanetManager.data(level).sim().stormCutFraction())
            : 0;
    // Supply is either sufficient for a full batch or the reserve runs that batch.
    boolean useReserve = solar < BATCH_COST;
    if (useReserve && data.reserveUnits() < BATCH_COST) {
      tell(
          player,
          "shortfall",
          mars.monitor.view.Fmt.number(solar, 1),
          data.reserveUnits(),
          BATCH_COST);
      return;
    }
    if (!inventory.add(batch(level, data.iceSite()))) {
      player.sendSystemMessage(Component.translatable("sample_return.inventory_full"));
      return;
    }
    if (useReserve) {
      data.spendReserve(BATCH_COST);
    }
    tell(player, useReserve ? "batch_reserve" : "batch_solar", data.reserveUnits());
    tell(player, "carry");
  }
}
