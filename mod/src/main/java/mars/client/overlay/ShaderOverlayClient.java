package mars.client.overlay;

import com.mojang.brigadier.arguments.StringArgumentType;
import mars.client.sky.SkyClient;
import mars.visual.ShaderOverlay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * The shader pressure overlay layer. A GUI layer is drawn by {@code Gui.render} after {@code
 * GameRenderer.renderLevel} returns; Iris runs its composite and final passes inside {@code
 * renderLevel} (MixinLevelRenderer {@code iris$endLevelRender} calls {@code
 * pipeline.finalizeLevelRendering()} before RETURN), so this layer lands on top of the shader
 * pack's final image. Registered below all other layers so the hotbar and chat stay clear.
 *
 * <p>Cost per frame when active: one {@link ShaderOverlay#compute}, three fills. When off: one mode
 * read and early return.
 */
public final class ShaderOverlayClient {
  private static final ShaderPackDetector DETECTOR = new ShaderPackDetector();

  private ShaderOverlayClient() {}

  public static void init(IEventBus modBus) {
    modBus.addListener(
        (RegisterGuiLayersEvent e) ->
            e.registerBelowAll(
                ResourceLocation.fromNamespaceAndPath("mars", "shader_overlay"),
                (g, delta) -> draw(g, delta.getGameTimeDeltaPartialTick(false))));
    NeoForge.EVENT_BUS.addListener((RegisterClientCommandsEvent e) -> registerCommand(e));
  }

  private static void draw(GuiGraphics g, float partial) {
    Minecraft mc = Minecraft.getInstance();
    ShaderOverlay.Mode mode = ShaderOverlayConfig.mode();
    if (mc.level == null
        || mode == ShaderOverlay.Mode.OFF
        || !ShaderOverlay.shouldDraw(
            mode,
            mode == ShaderOverlay.Mode.AUTO && DETECTOR.inUse(),
            SkyClient.onMars(mc.level),
            mc.screen != null)) {
      return;
    }
    ShaderOverlay.Params p = SkyClient.overlayParams(mc.level.getTimeOfDay(partial));
    if (p == null) {
      return;
    }
    int w = g.guiWidth();
    int h = g.guiHeight();
    g.fill(0, 0, w, h, p.tintArgb());
    int clear = p.hazeClearArgb();
    int top = Math.round(h * 0.35f);
    int bottom = Math.round(h * 0.80f);
    g.fillGradient(0, 0, w, top, p.hazeEdgeArgb(), clear);
    g.fillGradient(
        0,
        bottom,
        w,
        h,
        clear,
        ShaderOverlay.argb(p.hazeRgb(), p.hazeAlpha() * 0.6)); // the lower edge is lighter
  }

  private static void registerCommand(RegisterClientCommandsEvent e) {
    e.getDispatcher()
        .register(
            Commands.literal("mars_overlay")
                .executes(
                    ctx -> {
                      say("Shader overlay: " + ShaderOverlayConfig.mode().name().toLowerCase());
                      return 1;
                    })
                .then(
                    Commands.argument("mode", StringArgumentType.word())
                        .suggests(
                            (c, b) -> {
                              b.suggest("auto");
                              b.suggest("on");
                              b.suggest("off");
                              return b.buildFuture();
                            })
                        .executes(
                            ctx -> {
                              String s = StringArgumentType.getString(ctx, "mode");
                              if (!s.equalsIgnoreCase("auto")
                                  && !s.equalsIgnoreCase("on")
                                  && !s.equalsIgnoreCase("off")) {
                                say("Use /mars_overlay auto, on or off");
                                return 0;
                              }
                              ShaderOverlay.Mode m = ShaderOverlay.Mode.parse(s);
                              ShaderOverlayConfig.MODE.set(m);
                              ShaderOverlayConfig.SPEC.save();
                              say(
                                  "Shader overlay: "
                                      + m.name().toLowerCase()
                                      + (m == ShaderOverlay.Mode.AUTO
                                          ? " (only when a shader pack is running)"
                                          : ""));
                              return 1;
                            })));
  }

  private static void say(String text) {
    Minecraft.getInstance().gui.getChat().addMessage(Component.literal(text));
  }
}
