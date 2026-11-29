package mars.selftest;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import mars.machines.BenchCosts;
import mars.machines.BenchMenu;
import mars.session.StarterChest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Audit blockers D-1 and D-2 (ARCHITECTURE.md 2.28): a survival player with only the starter chest
 * items can mine the ore blocks with the rock hammer and fails without it, and the Assembly Bench
 * builds a machine from counted stacks and refuses when one stack is short.
 */
@GameTestHolder("mars")
@PrefixGameTestTemplate(false)
public final class FieldToolGameTests {
  private FieldToolGameTests() {}

  private static StarterChest chest(ServerLevel level) throws Exception {
    var file = ResourceLocation.fromNamespaceAndPath("mars", "terrain/starter_chest.json");
    var res = level.getServer().getResourceManager().getResource(file).orElseThrow();
    try (var r = new InputStreamReader(res.open(), StandardCharsets.UTF_8)) {
      return StarterChest.parse(r, file.toString());
    }
  }

  private static ItemStack stack(String id, int n) {
    return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)), n);
  }

  private static int dropsAfterBreaking(
      ServerLevel level, FakePlayer player, BlockPos pos, Block block) {
    level.setBlock(pos, block.defaultBlockState(), 3);
    AABB box = new AABB(pos).inflate(3.0);
    level.getEntitiesOfClass(ItemEntity.class, box).forEach(ItemEntity::discard);
    player.gameMode.destroyBlock(pos);
    int n = 0;
    for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, box)) {
      n += e.getItem().getCount();
      e.discard();
    }
    return n;
  }

  @GameTest(template = "empty", timeoutTicks = 100, batch = "fieldtools")
  public static void hammerMinesTheStoneToolOres(GameTestHelper helper) throws Exception {
    ServerLevel level = helper.getLevel();
    StarterChest chest = chest(level);
    FakePlayer player = FakePlayerFactory.getMinecraft(level);
    player.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
    BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
    List<Block> stone = new ArrayList<>();
    for (String n :
        List.of(
            "hematite_ore",
            "vesicular_basalt",
            "impact_breccia",
            "gypsum_vein",
            "sulfide_vein",
            "carbonate_rock")) {
      stone.add(BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("mars", n)));
    }
    Block magnetic =
        BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("mars", "magnetic_ore"));

    // Without the hammer: every other starter chest item in the inventory, empty hand, no drops.
    player.getInventory().clearContent();
    boolean hammerInChest = false;
    for (StarterChest.Entry e : chest.items()) {
      if (e.id().equals("mars:rock_hammer")) {
        hammerInChest = true;
      } else {
        player.getInventory().add(stack(e.id(), e.count()));
      }
    }
    player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    StringBuilder without = new StringBuilder();
    boolean noneWithout = true;
    for (Block b : stone) {
      int d = dropsAfterBreaking(level, player, pos, b);
      without.append(BuiltInRegistries.BLOCK.getKey(b).getPath()).append('=').append(d).append(' ');
      noneWithout &= d == 0;
    }
    boolean ok =
        SelfTest.check(
            "tools.no_hammer_no_ore",
            "a survival player with the starter chest items but no rock hammer gets no drops from the six stone-tool ore blocks",
            "hammerInChest=" + hammerInChest + " " + without,
            hammerInChest && noneWithout);

    // With the hammer from the chest in hand.
    ItemStack hammer = stack("mars:rock_hammer", 1);
    player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, hammer);
    StringBuilder with = new StringBuilder();
    boolean allWith = true;
    for (Block b : stone) {
      int d = dropsAfterBreaking(level, player, pos, b);
      with.append(BuiltInRegistries.BLOCK.getKey(b).getPath()).append('=').append(d).append(' ');
      allWith &= d > 0;
    }
    int magneticDrops = dropsAfterBreaking(level, player, pos, magnetic);
    ok &=
        SelfTest.check(
            "tools.hammer_mines_ore",
            "with the rock hammer the six stone-tool ore blocks drop their loot",
            with + "damage=" + hammer.getDamageValue(),
            allWith && hammer.getDamageValue() > 0);
    ok &=
        SelfTest.check(
            "tools.hammer_not_iron_tier",
            "the hammer does not drop magnetic ore (iron tier); it waits for the later core drill",
            "magnetic_ore=" + magneticDrops,
            magneticDrops == 0);
    if (ok) {
      helper.succeed();
    } else {
      helper.fail("field tool checks failed; see MARS-SELFTEST lines");
    }
  }

  @GameTest(template = "empty", timeoutTicks = 100, batch = "fieldtools")
  public static void benchBuildsFromCountedStacks(GameTestHelper helper) throws Exception {
    ServerLevel level = helper.getLevel();
    FakePlayer player = FakePlayerFactory.getMinecraft(level);
    player.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
    BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
    BenchCosts costs;
    var file = ResourceLocation.fromNamespaceAndPath("mars", "recipe_costs.json");
    try (var r =
        new InputStreamReader(
            level.getServer().getResourceManager().getResource(file).orElseThrow().open(),
            StandardCharsets.UTF_8)) {
      costs = BenchCosts.parse(r, file.toString());
    }
    // Every bench item exists, and the five named in the audit are all there.
    List<String> ids = costs.recipes().stream().map(BenchCosts.Recipe::result).toList();
    boolean exist =
        ids.stream().allMatch(i -> BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(i)));
    boolean ok =
        SelfTest.check(
            "bench.recipes",
            "the bench lists solar panel, battery, Oven, oxygen maker, monitor and hull parts, all real items",
            ids.toString(),
            exist
                && ids.containsAll(
                    List.of(
                        "mars:solar_panel",
                        "mars:battery",
                        "mars:regolith_oven",
                        "mars:oxygen_maker",
                        "mars:planetary_monitor",
                        "mars:hull_glass",
                        "mars:hull_plate_base")));
    int index = ids.indexOf("mars:solar_panel");
    BenchCosts.Recipe panel = costs.recipes().get(index);
    BenchMenu menu = new BenchMenu(1, player.getInventory(), costs, pos);

    // One glass short: refused, nothing taken.
    player.getInventory().clearContent();
    for (var e : panel.inputs().entrySet()) {
      int n = e.getKey().equals("minecraft:glass") ? e.getValue() - 1 : e.getValue();
      player.getInventory().add(stack(e.getKey(), n));
    }
    boolean refused = !menu.build(player, index);
    int heldBefore =
        player
            .getInventory()
            .countItem(BuiltInRegistries.ITEM.get(ResourceLocation.parse("minecraft:iron_ingot")));
    ok &=
        SelfTest.check(
            "bench.refuses_when_short",
            "with one glass missing the bench builds nothing and takes nothing",
            "refused="
                + refused
                + " iron="
                + heldBefore
                + " panels="
                + count(player, "mars:solar_panel"),
            refused
                && heldBefore == panel.inputs().get("minecraft:iron_ingot")
                && count(player, "mars:solar_panel") == 0);

    // Whole stacks: built, exact counts taken.
    player.getInventory().add(stack("minecraft:glass", 1));
    boolean built = menu.build(player, index);
    boolean taken = true;
    for (var e : panel.inputs().entrySet()) {
      taken &= count(player, e.getKey()) == 0;
    }
    ok &=
        SelfTest.check(
            "bench.builds_solar_panel",
            "with the counted stacks (from recipe_costs.json) the bench gives one solar panel and takes exactly those counts",
            "built="
                + built
                + " panels="
                + count(player, "mars:solar_panel")
                + " cost="
                + panel.inputs(),
            built && taken && count(player, "mars:solar_panel") == 1);
    player.getInventory().clearContent();
    if (ok) {
      helper.succeed();
    } else {
      helper.fail("bench checks failed; see MARS-SELFTEST lines");
    }
  }

  private static int count(FakePlayer p, String id) {
    return p.getInventory().countItem(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));
  }
}
