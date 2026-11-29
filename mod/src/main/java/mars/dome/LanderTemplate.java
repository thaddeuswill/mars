package mars.dome;

import java.util.ArrayList;
import java.util.List;

/**
 * Cargo lander and salvage apron, expressed in blocks without Minecraft types. The origin is the
 * northwest corner at ground level. Positive z points toward the ramp and Cairn.
 */
public final class LanderTemplate {
  public static final int SIZE_X = 15;
  public static final int SIZE_Y = 12;
  public static final int SIZE_Z = 19;

  /** Palette slots for the ship, its access ramp, and the cargo apron. */
  public enum Kind {
    HULL,
    DARK,
    GLASS,
    FRAME,
    FOOT,
    DECK,
    STRIPE,
    HATCH,
    RAMP,
    LIGHT,
    MAST,
    DISH,
    INSIGNIA,
    CARGO,
    SALVAGE
  }

  public record Cell(int x, int y, int z, Kind kind) {}

  private static final List<Cell> CELLS = build();

  private LanderTemplate() {}

  /** Occupied cells, from footpads and apron up to the top of the antenna. */
  public static List<Cell> cells() {
    return CELLS;
  }

  private static List<Cell> build() {
    Kind[][][] model = new Kind[SIZE_Y][SIZE_Z][SIZE_X];
    legs(model);
    hull(model);
    ramp(model);
    antenna(model);
    apron(model);

    List<Cell> cells = new ArrayList<>();
    for (int y = 0; y < SIZE_Y; y++) {
      for (int z = 0; z < SIZE_Z; z++) {
        for (int x = 0; x < SIZE_X; x++) {
          if (model[y][z][x] != null) {
            cells.add(new Cell(x, y, z, model[y][z][x]));
          }
        }
      }
    }
    return List.copyOf(cells);
  }

  private static void legs(Kind[][][] model) {
    for (int z : new int[] {2, 9}) {
      // The two rails step outward from the cargo deck into broad ground contact pads.
      fill(model, 1, 2, 1, z, z + 1, Kind.FOOT);
      fill(model, 12, 13, 1, z, z + 1, Kind.FOOT);
      fill(model, 2, 3, 2, z, z + 1, Kind.FRAME);
      fill(model, 11, 12, 2, z, z + 1, Kind.FRAME);
      fill(model, 3, 4, 3, z, z + 1, Kind.FRAME);
      fill(model, 10, 11, 3, z, z + 1, Kind.FRAME);
    }
  }

  private static void hull(Kind[][][] model) {
    fill(model, 5, 9, 3, 4, 9, Kind.DARK);
    fill(model, 4, 10, 4, 2, 12, Kind.DECK);

    // A tapered pressure shell above the darker cargo deck. Leave the central volume hollow.
    for (int y = 5; y <= 7; y++) {
      for (int z = 2; z <= 12; z++) {
        int left = z == 2 || z == 12 ? 4 : 3;
        int right = 14 - left;
        for (int x = left; x <= right; x++) {
          if (z == 2 || z == 12 || x == left || x == right) {
            place(model, x, y, z, shellKind(x, y, z));
          }
        }
      }
    }
    for (int z = 3; z <= 11; z++) {
      for (int x = 4; x <= 10; x++) {
        boolean rim = x == 4 || x == 10 || z == 3 || z == 11;
        place(model, x, 8, z, rim ? Kind.FRAME : Kind.HULL);
      }
    }
    fill(model, 5, 9, 9, 4, 10, Kind.HULL);
  }

  private static Kind shellKind(int x, int y, int z) {
    if (y == 7 && (x == 3 || x == 11) && z == 8 || y == 6 && z == 12 && x == 7) {
      return Kind.INSIGNIA;
    }
    if (z == 12 && x == 7 && y == 5) {
      return Kind.HATCH;
    }
    if (z == 12 && (x == 5 || x == 9) && y == 6) {
      return Kind.LIGHT;
    }
    if (y == 6
        && ((z == 2 && x >= 6 && x <= 8)
            || ((x == 3 || x == 11) && (z == 4 || z == 5 || z == 7)))) {
      return Kind.GLASS;
    }
    if (y == 5 && (z >= 8 || z == 2)) {
      return (x + z) % 2 == 0 ? Kind.STRIPE : Kind.DARK;
    }
    if (y == 7 && (z == 2 || z == 12)) {
      return Kind.FRAME;
    }
    return Kind.HULL;
  }

  private static void ramp(Kind[][][] model) {
    for (int z = 13; z <= 16; z++) {
      int y = 17 - z;
      fill(model, 6, 8, y, z, z, Kind.RAMP);
      Kind edge = z % 2 == 0 ? Kind.STRIPE : Kind.FRAME;
      place(model, 5, y, z, edge);
      place(model, 9, y, z, edge);
    }
    place(model, 5, 5, 13, Kind.LIGHT);
    place(model, 9, 5, 13, Kind.LIGHT);
  }

  private static void antenna(Kind[][][] model) {
    place(model, 9, 10, 4, Kind.MAST);
    place(model, 9, 11, 4, Kind.LIGHT);
    place(model, 6, 10, 5, Kind.DISH);
  }

  private static void apron(Kind[][][] model) {
    // Leave the approach down the center open. The salvage crate sits on the ramp's east side.
    fill(model, 1, 4, 1, 14, 16, Kind.DECK);
    fill(model, 10, 13, 1, 14, 16, Kind.DECK);
    fill(model, 1, 4, 1, 17, 17, Kind.STRIPE);
    fill(model, 10, 13, 1, 17, 17, Kind.STRIPE);

    fill(model, 1, 2, 2, 14, 15, Kind.CARGO);
    place(model, 1, 3, 14, Kind.CARGO);
    place(model, 4, 2, 15, Kind.CARGO);
    fill(model, 12, 13, 2, 14, 15, Kind.CARGO);
    fill(model, 12, 13, 3, 14, 14, Kind.CARGO);
    place(model, 10, 2, 16, Kind.SALVAGE);
    place(model, 13, 2, 16, Kind.LIGHT);
  }

  private static void fill(
      Kind[][][] model, int minX, int maxX, int y, int minZ, int maxZ, Kind kind) {
    for (int z = minZ; z <= maxZ; z++) {
      for (int x = minX; x <= maxX; x++) {
        place(model, x, y, z, kind);
      }
    }
  }

  private static void place(Kind[][][] model, int x, int y, int z, Kind kind) {
    if (model[y][z][x] != null) {
      throw new IllegalStateException("Duplicate lander cell at " + x + "," + y + "," + z);
    }
    model[y][z][x] = kind;
  }
}
