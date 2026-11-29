package mars;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Server-authoritative options: placement rules only. The pace of a world (standard or classroom,
 * group size) is the single switch {@code /mars pace} saved with the world ({@link
 * mars.planets.PaceData}, data/mars/pace.json). The old {@code group.size} and {@code
 * pace.classroom} options were removed in audit D-8: nothing read them. An old {@code
 * mars-server.toml} that still has them loads fine; the extra keys are dropped on the next save.
 */
public final class MarsServerConfig {
  public static final ModConfigSpec SPEC;
  public static final ModConfigSpec.BooleanValue CREATIVE_GATE_BYPASS;

  static {
    var builder = new ModConfigSpec.Builder();
    CREATIVE_GATE_BYPASS =
        builder
            .comment(
                "Allow Creative players to place gate-locked machines before the required goal.")
            .define("creativeGateBypass", true);
    SPEC = builder.build();
  }

  private MarsServerConfig() {}
}
