package mars.machines;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

/**
 * The bench's list: a 9 x 3 chest menu on the server whose slots show the parts (with their cost as
 * item text). A click builds. The client opens the stock chest screen, so no client code is needed
 * and a dedicated server stays safe. Cost per click: a few inventory scans, on click only.
 */
public final class BenchMenu extends ChestMenu {
  private final BenchCosts costs;
  private final SimpleContainer shelf;
  private final BlockPos pos;

  public BenchMenu(int id, Inventory inv, BenchCosts costs, BlockPos pos) {
    this(id, inv, costs, pos, new SimpleContainer(27));
  }

  private BenchMenu(int id, Inventory inv, BenchCosts costs, BlockPos pos, SimpleContainer shelf) {
    super(MenuType.GENERIC_9x3, id, inv, shelf, 3);
    this.costs = costs;
    this.shelf = shelf;
    this.pos = pos;
    refresh(inv.player);
  }

  private static Item item(String id) {
    return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
  }

  static int count(Player player, Item item) {
    int n = 0;
    for (ItemStack s : player.getInventory().items) {
      if (s.is(item)) {
        n += s.getCount();
      }
    }
    return n;
  }

  /** Whether the player carries every counted input of this recipe. */
  static boolean canBuild(Player player, BenchCosts.Recipe r) {
    for (Map.Entry<String, Integer> e : r.inputs().entrySet()) {
      if (count(player, item(e.getKey())) < e.getValue()) {
        return false;
      }
    }
    return true;
  }

  private void refresh(Player player) {
    for (int i = 0; i < 27; i++) {
      shelf.setItem(i, ItemStack.EMPTY);
    }
    for (int i = 0; i < costs.recipes().size() && i < 27; i++) {
      BenchCosts.Recipe r = costs.recipes().get(i);
      ItemStack show = new ItemStack(item(r.result()));
      List<Component> lore = new ArrayList<>();
      lore.add(Component.translatable("bench.needs"));
      for (Map.Entry<String, Integer> e : r.inputs().entrySet()) {
        Item need = item(e.getKey());
        int have = count(player, need);
        lore.add(
            Component.translatable(
                have >= e.getValue() ? "bench.line.ok" : "bench.line.short",
                e.getValue(),
                need.getDescription(),
                have));
      }
      lore.add(Component.translatable(canBuild(player, r) ? "bench.click" : "bench.missing"));
      show.set(DataComponents.LORE, new ItemLore(lore));
      shelf.setItem(i, show);
    }
    broadcastChanges();
  }

  /** Take the counted stacks and give the part. Returns true when built. */
  public boolean build(ServerPlayer player, int index) {
    if (index < 0 || index >= costs.recipes().size()) {
      return false;
    }
    BenchCosts.Recipe r = costs.recipes().get(index);
    if (!canBuild(player, r)) {
      player.displayClientMessage(Component.translatable("bench.cannot"), true);
      return false;
    }
    for (Map.Entry<String, Integer> e : r.inputs().entrySet()) {
      take(player, item(e.getKey()), e.getValue());
    }
    ItemStack made = new ItemStack(item(r.result()));
    Component name = made.getHoverName();
    if (!player.getInventory().add(made)) {
      player.drop(made, false);
    }
    player.displayClientMessage(Component.translatable("bench.built", name), true);
    refresh(player);
    return true;
  }

  private static void take(Player player, Item item, int n) {
    int left = n;
    for (ItemStack s : player.getInventory().items) {
      if (left > 0 && s.is(item)) {
        int d = Math.min(left, s.getCount());
        s.shrink(d);
        left -= d;
      }
    }
  }

  @Override
  public void clicked(int slotId, int button, ClickType type, Player player) {
    if (slotId >= 0 && slotId < 27) {
      if ((type == ClickType.PICKUP || type == ClickType.QUICK_MOVE)
          && player instanceof ServerPlayer sp) {
        build(sp, slotId);
      }
      return;
    }
    if (type == ClickType.QUICK_MOVE
        || type == ClickType.QUICK_CRAFT
        || type == ClickType.PICKUP_ALL) {
      return;
    }
    super.clicked(slotId, button, type, player);
    if (player instanceof ServerPlayer) {
      refresh(player);
    }
  }

  @Override
  public ItemStack quickMoveStack(Player player, int index) {
    return ItemStack.EMPTY;
  }

  @Override
  public boolean stillValid(Player player) {
    return player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0
        && player.level().getBlockState(pos).getBlock() instanceof AssemblyBenchBlock;
  }
}
