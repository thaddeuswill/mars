package mars.sample;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import mars.sample.SiteALayout.Column;
import mars.sample.SiteALayout.Part;
import org.junit.jupiter.api.Test;

/** The shape of Site A and the directions in "where to prospect next" lines (pure). */
class SiteALayoutTest {
  @Test
  void twoOutcropsOfThreeByTwoAndOneCairn() {
    List<Column> cols = SiteALayout.columns();
    assertEquals(12, cols.stream().filter(c -> c.part() == Part.BASALT).count());
    assertTrue(cols.stream().filter(c -> c.part() == Part.BASALT).allMatch(c -> c.height() == 2));
    List<Column> cairn = cols.stream().filter(c -> c.part() == Part.CAIRN).toList();
    assertEquals(1, cairn.size());
    assertEquals(3, cairn.get(0).height());
  }

  @Test
  void noTwoColumnsShareACell() {
    Set<String> seen = new HashSet<>();
    for (Column c : SiteALayout.columns()) {
      assertTrue(seen.add(c.dx() + "," + c.dz()), "cell used twice: " + c);
    }
  }

  @Test
  void everySandCellIsBesideBasaltSoAScoopFindsIt() {
    List<Column> cols = SiteALayout.columns();
    long sand = cols.stream().filter(c -> c.part() == Part.SAND).count();
    assertTrue(sand >= 40, "a patch worth seeing: " + sand);
    for (Column s : cols) {
      if (s.part() != Part.SAND) {
        continue;
      }
      boolean near =
          cols.stream()
              .anyMatch(
                  b ->
                      b.part() == Part.BASALT
                          && Math.max(Math.abs(b.dx() - s.dx()), Math.abs(b.dz() - s.dz()))
                              <= SiteALayout.MAX_SAND_TO_BASALT);
      assertTrue(near, "sand with no basalt beside it: " + s);
      // The scoop's radius (data: 6) reaches the rock from every sand cell.
      assertTrue(SiteALayout.MAX_SAND_TO_BASALT <= 6);
    }
  }

  @Test
  void theSiteStaysInsideTheRadiusThePlayerHasToReach() {
    // Site A's radius in the quest data is 12 blocks; the whole site must fit inside it.
    for (Column c : SiteALayout.columns()) {
      assertTrue(Math.hypot(c.dx(), c.dz()) <= 12, "outside the arrival radius: " + c);
    }
  }

  @Test
  void directionsAreEightPointsClockwiseFromNorth() {
    assertEquals("north", SiteDirection.point(0, -10));
    assertEquals("east", SiteDirection.point(10, 0));
    assertEquals("south", SiteDirection.point(0, 10));
    assertEquals("west", SiteDirection.point(-10, 0));
    assertEquals("southeast", SiteDirection.point(10, 10));
    assertEquals("southwest", SiteDirection.point(-10, 10));
    assertEquals("northwest", SiteDirection.point(-10, -10));
    assertEquals("northeast", SiteDirection.point(10, -10));
    assertEquals("north", SiteDirection.point(0, 0));
    // The cold bank, Site B1, from the airlock: 129 east, 235 south: south-southeast.
    assertEquals("southeast", SiteDirection.point(129, 235));
    assertEquals(270, SiteDirection.distance(129, 235));
  }
}
