package mars.hull;

import java.util.List;
import java.util.stream.Stream;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers the dome's building blocks (Stage 3 slice 1): hull plate, hull glass and hull door.
 * Registry IDs are the contract; textures are straw-man until the Artist's pass. They share the
 * machines creative tab (see {@link mars.machines.MarsMachines#TAB}). No recipes yet: crafting
 * arrives with slice 2.
 */
public final class HullBlocks {
  public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("mars");
  public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("mars");

  public static final DeferredBlock<HullPlateBlock> HULL_PLATE =
      BLOCKS.register(
          "hull_plate",
          () ->
              new HullPlateBlock(
                  BlockBehaviour.Properties.of()
                      .mapColor(MapColor.METAL)
                      .strength(3.0f, 12.0f)
                      .sound(SoundType.METAL)));
  public static final DeferredBlock<HullGlassBlock> HULL_GLASS =
      BLOCKS.register(
          "hull_glass",
          () ->
              new HullGlassBlock(
                  BlockBehaviour.Properties.of()
                      .mapColor(MapColor.NONE)
                      .strength(1.5f, 12.0f)
                      .sound(SoundType.GLASS)
                      .noOcclusion()
                      .isValidSpawn((s, l, p, e) -> false)
                      .isRedstoneConductor((s, l, p) -> false)
                      .isSuffocating((s, l, p) -> false)
                      .isViewBlocking((s, l, p) -> false)));

  /**
   * The cracked plate of the starting dome (Landing step 5). Not in {@code mars:airtight}, so air
   * leaks through it; the player breaks it and puts a hull plate there. No loot, not in the tab.
   */
  public static final DeferredBlock<Block> HULL_PLATE_CRACKED =
      BLOCKS.register(
          "hull_plate_cracked",
          () ->
              new HullPlateBlock(
                  BlockBehaviour.Properties.of()
                      .mapColor(MapColor.METAL)
                      .strength(1.0f, 6.0f)
                      .sound(SoundType.METAL)
                      .noLootTable()));

  public static final DeferredBlock<HullDoorBlock> HULL_DOOR =
      BLOCKS.register(
          "hull_door",
          () ->
              new HullDoorBlock(
                  BlockBehaviour.Properties.of()
                      .mapColor(MapColor.METAL)
                      .strength(3.0f, 12.0f)
                      .sound(SoundType.METAL)
                      .noOcclusion()));

  public static final DeferredBlock<HullPlateBlock> HULL_PLATE_BASE = plate("hull_plate_base");
  public static final DeferredBlock<HullPlateBlock> HULL_PLATE_RIM = plate("hull_plate_rim");

  /** Hab B roof glass: ribbed greenhouse panes (Artist, habitat restyle). Airtight like glass. */
  public static final DeferredBlock<HullGlassBlock> HULL_GLASS_RIBBED =
      BLOCKS.register("hull_glass_ribbed", () -> new HullGlassBlock(glassProperties()));

  /** Roof fixtures: decoration only, not airtight, no sealing role. */
  public static final DeferredBlock<RoofFixtureBlock> ROOF_VENT =
      BLOCKS.register(
          "roof_vent",
          () ->
              new RoofFixtureBlock(
                  BlockBehaviour.Properties.of()
                      .mapColor(MapColor.METAL)
                      .strength(2.0f, 6.0f)
                      .sound(SoundType.METAL)
                      .noOcclusion(),
                  RoofFixtureBlock.VENT_SHAPE));

  public static final DeferredBlock<RoofFixtureBlock> ROOF_DISH =
      BLOCKS.register(
          "roof_dish",
          () ->
              new RoofFixtureBlock(
                  BlockBehaviour.Properties.of()
                      .mapColor(MapColor.METAL)
                      .strength(2.0f, 6.0f)
                      .sound(SoundType.METAL)
                      .noOcclusion(),
                  RoofFixtureBlock.DISH_SHAPE));

  /**
   * Hull Light Panel: an airtight roof plate that emits {@link #LIGHT_LEVEL}. Measured against the
   * lit rooms in the dome (see ARCHITECTURE.md 2.20 addendum).
   */
  public static final int LIGHT_LEVEL = 14;

  public static final DeferredBlock<HullPlateBlock> HULL_LIGHT =
      plate("hull_light", BlockBehaviour.Properties.of().lightLevel(s -> LIGHT_LEVEL));

  // Station cargo hardware is decorative. The existing hull panels still handle pressure seals.
  public static final DeferredBlock<Block> STATION_FRAME = stationBlock("station_frame");
  public static final DeferredBlock<Block> STATION_TREAD = stationBlock("station_tread");
  public static final DeferredBlock<Block> STATION_SAFETY = stationBlock("station_safety");
  public static final DeferredBlock<Block> STATION_HATCH = stationBlock("station_hatch");
  public static final DeferredBlock<Block> STATION_CARGO = stationBlock("station_cargo");
  public static final DeferredBlock<Block> STATION_INSIGNIA = stationBlock("station_insignia");
  public static final DeferredBlock<StairBlock> STATION_RAMP =
      BLOCKS.register(
          "station_ramp",
          () -> new StairBlock(STATION_TREAD.get().defaultBlockState(), stationMetal()));
  public static final DeferredBlock<RoofFixtureBlock> STATION_MAST =
      BLOCKS.register(
          "station_mast",
          () -> new RoofFixtureBlock(stationMetal().noOcclusion(), Block.box(5, 0, 5, 11, 16, 11)));

  /** Seal Kit (landing-spec section 2): patches a cracked hull plate in place. */
  public static final net.neoforged.neoforge.registries.DeferredItem<SealKitItem> SEAL_KIT =
      ITEMS.register("seal_kit", () -> new SealKitItem(new Item.Properties().stacksTo(16)));

  private static DeferredBlock<HullPlateBlock> plate(String id) {
    return plate(id, BlockBehaviour.Properties.of());
  }

  private static DeferredBlock<HullPlateBlock> plate(String id, BlockBehaviour.Properties base) {
    return BLOCKS.register(
        id,
        () ->
            new HullPlateBlock(
                base.mapColor(MapColor.METAL).strength(3.0f, 12.0f).sound(SoundType.METAL)));
  }

  private static DeferredBlock<Block> stationBlock(String id) {
    return BLOCKS.register(id, () -> new Block(stationMetal()));
  }

  private static BlockBehaviour.Properties stationMetal() {
    return BlockBehaviour.Properties.of()
        .mapColor(MapColor.METAL)
        .strength(3.0f, 6.0f)
        .sound(SoundType.METAL)
        .requiresCorrectToolForDrops();
  }

  private static BlockBehaviour.Properties glassProperties() {
    return BlockBehaviour.Properties.of()
        .mapColor(MapColor.NONE)
        .strength(1.5f, 12.0f)
        .sound(SoundType.GLASS)
        .noOcclusion()
        .isValidSpawn((s, l, p, e) -> false)
        .isRedstoneConductor((s, l, p) -> false)
        .isSuffocating((s, l, p) -> false)
        .isViewBlocking((s, l, p) -> false);
  }

  private static final List<DeferredBlock<? extends Block>> STATION_BLOCKS =
      List.of(
          STATION_FRAME,
          STATION_TREAD,
          STATION_RAMP,
          STATION_SAFETY,
          STATION_HATCH,
          STATION_CARGO,
          STATION_MAST,
          STATION_INSIGNIA);

  static {
    ITEMS.registerSimpleBlockItem("hull_plate", HULL_PLATE, new Item.Properties());
    ITEMS.registerSimpleBlockItem("hull_glass", HULL_GLASS, new Item.Properties());
    ITEMS.registerSimpleBlockItem("hull_door", HULL_DOOR, new Item.Properties());
    ITEMS.registerSimpleBlockItem("hull_plate_base", HULL_PLATE_BASE, new Item.Properties());
    ITEMS.registerSimpleBlockItem("hull_plate_rim", HULL_PLATE_RIM, new Item.Properties());
    ITEMS.registerSimpleBlockItem("hull_glass_ribbed", HULL_GLASS_RIBBED, new Item.Properties());
    ITEMS.registerSimpleBlockItem("hull_light", HULL_LIGHT, new Item.Properties());
    ITEMS.registerSimpleBlockItem("roof_vent", ROOF_VENT, new Item.Properties());
    ITEMS.registerSimpleBlockItem("roof_dish", ROOF_DISH, new Item.Properties());
    STATION_BLOCKS.forEach(block -> ITEMS.registerSimpleBlockItem(block, new Item.Properties()));
  }

  /** In creative-tab order. */
  public static final List<DeferredBlock<? extends Block>> ALL =
      Stream.concat(
              Stream.<DeferredBlock<? extends Block>>of(
                  HULL_PLATE,
                  HULL_PLATE_BASE,
                  HULL_PLATE_RIM,
                  HULL_LIGHT,
                  HULL_GLASS,
                  HULL_GLASS_RIBBED,
                  HULL_DOOR,
                  ROOF_VENT,
                  ROOF_DISH),
              STATION_BLOCKS.stream())
          .toList();

  private HullBlocks() {}

  public static void register(IEventBus modBus) {
    BLOCKS.register(modBus);
    ITEMS.register(modBus);
  }
}
