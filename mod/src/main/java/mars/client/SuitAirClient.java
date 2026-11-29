package mars.client;

import mars.story.quest.QuestPayloads;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

/**
 * The suit air bar (build spec 2.3, 7.1): a thin HUD bar on the left edge under the Landing panel
 * position, drawn only outside the dome. It draws what the server last sent. Colour is never the
 * only signal: a tick shows the reserve line, a triangle means "turn back soon", two bars mean
 * "turn back now", and the words say so. Cost per frame: a few rectangles and two short strings
 * while outside; nothing otherwise.
 */
public final class SuitAirClient {
  private static final int W = 150;
  private static final int H = 6;
  private static volatile QuestPayloads.SuitAir state = QuestPayloads.SuitAir.hidden();

  private SuitAirClient() {}

  public static void init(IEventBus modBus) {
    modBus.addListener(
        (RegisterGuiLayersEvent e) ->
            e.registerAboveAll(
                ResourceLocation.fromNamespaceAndPath("mars", "suit_air"), (g, delta) -> draw(g)));
  }

  static void set(QuestPayloads.SuitAir s) {
    state = s;
  }

  static QuestPayloads.SuitAir state() {
    return state;
  }

  /** "4:12" for 252 seconds. */
  static String clock(int seconds) {
    return (seconds / 60) + ":" + String.format("%02d", seconds % 60);
  }

  private static void draw(GuiGraphics g) {
    QuestPayloads.SuitAir s = state;
    Minecraft mc = Minecraft.getInstance();
    if (!s.show() || mc.options.hideGui || s.capacity() <= 0) {
      return;
    }
    var font = mc.font;
    int x = 6;
    // Under the Landing checklist while it shows, at the top left otherwise.
    int y = LandingClient.panel().show() ? 150 : 12;
    String label = Component.translatable("suit.air.label").getString() + " " + clock(s.left());
    int fill = Math.max(0, Math.min(W, (int) Math.round((double) W * s.left() / s.capacity())));
    int edge = s.level() == 2 ? 0xFFFF5A3C : s.level() == 1 ? 0xFFE6A23C : 0xFF9A6A4C;
    g.fill(x - 3, y - 3, x + W + 3, y + (s.level() > 0 ? 46 : 24), 0xA0181210);
    g.fill(x - 3, y - 3, x - 2, y + (s.level() > 0 ? 46 : 24), edge);
    g.drawString(font, label, x, y, 0xFFFFFFFF, false);
    int by = y + 11;
    g.fill(x - 1, by - 1, x + W + 1, by + H + 1, 0xFF000000);
    g.fill(x, by, x + fill, by + H, s.level() == 2 ? 0xFFFF5A3C : 0xFFE8E2D0);
    // The reserve line: a white tick taller than the bar.
    int rx =
        x + Math.max(0, Math.min(W, (int) Math.round((double) W * s.reserve() / s.capacity())));
    g.fill(rx, by - 3, rx + 1, by + H + 3, 0xFFFFFFFF);
    if (s.level() > 0) {
      int wy = by + H + 6;
      if (s.level() == 1) {
        // A triangle: rows 1, 3, 5, 7 pixels wide.
        for (int i = 0; i < 4; i++) {
          g.fill(x + 3 - i, wy + i * 2, x + 4 + i, wy + i * 2 + 2, 0xFFE6A23C);
        }
      } else {
        // Two bars.
        g.fill(x, wy, x + 2, wy + 8, 0xFFFF5A3C);
        g.fill(x + 5, wy, x + 7, wy + 8, 0xFFFF5A3C);
      }
      g.drawString(
          font,
          Component.translatable(s.level() == 2 ? "suit.air.warn2" : "suit.air.warn1"),
          x + 12,
          wy,
          0xFFFFFFFF,
          false);
      g.drawString(
          font,
          Component.translatable("suit.air.hud.walk", s.home()),
          x + 12,
          wy + 10,
          0xFF9AA5B1,
          false);
    }
  }
}
