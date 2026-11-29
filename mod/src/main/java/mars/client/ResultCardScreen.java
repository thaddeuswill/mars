package mars.client;

import mars.sample.ResultCards;
import mars.sample.SampleMaterial;
import mars.story.quest.QuestPayloads;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/**
 * The bench's result card (build spec 4.1): one idea. The title, what the sample tells us, where to
 * prospect next, a one-line real-world label, and a Close button. Every word comes from the
 * language file by the material id; the server sends no text. Closing with Escape is the same as
 * Close. Does not pause a multiplayer game.
 */
public final class ResultCardScreen extends Screen {
  private static final int WIDTH = 236;
  private final QuestPayloads.ResultCard card;
  private final SampleMaterial material;

  public ResultCardScreen(QuestPayloads.ResultCard card) {
    super(Component.translatable("sample.card.header"));
    this.card = card;
    this.material = SampleMaterial.byId(card.material());
  }

  private Component titleText() {
    return material == null
        ? Component.translatable("sample.material.unknown")
        : Component.translatable(ResultCards.titleKey(material));
  }

  private Component bodyText() {
    return material == null
        ? Component.translatable("sample.bench.unreadable")
        : Component.translatable(ResultCards.textKey(material));
  }

  private Component nextText() {
    return material == null
        ? Component.empty()
        : Component.translatable(
            ResultCards.nextKey(material),
            Component.translatable("sample.dir." + card.dir()),
            card.dist());
  }

  private java.util.List<FormattedCharSequence> lines(Component c, int width) {
    return font.split(c, width);
  }

  @Override
  protected void init() {
    int height = layoutHeight();
    int top = (this.height - height) / 2;
    addRenderableWidget(
        Button.builder(Component.translatable("sample.card.close"), b -> onClose())
            .bounds(width / 2 - 40, top + height - 26, 80, 20)
            .build());
  }

  private int layoutHeight() {
    int inner = WIDTH - 20;
    int h = 12 + 12 + 14; // header, title, spacing
    h += lines(bodyText(), inner).size() * 10 + 6;
    h += lines(nextText(), inner).size() * 10 + 6;
    h += lines(Component.translatable("sample.bench.soon"), inner).size() * 10 + 4;
    h += lines(Component.translatable("sample.card.real"), inner).size() * 10 + 8;
    return h + 34;
  }

  @Override
  public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
    renderTransparentBackground(g);
    int height = layoutHeight();
    int left = (width - WIDTH) / 2;
    int top = (this.height - height) / 2;
    g.fill(left - 2, top - 2, left + WIDTH + 2, top + height + 2, 0xFF2A2420);
    g.fill(left, top, left + WIDTH, top + height, 0xFF3B342E);
    g.fill(left, top, left + WIDTH, top + 2, 0xFFE69F00);
    int x = left + 10;
    int y = top + 8;
    Component header =
        Component.translatable(card.again() ? "sample.card.again" : "sample.card.header")
            .append(Component.literal("  -  "))
            .append(Component.translatable("sample.card.sol", card.sol()));
    g.drawString(font, header, x, y, 0xFFB9B2A8, false);
    y += 14;
    g.drawString(font, titleText(), x, y, 0xFFE6D7A3, false);
    y += 16;
    int inner = WIDTH - 20;
    for (FormattedCharSequence l : lines(bodyText(), inner)) {
      g.drawString(font, l, x, y, 0xFFFFFFFF, false);
      y += 10;
    }
    y += 6;
    for (FormattedCharSequence l : lines(nextText(), inner)) {
      g.drawString(font, l, x, y, 0xFFF2C14E, false);
      y += 10;
    }
    y += 6;
    for (FormattedCharSequence l : lines(Component.translatable("sample.bench.soon"), inner)) {
      g.drawString(font, l, x, y, 0xFF9A948C, false);
      y += 10;
    }
    y += 4;
    for (FormattedCharSequence l : lines(Component.translatable("sample.card.real"), inner)) {
      g.drawString(font, l, x, y, 0xFF8FB8D0, false);
      y += 10;
    }
    super.render(g, mouseX, mouseY, partialTick);
  }

  @Override
  public boolean isPauseScreen() {
    return false;
  }
}
