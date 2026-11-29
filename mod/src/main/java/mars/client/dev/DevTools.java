package mars.client.dev;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Dev-only client helper for repeatable in-game screenshots.
 *
 * <ul>
 *   <li>{@code /mars_shot <name>}: saves {@code screenshots/<name>.png} with Minecraft's own
 *       screenshot function.
 *   <li>{@code /mars_view <x> <y> <z> <yaw> <pitch>}: places the camera (teleports the player,
 *       hides the HUD).
 *   <li>With {@code -Dmars.shots.script=<file>}: creates a fresh creative test world from the title
 *       screen, then runs the script's lines one by one ({@code cmd <command>}, {@code wait
 *       <ticks>}, {@code view x y z yaw pitch}, {@code shot <name>}, {@code hud on|off}, {@code
 *       quit}).
 * </ul>
 */
public final class DevTools {
  private static final Logger LOG = LoggerFactory.getLogger("mars-devtools");
  private static final Deque<String> SCRIPT = new ArrayDeque<>();
  private static boolean worldRequested;
  private static int waitTicks;

  private DevTools() {}

  public static void init() {
    NeoForge.EVENT_BUS.addListener(DevTools::registerCommands);
    String script = System.getProperty("mars.shots.script");
    if (script != null) {
      try {
        List<String> lines = Files.readAllLines(Path.of(script));
        for (String l : lines) {
          if (!l.isBlank() && !l.startsWith("#")) {
            SCRIPT.add(l.trim());
          }
        }
      } catch (IOException e) {
        throw new IllegalStateException("Can't read shot script " + script, e);
      }
      NeoForge.EVENT_BUS.addListener(DevTools::onScreenInit);
      NeoForge.EVENT_BUS.addListener(DevTools::onTick);
      log("script loaded: " + SCRIPT.size() + " steps from " + script);
    }
  }

  private static void registerCommands(RegisterClientCommandsEvent event) {
    event
        .getDispatcher()
        .register(
            Commands.literal("mars_shot")
                .then(
                    Commands.argument("name", StringArgumentType.word())
                        .executes(
                            ctx -> {
                              shot(StringArgumentType.getString(ctx, "name"));
                              return 1;
                            })));
    event
        .getDispatcher()
        .register(
            Commands.literal("mars_view")
                .then(
                    Commands.argument("x", FloatArgumentType.floatArg())
                        .then(
                            Commands.argument("y", FloatArgumentType.floatArg())
                                .then(
                                    Commands.argument("z", FloatArgumentType.floatArg())
                                        .then(
                                            Commands.argument("yaw", FloatArgumentType.floatArg())
                                                .then(
                                                    Commands.argument(
                                                            "pitch", FloatArgumentType.floatArg())
                                                        .executes(
                                                            ctx -> {
                                                              view(
                                                                  FloatArgumentType.getFloat(
                                                                      ctx, "x"),
                                                                  FloatArgumentType.getFloat(
                                                                      ctx, "y"),
                                                                  FloatArgumentType.getFloat(
                                                                      ctx, "z"),
                                                                  FloatArgumentType.getFloat(
                                                                      ctx, "yaw"),
                                                                  FloatArgumentType.getFloat(
                                                                      ctx, "pitch"));
                                                              return 1;
                                                            })))))));
  }

