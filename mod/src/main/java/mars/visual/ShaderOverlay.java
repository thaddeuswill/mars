package mars.visual;

import java.util.Locale;

/**
 * The shader pressure overlay (BACKLOG owner test "all the pressures look the same"): pure maths
 * and rules for a faint screen tint and edge haze drawn on top of a shader pack's image, so the
 * pressure cue survives a pack that replaces the sky and fog. No Minecraft types, so it is unit
 * tested. All strengths are INVENTED estimates (to be tuned by the owner's eye, not by a source).
 *
 * <p>Cost: one {@link #compute} per frame when the overlay is active: two OKLab mixes, a few
 * multiplies. When it is not active, nothing is computed.
 */
public final class ShaderOverlay {
  private ShaderOverlay() {}

  /** Lowest and highest tint alpha (0..1). INVENTED. */
  public static final double TINT_MIN = 0.06;

  public static final double TINT_MAX = 0.14;

  /** Haze alpha at the screen edge when fog density is 1. INVENTED. */
  public static final double HAZE_AT_FULL_DENSITY = 0.35;

  /** The pressures the stage runs between (the first and last sky keyframe). */
  private static final double LOW_KPA = 0.6;

  private static final double HIGH_KPA = 75.0;

  /** The player's choice (client config {@code shaderOverlay}). */
  public enum Mode {
    AUTO,
    ON,
    OFF;

    /** Reads "auto", "on" or "off" in any case; anything else gives {@link #AUTO}. */
    public static Mode parse(String text) {
      if (text == null) {
        return AUTO;
      }
      return switch (text.trim().toLowerCase(Locale.ROOT)) {
        case "on", "true" -> ON;
        case "off", "false" -> OFF;
        default -> AUTO;
      };
    }
  }

  /**
   * Whether to draw now. Never in a GUI screen, never off Mars, never when keyframes are missing;
   * ON draws always, OFF never, AUTO only when a shader pack is running.
   */
  public static boolean shouldDraw(
      Mode mode, boolean shaderPackInUse, boolean onMars, boolean screenOpen) {
    if (!onMars || screenOpen) {
      return false;
    }
    return switch (mode) {
      case OFF -> false;
      case ON -> true;
      case AUTO -> shaderPackInUse;
    };
  }

  /** What to draw: colours are 0xRRGGBB, alphas 0..1. */
  public record Params(int tintRgb, double tintAlpha, int hazeRgb, double hazeAlpha) {
    public static final Params NONE = new Params(0, 0, 0, 0);

    /** 0xAARRGGBB with the tint alpha. */
    public int tintArgb() {
      return argb(tintRgb, tintAlpha);
    }

    /** 0xAARRGGBB of the haze at the screen edge. */
    public int hazeEdgeArgb() {
      return argb(hazeRgb, hazeAlpha);
    }

    /** The same haze colour fully transparent (the inner end of the gradient). */
    public int hazeClearArgb() {
      return hazeRgb;
    }
  }

  /** Packs an alpha (0..1) over 0xRRGGBB into 0xAARRGGBB. */
  public static int argb(int rgb, double alpha) {
    int a = (int) Math.round(Math.max(0, Math.min(1, alpha)) * 255);
    return (a << 24) | (rgb & 0xFFFFFF);
  }

  /** 0 at 0.6 kPa up to 1 at 75 kPa, on the log axis (the sky's axis). */
  public static double stage(double kpa) {
    if (!(kpa > 0)) {
      return 0;
    }
    double t =
        (Math.log10(kpa) - Math.log10(LOW_KPA)) / (Math.log10(HIGH_KPA) - Math.log10(LOW_KPA));
    return t < 0 ? 0 : (t > 1 ? 1 : t);
  }

  /** Tint alpha: 0.06 to 0.12 over the pressure stage, up to 0.02 more in a storm; max 0.14. */
  public static double tintAlpha(double kpa, double storm) {
    double s = clamp01(storm);
    return Math.min(TINT_MAX, TINT_MIN + 0.06 * stage(kpa) + 0.02 * s);
  }

  /**
   * Fog density 0..1 from the keyframes' fog fractions: the nearer the fog starts and ends, the
   * denser. (1 - mean of start and end.)
   */
  public static double fogDensity(double fogStart, double fogEnd) {
    double d = 1 - (fogStart + fogEnd) / 2;
    return d < 0 ? 0 : (d > 1 ? 1 : d);
  }

  /**
   * The overlay for the shown look. {@code day} is 0 (night) to 1 (day), as for the vanilla sky.
   * The tint is the middle of the sky gradient (zenith and horizon mixed in OKLab) and the haze is
   * the fog colour, both faded toward the night colour at night, so it matches the vanilla sky.
   */
  public static Params compute(SkyKeyframes.Look look, double shownKpa, double storm, double day) {
    int skyMid = Oklab.mix(look.zenith(), look.horizon(), 0.5);
    int tint = Oklab.mix(look.night(), skyMid, clamp01(day));
    int haze = Oklab.mix(look.night(), look.fog(), clamp01(day));
    double hazeAlpha =
        Math.min(0.5, HAZE_AT_FULL_DENSITY * fogDensity(look.fogStart(), look.fogEnd()));
    return new Params(tint, tintAlpha(shownKpa, storm), haze, hazeAlpha);
  }

  private static double clamp01(double v) {
    return v > 0 ? (v > 1 ? 1 : v) : 0; // NaN gives 0
  }
}
