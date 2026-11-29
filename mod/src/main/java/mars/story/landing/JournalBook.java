package mars.story.landing;

import java.util.List;
import java.util.Map;
import mars.journal.Journal;
import mars.journal.JournalState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.WrittenBookContent;

/**
 * The Keeper's Journal book (landing-spec 5.1): a vanilla written book built on the server, kept as
 * a prop since audit D-5. Right-click opens the J screen ({@link LandingService#onUseItem}); the
 * book's name shows how many entries are new. A signed book cannot be edited.
 */
public final class JournalBook {
  static final String MARK = "mars_journal";

  private JournalBook() {}

  public static boolean isJournal(ItemStack s) {
    if (!s.is(Items.WRITTEN_BOOK)) {
      return false;
    }
    CustomData d = s.get(DataComponents.CUSTOM_DATA);
    return d != null && d.copyTag().getBoolean(MARK);
  }

  public static ItemStack build(
      JournalState state, Journal journal, boolean hs, Map<String, String> params) {
    // The book is a prop (audit D-5): one page that points at the J screen. The words live on the
    // J screen, which is the one reading surface.
    List<Filterable<Component>> pages =
        List.of(Filterable.passThrough(Component.translatable("journal.book.page")));
    ItemStack stack = new ItemStack(Items.WRITTEN_BOOK);
    stack.set(
        DataComponents.WRITTEN_BOOK_CONTENT,
        new WrittenBookContent(Filterable.passThrough("Keeper's Journal"), "BELL", 0, pages, true));
    int unread = state.unread().size();
    stack.set(
        DataComponents.CUSTOM_NAME,
        unread == 0
            ? Component.translatable("journal.item")
            : Component.translatable("journal.item.new", unread));
    CompoundTag tag = new CompoundTag();
    tag.putBoolean(MARK, true);
    stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    return stack;
  }

  /** Rebuild every journal in the player's inventory (there is normally one). */
  public static void refresh(
      ServerPlayer p, JournalState state, Journal journal, Map<String, String> params) {
    var inv = p.getInventory();
    for (int i = 0; i < inv.getContainerSize(); i++) {
      if (isJournal(inv.getItem(i))) {
        inv.setItem(i, build(state, journal, false, params));
      }
    }
  }

  public static boolean has(ServerPlayer p) {
    var inv = p.getInventory();
    for (int i = 0; i < inv.getContainerSize(); i++) {
      if (isJournal(inv.getItem(i))) {
        return true;
      }
    }
    return false;
  }
}
