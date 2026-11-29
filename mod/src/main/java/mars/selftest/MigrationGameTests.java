package mars.selftest;

import java.util.ArrayList;
import java.util.List;
import mars.gates.GateTracker;
import mars.index.sim.PlanetState;
import mars.planets.PlanetData;
import mars.planets.PlanetManager;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Save migration, schemas 1 to 7 in one place (audit re-check F-21): a full current save is
 * stripped of what each older build did not write, and every result must load, keep what it had,
 * default what it lacked and resave as the current schema. A newer schema is refused.
 */
@GameTestHolder("mars")
@PrefixGameTestTemplate(false)
public final class MigrationGameTests {
  private MigrationGameTests() {}

  private static PlanetData load(ServerLevel level, CompoundTag tag) {
    return PlanetData.load(
        level.dimension().location().toString(),
        PlanetManager.pace(level),
        PlanetManager.seed(level),
        tag,
        level.registryAccess());
  }

  /** Keys first written at each schema (the schema numbers in PlanetState.CURRENT_SCHEMA's doc). */
  private static final String[][] ADDED_AT = {
    {"2", "batteryCharge"},
    {"3", "gates"},
    {"4", "history"},
    {"5", "frost"},
    {"6", "domes"},
    {"7", "life"},
    {"8", "hazards"}
  };

  @GameTest(template = "empty", batch = "mars_migration")
  public static void everyOldSchemaLoadsAndAFutureOneIsRefused(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    PlanetData data = PlanetManager.resetForSelfTest(level);
    var sim = data.sim();
    sim.model().advanceSols(0.5);
    sim.addMachine("mars:regolith_outgasser", 1L);
    sim.addMachine("mars:regolith_outgasser", 2L);
    sim.gates().latch("mars:dome_stable", GateTracker.Cause.ADMIN, 0);
    double pressure = sim.model().current(mars.core.Ids.PRESSURE);
    CompoundTag full = data.save(new CompoundTag(), level.registryAccess());
    List<String> bad = new ArrayList<>();
    for (String[] row : ADDED_AT) {
      for (int i = 1; i < row.length; i++) {
        if (!full.contains(row[i])) {
          bad.add("current save has no key " + row[i] + " (the table drifted)");
        }
      }
    }
    for (int schema = 1; schema <= PlanetState.CURRENT_SCHEMA; schema++) {
      CompoundTag t = full.copy();
      t.putInt("schema", schema);
      for (String[] row : ADDED_AT) {
        if (Integer.parseInt(row[0]) > schema) {
          for (int i = 1; i < row.length; i++) {
            t.remove(row[i]);
          }
        }
      }
      try {
        var loaded = load(level, t).sim();
        CompoundTag out = load(level, t).save(new CompoundTag(), level.registryAccess());
        if (Math.abs(loaded.model().current(mars.core.Ids.PRESSURE) - pressure) > 1e-9
            || loaded.machineCount("mars:regolith_outgasser") != 2
            || loaded.gates().isLatched("mars:dome_stable") != (schema >= 3)
            || out.getInt("schema") != PlanetState.CURRENT_SCHEMA) {
          bad.add("schema " + schema + " loaded wrong");
        }
      } catch (RuntimeException e) {
        bad.add("schema " + schema + " threw " + e);
      }
    }
    boolean refused = false;
    CompoundTag future = full.copy();
    future.putInt("schema", PlanetState.CURRENT_SCHEMA + 1);
    try {
      load(level, future);
    } catch (RuntimeException e) {
      refused = true;
    }
    PlanetManager.resetForSelfTest(level);
    boolean ok =
        SelfTest.check(
            "migration.every_old_schema_loads",
            "schemas 1 to "
                + PlanetState.CURRENT_SCHEMA
                + " load keeping pressure and machines, gates only from schema 3, and resave as the current schema; a newer schema is refused",
            bad.isEmpty() ? "all load, future refused=" + refused : bad.toString(),
            bad.isEmpty() && refused);
    if (ok) {
      h.succeed();
    } else {
      h.fail("migration check failed; see MARS-SELFTEST lines");
    }
  }
}