  private static void onScreenInit(ScreenEvent.Init.Post event) {
    // A fresh game directory shows the accessibility welcome screen first; treat it like the title.
    boolean start =
        event.getScreen() instanceof TitleScreen
            || event.getScreen()
                instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
    if (worldRequested || !start) {
      return;
    }
    worldRequested = true;
    Minecraft mc = Minecraft.getInstance();
    // -Dmars.shots.world=<save folder name> opens that existing save instead of creating a fresh
    // one
    // (used to prove that a world made before W1 keeps its flat Mars).
    String existing = System.getProperty("mars.shots.world", "");
    if (!existing.isEmpty()) {
      log("title screen reached; opening existing world " + existing);
      mc.createWorldOpenFlows().openWorld(existing, () -> log("opening " + existing + " failed"));
      return;
    }
    String name = "mars-shots-" + System.currentTimeMillis();
    log("title screen reached; creating test world " + name);
    LevelSettings settings =
        new LevelSettings(
            name,
            GameType.CREATIVE,
            false,
            Difficulty.PEACEFUL,
            true,
            new GameRules(),
            WorldDataConfiguration.DEFAULT);
    WorldOptions options = new WorldOptions(20261126L, false, false);
    mc.createWorldOpenFlows()
        .createFreshLevel(
            name,
            settings,
            options,
            registries ->
                registries
                    .registryOrThrow(Registries.WORLD_PRESET)
                    .getHolderOrThrow(WorldPresets.FLAT)
                    .value()
                    .createWorldDimensions(),
            event.getScreen());
  }

  private static boolean holdingUse;

  private static net.minecraft.client.gui.screens.Screen lastScreen;

  /**
   * Opening an existing world can stop on a confirmation (backup or experimental-settings
   * question). A fresh world never does. Answer it so a script can run unattended.
   */
  private static void answerConfirmations(Minecraft mc) {
    var screen = mc.screen;
    if (screen == null || screen == lastScreen) {
      return;
    }
    lastScreen = screen;
    log("screen while waiting for the world: " + screen.getClass().getSimpleName());
    java.util.List<net.minecraft.client.gui.components.Button> buttons =
        screen.children().stream()
            .filter(c -> c instanceof net.minecraft.client.gui.components.Button)
            .map(c -> (net.minecraft.client.gui.components.Button) c)
            .toList();
    if (screen instanceof net.minecraft.client.gui.screens.BackupConfirmScreen
        && buttons.size() >= 2) {
      log("choosing: " + buttons.get(1).getMessage().getString());
      buttons.get(1).onPress(); // "Load without backup"
    } else if (screen instanceof net.minecraft.client.gui.screens.ConfirmScreen
        && !buttons.isEmpty()) {
      log("choosing: " + buttons.get(0).getMessage().getString());
      buttons.get(0).onPress();
    }
  }

