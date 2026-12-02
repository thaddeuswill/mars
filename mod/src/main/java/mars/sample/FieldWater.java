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
  // Ratings are INVENTED game balance read from data/mars/field/water_station.json (slice W3).
  private static mars.station.StationParams params() {
    return mars.index.IndexDefinitions.require().station();
  }

  private FieldWater() {}

  /**
   * One planet simulation step: the solar pack makes energy (dust and storm included) and collects
   * dust. One add per step; does nothing until a pack is fitted. The ice bank is Site N.
   */
  static void step(ServerLevel level, SampleReturnData data) {
    if (!data.stationSolar()) {
      return;
    }
    var sim = PlanetManager.data(level).sim();
    double interval = sim.hasHazards() ? sim.dustIntervalSols() : Double.POSITIVE_INFINITY;
    var defs = mars.index.IndexDefinitions.require();
    data.energy()
        .advance(
            defs.station(),
            defs.dust(),
            defs.station().siteN().exposure(),
            sim.stormCutFraction(),
            sim.stepSols(),
            interval);
    data.setDirty();
  }

  /** Storm end: dust settles on the station pack as on every grid panel (balance sheet 2a). */
  static void stormDust(ServerLevel level, SampleReturnData data, boolean ended) {
    var sim = PlanetManager.data(level).sim();
    var dust = mars.index.IndexDefinitions.require().dust();
    int total = dust.stormEndStagesFor(sim.stormCap());
    data.energy().deposit(dust, ended ? Math.max(0, total - 1) : Math.min(1, total));
    data.setDirty();
  }

  /** The brush on the station pack. Returns the stage it had, or -1 if it was clean. */
  static int brush(SampleReturnData data) {
    int before = data.energy().brush(mars.index.IndexDefinitions.require().dust());
    if (before >= 0) {
      data.setDirty();
    }
    return before;
  }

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
      if (stack.getItem() instanceof mars.machines.PanelBrushItem) {
        if (player instanceof ServerPlayer serverPlayer) {
          var data = authorized(serverPlayer, pos);
          if (data != null && data.stationSolar()) {
            int before = brush(data);
            if (before >= 0) {
              stack.hurtAndBreak(
                  1, serverPlayer, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
              tell(serverPlayer, "brushed", before);
            } else {
              tell(serverPlayer, "brush_clean");
            }
            return ItemInteractionResult.CONSUME;
          }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
      }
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
          data.installReserve(params().reserveKwh());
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

    // Energy over time: a batch starts from stored solar energy, else from the reserve pack.
    var p = params();
    boolean useReserve = data.energy().storedKwh() + 1e-9 < p.batchKwh();
    if (useReserve && data.reserveUnits() + 1e-9 < p.batchKwh()) {
      tell(
          player,
          "shortfall",
          mars.monitor.view.Fmt.number(data.energy().storedKwh(), 1),
          mars.monitor.view.Fmt.number(data.reserveUnits(), 1),
          mars.monitor.view.Fmt.number(p.batchKwh(), 1));
      return;
    }
    if (!inventory.add(batch(level, data.iceSite()))) {
      player.sendSystemMessage(Component.translatable("sample_return.inventory_full"));
      return;
    }
    if (useReserve) {
      data.spendReserve(p.batchKwh());
    } else {
      data.energy().takeBatch(p.batchKwh());
      data.setDirty();
    }
    tell(
        player,
        useReserve ? "batch_reserve" : "batch_solar",
        mars.monitor.view.Fmt.number(data.reserveUnits(), 1));
    tell(player, "carry");
  }
}
