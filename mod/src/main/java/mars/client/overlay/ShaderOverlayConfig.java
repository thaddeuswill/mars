package mars.client.overlay;

import mars.visual.ShaderOverlay;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Client config {@code mars-client.toml}: the one option {@code shaderOverlay}. */
public final class ShaderOverlayConfig {
  public static final ModConfigSpec SPEC;
  public static final ModConfigSpec.EnumValue<ShaderOverlay.Mode> MODE;

  static {
    ModConfigSpec.Builder b = new ModConfigSpec.Builder();
    MODE =
        b.comment(
                "Pressure overlay for shader packs. A shader pack replaces the Mars sky and fog,",
                "so the sky no longer shows the air pressure. The overlay adds a faint tint and",
                "edge haze in the sky's colour. AUTO = only when a shader pack is running,",
                "ON = always, OFF = never. Change in game with /mars_overlay auto|on|off.")
            .defineEnum("shaderOverlay", ShaderOverlay.Mode.AUTO);
    SPEC = b.build();
  }

  private ShaderOverlayConfig() {}

  /** The current choice; AUTO if the config is not loaded yet. */
  public static ShaderOverlay.Mode mode() {
    try {
      return MODE.get();
    } catch (IllegalStateException notLoaded) {
      return ShaderOverlay.Mode.AUTO;
    }
  }
}
