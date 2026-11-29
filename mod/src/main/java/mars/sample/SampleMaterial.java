package mars.sample;

import java.util.Locale;

/**
 * What a survey sample is made of (build spec 3.2). The ids match {@code data/mars/samples/
 * materials.json}; a unit test compares the two.
 */
public enum SampleMaterial {
  REGOLITH_BESIDE_BASALT(Kind.SURFACE),
  LOOSE_REGOLITH(Kind.SURFACE),
  BASALT_CHIP(Kind.SURFACE),
  DURICRUST_CHIP(Kind.SURFACE),
  ICE_CORE(Kind.CORE),
  DRY_CORE(Kind.CORE);

  public enum Kind {
    SURFACE,
    CORE
  }

  private final Kind kind;

  SampleMaterial(Kind kind) {
    this.kind = kind;
  }

  public Kind kind() {
    return kind;
  }

  public boolean isCore() {
    return kind == Kind.CORE;
  }

  /** True for the core that found ice. */
  public boolean isIce() {
    return this == ICE_CORE;
  }

  public String id() {
    return name().toLowerCase(Locale.ROOT);
  }

  /** The material for an id, or null when unknown (a newer or older save). */
  public static SampleMaterial byId(String id) {
    for (SampleMaterial m : values()) {
      if (m.id().equals(id)) {
        return m;
      }
    }
    return null;
  }
}
