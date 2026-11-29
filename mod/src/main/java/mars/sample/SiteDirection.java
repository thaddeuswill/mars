package mars.sample;

/**
 * A plain direction and distance for "where to prospect next" lines, pure. x grows east and z grows
 * south (Minecraft). The distance is rounded to the nearest 10 blocks, like a sample's site.
 */
public final class SiteDirection {
  private SiteDirection() {}

  /** The eight points, clockwise from north. The lang key is {@code sample.dir.<name>}. */
  public static final String[] POINTS = {
    "north", "northeast", "east", "southeast", "south", "southwest", "west", "northwest"
  };

  /** The point a step of (dx, dz) heads toward; north for no step. */
  public static String point(double dx, double dz) {
    if (dx == 0 && dz == 0) {
      return POINTS[0];
    }
    // Angle clockwise from north: north is -z, east is +x.
    double deg = Math.toDegrees(Math.atan2(dx, -dz));
    if (deg < 0) {
      deg += 360.0;
    }
    return POINTS[(int) Math.round(deg / 45.0) % 8];
  }

  /** The distance in blocks, rounded to the nearest 10. */
  public static int distance(double dx, double dz) {
    return SampleRecord.roundSite((int) Math.round(Math.hypot(dx, dz)));
  }
}
