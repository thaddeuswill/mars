package mars.sample;

import mars.dome.DomeTemplate;
import mars.hull.Airtight;
import mars.hull.StarterDome;
import mars.planets.PlanetManager;
import mars.story.landing.LandingEvent;
import mars.story.landing.LandingService;
import mars.world.MarsTerrainBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Server-owned first surface sample: install, issue/reissue, collect, and return. */
public final class SampleReturn {
  private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("mars");
  private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("mars");
  private static final String DATA_NAME = "mars_sample_return";
  static final TagKey<Block> LOOSE_SOIL =
      TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("mars", "sample_soil"));

  public static final DeferredBlock<Block> BENCH =
      BLOCKS.register(
          "sample_bench",
          () ->
              new SampleBenchBlock(
                  BlockBehaviour.Properties.of().strength(2.0f).sound(SoundType.METAL)));
  public static final DeferredItem<Item> SCOOP =
      ITEMS.register("hand_scoop", () -> new HandScoopItem(new Item.Properties().stacksTo(1)));
  public static final DeferredItem<Item> SAMPLE =
      ITEMS.register(
          "surface_sample", () -> new SurfaceSampleItem(new Item.Properties().stacksTo(1)));

  static final DeferredItem<Item> DRILL =
      ITEMS.register("core_drill", () -> new CoreSurvey.Drill(new Item.Properties().stacksTo(1)));
  static final DeferredItem<Item> CORE =
      ITEMS.register("survey_core", () -> new CoreSurvey.Core(new Item.Properties().stacksTo(1)));

  static final DeferredBlock<Block> WATER_STATION =
      BLOCKS.register("field_water_station", FieldWater.Station::new);
  static final DeferredItem<Item> STATION_KIT =
      ITEMS.register("water_station_kit", FieldWater.Kit::new);
  static final DeferredItem<Item> SOLAR_PACK =
      ITEMS.register("field_solar_pack", () -> new Item(new Item.Properties().stacksTo(1)));
  static final DeferredItem<Item> RESERVE_PACK =
      ITEMS.register("field_reserve_pack", () -> new Item(new Item.Properties().stacksTo(1)));
  static final DeferredItem<Item> WATER_CANISTER =
      ITEMS.register("water_canister", WaterCanister::new);
  static final DeferredItem<Item> FIELD_WATER =
      ITEMS.register("field_water", () -> new Item(new Item.Properties().stacksTo(1)));

  private SampleReturn() {}

  public static void register(IEventBus modBus) {
    ITEMS.registerSimpleBlockItem("sample_bench", BENCH, new Item.Properties());
    BLOCKS.register(modBus);
    ITEMS.register(modBus);
  }

  public static SampleReturnData data(ServerLevel level) {
    return level
        .getDataStorage()
        .computeIfAbsent(
            new SavedData.Factory<>(SampleReturnData::new, SampleReturnData::load), DATA_NAME);
  }

  /** Install on first arrival and retrofit only unoccupied space in a previously placed Cairn. */
  public static void install(ServerLevel level, BlockPos origin) {
    if (!PlanetManager.isPlanet(level) || origin == null) {
      return;
    }
    SampleReturnData data = data(level);
    if (data.bench() == null || !level.getBlockState(data.bench()).is(BENCH.get())) {
      for (int x : new int[] {2, 3, 4}) {
        BlockPos pos = origin.offset(x, 1, 12);
        if (level.getBlockState(pos).is(BENCH.get())
            || (level.getBlockState(pos).isAir()
                && level.getBlockState(pos.above()).isAir()
                && level.setBlockAndUpdate(pos, BENCH.get().defaultBlockState()))) {
          data.setBench(pos);
          break;
        }
      }
    }
    if (data.site() == null) {
      installSite(level, origin, data);
    }
  }

  /**
   * Finds a pair of adjacent exposed soil columns near the Home Airlock. The dark landmark only
   * occupies clear air; the loose soil remains part of the original landscape.
   */
  private static void installSite(ServerLevel level, BlockPos origin, SampleReturnData data) {
    for (BlockPos offset :
        new BlockPos[] {
          new BlockPos(11, 0, 20), new BlockPos(12, 0, 22), new BlockPos(10, 0, 24)
        }) {
      BlockPos column = origin.offset(offset);
      level.getChunkAt(column);
      level.getChunkAt(column.east());
      BlockPos soil = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, column).below();
      BlockPos neighboringSoil = soil.east();
      BlockPos marker = neighboringSoil.above();
      if (Math.abs(soil.getY() - origin.getY()) <= 2
          && level.getBlockState(soil).is(LOOSE_SOIL)
          && level.getBlockState(soil.above()).isAir()
          && level.getBlockState(neighboringSoil).is(LOOSE_SOIL)
          && level.getBlockState(marker.above()).isAir()
          && (level.getBlockState(marker).is(MarsTerrainBlocks.VESICULAR_BASALT.get())
              || (level.getBlockState(marker).isAir()
                  && level.setBlockAndUpdate(
                      marker, MarsTerrainBlocks.VESICULAR_BASALT.get().defaultBlockState())))) {
        data.setSite(soil);
        return;
      }
    }
  }

  /** Install on login for players who saved at Cairn before the field station existed. */
  public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
    onArrival(event.getEntity());
  }

  public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
    onArrival(event.getEntity());
  }

  private static void onArrival(Player entity) {
    if (entity instanceof ServerPlayer player && PlanetManager.isPlanet(player.serverLevel())) {
      ServerLevel level = player.serverLevel();
      install(level, StarterDome.data(level).origin());
      invite(player);
    }
  }

  /** Called once per planet simulation step (every 5 s of play): the station pack's energy. */
  public static void onPlanetStep(ServerLevel level) {
    FieldWater.step(level, data(level));
  }

  /** Storm end settles dust on the station pack, as on the grid panels. */
  public static void onStorm(mars.planets.StormEvent event) {
    var kind = event.kind();
    boolean clearing = kind == mars.hazards.storm.StormScheduler.Kind.CLEARING;
    if (clearing || kind == mars.hazards.storm.StormScheduler.Kind.ENDED) {
      FieldWater.stormDust(event.level(), data(event.level()), !clearing);
    }
  }

  public static void onLanding(LandingEvent event) {
    if (event.type().equals("landing.done") || event.type().equals("landing.skipped")) {
      invite(event.player());
    }
  }

  private static void invite(ServerPlayer player) {
    SampleReturnData data = data(player.serverLevel());
    if (data.bench() != null
        && LandingService.landingOver(player)
        && !data.completed(player.getUUID())
        && data.markInvited(player.getUUID())) {
      player.sendSystemMessage(LandingService.bell(Component.translatable("sample_return.invite")));
    }
  }

  /** Bench interaction: confirm readiness, receive a kit, submit a sample, or replay Hana. */
  public static void interact(ServerPlayer player, BlockPos bench) {
    ServerLevel level = player.serverLevel();
    if (!PlanetManager.isPlanet(level)) {
      return;
    }
    SampleReturnData data = data(level);
    if (!bench.equals(data.bench()) || !level.getBlockState(bench).is(BENCH.get())) {
      return;
    }
    if (data.completed(player.getUUID())) {
      CoreSurvey.atBench(player, data, StarterDome.data(level).origin());
      return;
    }
    if (!LandingService.landingOver(player)) {
      tell(player, "finish_landing");
      return;
    }
    if (!greenhouseRepaired(level)) {
      tell(player, "repair_greenhouse");
      return;
    }
    if (data.site() == null) {
      install(level, StarterDome.data(level).origin());
      if (data.site() == null) {
        tell(player, "site_unavailable");
        return;
      }
    }
    var inventory = player.getInventory();
    boolean hasScoop = false;
    for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
      ItemStack stack = inventory.getItem(slot);
      if (SurfaceSampleItem.fromSite(stack, level, data.site())) {
        stack.shrink(1);
        inventory.setChanged();
        data.complete(player.getUUID());
        tell(player, "result");
        CoreSurvey.atBench(player, data, StarterDome.data(level).origin());
        return;
      }
      hasScoop |= stack.is(SCOOP.get());
    }
    if (hasScoop || inventory.add(new ItemStack(SCOOP.get()))) {
      tell(player, "briefing");
    } else {
      tell(player, "inventory_full");
    }
  }

  static InteractionResult scoop(ServerPlayer player, BlockPos target) {
    ServerLevel level = player.serverLevel();
    if (!PlanetManager.isPlanet(level)) {
      return InteractionResult.PASS;
    }
    SampleReturnData data = data(level);
    if (data.completed(player.getUUID())) {
      return InteractionResult.PASS;
    }
    if (!LandingService.landingOver(player) || !greenhouseRepaired(level)) {
      return InteractionResult.PASS;
    }
    BlockPos site = data.site();
    var soil = level.getBlockState(target);
    if (site == null
        || target.getY() != site.getY()
        || target.distManhattan(site.east()) != 1
        || !soil.is(LOOSE_SOIL)
        || !level.getBlockState(target.above()).isAir()) {
      player.displayClientMessage(Component.translatable("sample_return.wrong_material"), true);
      return InteractionResult.FAIL;
    }
    var inventory = player.getInventory();
    for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
      if (SurfaceSampleItem.fromSite(inventory.getItem(slot), level, site)) {
        tell(player, "collected");
        return InteractionResult.CONSUME;
      }
    }
    double sol = PlanetManager.data(level).sim().model().sols();
    if (!inventory.add(SurfaceSampleItem.create(level, site, soil.getBlock(), sol))) {
      tell(player, "inventory_full");
      return InteractionResult.FAIL;
    }
    tell(player, "collected");
    return InteractionResult.CONSUME;
  }

  private static boolean greenhouseRepaired(ServerLevel level) {
    BlockPos origin = StarterDome.data(level).origin();
    if (origin == null) {
      return false;
    }
    BlockPos patch = origin.offset(DomeTemplate.BREACH_X, 2, DomeTemplate.BREACH_Z);
    return Airtight.test(level.getBlockState(patch), level, patch);
  }

  private static void tell(ServerPlayer player, String key) {
    player.sendSystemMessage(Component.translatable("sample_return." + key));
  }
}