  private static void onTick(ClientTickEvent.Post event) {
    Minecraft mc = Minecraft.getInstance();
    if (mc.player == null && !System.getProperty("mars.shots.world", "").isEmpty()) {
      answerConfirmations(mc);
    }
    if (mc.player == null || mc.level == null || SCRIPT.isEmpty()) {
      return;
    }
    if (waitTicks > 0) {
      waitTicks--;
      return;
    }
    if (holdingUse) {
      holdingUse = false;
      mc.options.keyUse.setDown(false);
    }
    String line = SCRIPT.poll();
    log("step: " + line);
    String[] p = line.split(" ", 2);
    switch (p[0]) {
      case "cmd" ->
          mc.player.connection.sendCommand(p[1].startsWith("/") ? p[1].substring(1) : p[1]);
      case "wait" -> waitTicks = Integer.parseInt(p[1]);
      case "hold" -> {
        // Hold the use key for N ticks (a brush needs a held right-click): "hold 50".
        mc.options.keyUse.setDown(true);
        holdingUse = true;
        waitTicks = Integer.parseInt(p[1]);
      }
      case "view" -> {
        String[] v = p[1].split(" ");
        view(
            Float.parseFloat(v[0]),
            Float.parseFloat(v[1]),
            Float.parseFloat(v[2]),
            Float.parseFloat(v[3]),
            Float.parseFloat(v[4]));
      }
      case "slot" -> mc.player.getInventory().selected = Integer.parseInt(p[1]);
      case "use" -> {
        // Right-click a block like a player: "use x y z" (real MultiPlayerGameMode path).
        String[] v = p[1].split(" ");
        var pos =
            new net.minecraft.core.BlockPos(
                Integer.parseInt(v[0]), Integer.parseInt(v[1]), Integer.parseInt(v[2]));
        var r =
            mc.gameMode.useItemOn(
                mc.player,
                net.minecraft.world.InteractionHand.MAIN_HAND,
                new net.minecraft.world.phys.BlockHitResult(
                    net.minecraft.world.phys.Vec3.atCenterOf(pos),
                    net.minecraft.core.Direction.EAST,
                    pos,
                    false));
        log("use " + pos.toShortString() + " -> " + r);
      }
      case "useitem" ->
          log(
              "useitem -> "
                  + mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND));
      case "menuclick" -> {
        // Click a slot of the open container screen like a player: "menuclick <slot>".
        mc.gameMode.handleInventoryMouseClick(
            mc.player.containerMenu.containerId,
            Integer.parseInt(p[1]),
            0,
            net.minecraft.world.inventory.ClickType.PICKUP,
            mc.player);
        log("menuclick " + p[1]);
      }
      case "mouse" -> {
        // Move the pointer to window pixel (x, y), so a slot under it shows its tooltip: "mouse x
        // y".
        String[] v = p[1].split(" ");
        double mx = Double.parseDouble(v[0]);
        double my = Double.parseDouble(v[1]);
        org.lwjgl.glfw.GLFW.glfwSetCursorPos(mc.getWindow().getWindow(), mx, my);
        // Under a virtual display the move event may not arrive, so set the handler's position too.
        try {
          for (String name : new String[] {"xpos", "ypos"}) {
            var f = net.minecraft.client.MouseHandler.class.getDeclaredField(name);
            f.setAccessible(true);
            f.setDouble(mc.mouseHandler, name.equals("xpos") ? mx : my);
          }
        } catch (ReflectiveOperationException e) {
          log("mouse: " + e);
        }
      }
      case "button" -> {
        if (mc.screen != null) {
          var button =
              mc.screen.children().stream()
                  .filter(net.minecraft.client.gui.components.Button.class::isInstance)
                  .map(net.minecraft.client.gui.components.Button.class::cast)
                  .filter(
                      candidate ->
                          candidate.active
                              && candidate.getMessage().getContents()
                                  instanceof
                                  net.minecraft.network.chat.contents.TranslatableContents label
                              && label.getKey().equals(p[1]))
                  .findFirst();
          if (button.isPresent()) {
            button.get().onPress();
            log("pressed button " + p[1]);
            break;
          }
        }
        log("button unavailable: " + p[1]);
      }
      case "closescreen" -> mc.setScreen(null);
      case "hud" -> mc.options.hideGui = !"on".equals(p[1]);
      case "fps" ->
          log("fps=" + mc.getFps() + " (frames in the last second, as Minecraft counts them)");
      case "journal" -> mars.client.JournalClient.requestOpen();
      case "inventory" ->
          mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));
      case "close" -> mc.setScreen(null);
      case "shot" -> shot(p[1]);
      case "quit" -> {
        log("quitting");
        mc.stop();
      }
      default -> log("unknown step ignored: " + line);
    }
  }

  private static void view(float x, float y, float z, float yaw, float pitch) {
    Minecraft mc = Minecraft.getInstance();
    if (mc.player == null) {
      return;
    }
    mc.player.connection.sendCommand(
        String.format(
            java.util.Locale.ROOT, "tp @s %.2f %.2f %.2f %.1f %.1f", x, y, z, yaw, pitch));
    // Stay where the camera was put: a creative player in the air would otherwise fall before
    // the shot (found in the BACKLOG #28 screenshots). Spectators always fly.
    if (mc.player.getAbilities().mayfly) {
      mc.player.getAbilities().flying = true;
      mc.player.onUpdateAbilities();
    }
    mc.options.hideGui = true;
  }

  private static void shot(String name) {
    Minecraft mc = Minecraft.getInstance();
    Screenshot.grab(
        mc.gameDirectory,
        name + ".png",
        mc.getMainRenderTarget(),
        msg -> log("screenshot " + name + ": " + msg.getString()));
  }

  private static void log(String s) {
    LOG.info(s);
    System.out.println("MARS-SHOTS " + s);
  }
}
