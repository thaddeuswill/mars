package mars.client;

import mars.story.landing.LandingPayloads;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** An optional mission recap before the existing first-shift checklist choice. */
public final class LandingIntroScreen extends Screen {
  private static final int CHECKLIST_PAGE = 3;
  private int page;
  private int panelWidth;
  private int panelHeight;
  private int panelTop;
  private MultiLineLabel body;

  public LandingIntroScreen() {
    super(Component.translatable("landing.panel.title"));
  }

  @Override
  protected void init() {
    panelWidth = Math.min(width - 24, 336);
    body = MultiLineLabel.create(font, Component.translatable(pageKey("body")), panelWidth - 32);
    panelHeight = Math.max(122, 92 + body.getLineCount() * 12);
    panelTop = (height - panelHeight) / 2;
    int center = width / 2;
    int buttonY = panelTop + panelHeight - 33;
    if (page == CHECKLIST_PAGE) {
      int buttonWidth = Math.min(126, (panelWidth - 28) / 2);
      addRenderableWidget(
          Button.builder(Component.translatable("landing.button.start"), b -> choose(true))
              .bounds(center - 4 - buttonWidth, buttonY, buttonWidth, 20)
              .build());
      addRenderableWidget(
          Button.builder(Component.translatable("landing.button.skip"), b -> choose(false))
              .bounds(center + 4, buttonY, buttonWidth, 20)
              .build());
    } else {
      addRenderableWidget(
          Button.builder(Component.translatable("landing.recap.skip"), b -> show(CHECKLIST_PAGE))
              .bounds(center - 110, buttonY, 104, 20)
              .build());
      addRenderableWidget(
          Button.builder(Component.translatable("landing.recap.continue"), b -> show(page + 1))
              .bounds(center + 6, buttonY, 104, 20)
              .build());
    }
  }

  private void show(int next) {
    page = next;
    rebuildWidgets();
  }

  private String pageKey(String field) {
    return "landing.recap." + page + "." + field;
  }

  private void choose(boolean start) {
    PacketDistributor.sendToServer(new LandingPayloads.Choice(start));
    onClose();
  }

  @Override
  public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
    int left = (width - panelWidth) / 2;
    renderBackground(g, mouseX, mouseY, partialTick);
    g.fill(left, panelTop, left + panelWidth, panelTop + panelHeight, 0xEE171B21);
    g.fill(left, panelTop, left + panelWidth, panelTop + 2, 0xFFDA9865);
    g.drawString(
        font, Component.translatable(pageKey("heading")), left + 16, panelTop + 17, 0xFFF1D7B4);
    body.renderLeftAligned(g, left + 16, panelTop + 38, 12, 0xFFE5EAF0);
    for (var widget : renderables) {
      widget.render(g, mouseX, mouseY, partialTick);
    }
  }

  @Override
  public boolean isPauseScreen() {
    return false;
  }
}
