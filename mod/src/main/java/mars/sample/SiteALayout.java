package mars.sample;

import java.util.ArrayList;
import java.util.List;

/**
 * The shape of Site A (build spec 3.4), pure: offsets in blocks from the site's centre, x east and
 * z south. Two outcrops of dark basalt, loose dark sand around and between them, and a marker cairn
 * with a flag. The glue puts each column on the ground at its own place, so the site follows the
 * terrain. Every sand cell is within {@link #MAX_SAND_TO_BASALT} blocks of a basalt column, so a
 * scoop there always finds "soil beside basalt".
 */
public final class SiteALayout {
  private SiteALayout() {}

  public enum Part {
    /** A column of dark basalt, {@code height} blocks tall. */
    BASALT,
    /** The top of the ground becomes dark sand (raised one block if the ground is not loose). */
    SAND,
    /** The marker cairn: basalt blocks with a flag on top. */
    CAIRN
  }

  public record Column(int dx, int dz, Part part, int height) {}

  /** The most any sand cell is from the nearest basalt column (blocks, in x and z). */
  public static final int MAX_SAND_TO_BASALT = 3;

  /** Where the marker cairn stands, relative to the centre. */
  public static final int CAIRN_X = 0;

  public static final int CAIRN_Z = -2;

  public static List<Column> columns() {
    List<Column> out = new ArrayList<>();
    // West outcrop 3 x 2, east outcrop 3 x 2, each 2 high (spec: about 3 x 2 x 2 each).
    for (int x = -5; x <= -3; x++) {
      for (int z = -1; z <= 0; z++) {
        out.add(new Column(x, z, Part.BASALT, 2));
      }
    }
    for (int x = 2; x <= 4; x++) {
      for (int z = 1; z <= 2; z++) {
        out.add(new Column(x, z, Part.BASALT, 2));
      }
    }
    // Sand patch: a disc of radius 7 around the centre, minus the rock.
    for (int x = -8; x <= 8; x++) {
      for (int z = -6; z <= 7; z++) {
        if (x * x + z * z <= 49
            && !(x == CAIRN_X && z == CAIRN_Z)
            && !isBasalt(out, x, z)
            && nearRock(out, x, z)) {
          out.add(new Column(x, z, Part.SAND, 0));
        }
      }
    }
    // The cairn stands just north of the centre, between the outcrops.
    out.add(new Column(CAIRN_X, CAIRN_Z, Part.CAIRN, 3));
    return List.copyOf(out);
  }

  private static boolean isBasalt(List<Column> cols, int x, int z) {
    for (Column c : cols) {
      if (c.part() == Part.BASALT && c.dx() == x && c.dz() == z) {
        return true;
      }
    }
    return false;
  }

  private static boolean nearRock(List<Column> cols, int x, int z) {
    for (Column c : cols) {
      if (c.part() == Part.BASALT
          && Math.max(Math.abs(c.dx() - x), Math.abs(c.dz() - z)) <= MAX_SAND_TO_BASALT) {
        return true;
      }
    }
    return false;
  }
}
