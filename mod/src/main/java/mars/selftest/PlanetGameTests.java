package mars.selftest;

import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.util.UUID;
import mars.core.Ids;
import mars.index.IndexDefinitions;
import mars.machines.MarsMachines;
import mars.machines.RegolithOutgasserBlock;
import mars.monitor.MonitorPayload;
import mars.monitor.MonitorSender;
import mars.monitor.view.MonitorView;
import mars.planets.PlanetData;
import mars.planets.PlanetManager;
import mars.planets.SessionControl;
import mars.planets.SessionData;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Stage 2 slice 1 checks in the GameTest server: planet data from the real reload path, a real
 * Outgasser block raising pressure through real ticks, saving, the Monitor payload, and the freeze
 * guard. Each test is in its own batch because tests in one batch run in parallel and these share
 * the one planet of the test world. In this server any level counts as a planet (test seam: {@code
 * mars.selftest.anyLevelIsPlanet}, set only by the gameTestServer run configuration).
 */
@GameTestHolder("mars")
@PrefixGameTestTemplate(false)
public final class PlanetGameTests {
  private PlanetGameTests() {}

  private static final double TOL = 1e-9;

  /**
   * Largest amount the polar frost can take over {@code dTicks} at the higher of two pressures
   * (slice 5: cold branch, 2 % of the pressure above 0.6 kPa per sol), so a check on the machines'
   * contribution stays exact to {@link #TOL} plus what the frost may remove.
   */
  private static double frostAllowance(double p0, double p1, long dTicks) {
    return 0.02 * Math.max(0, Math.max(p0, p1) - 0.6) * dTicks / 24_000.0;
  }

  private static final String PANEL = "mars:solar_panel";
  private static final long FAKE_PANEL = 9_000_000_000_000L;

  /** Give the shared test planet clean power (n panels without blocks); undo with unpower. */
  private static void power(PlanetData data, int n) {
    for (int i = 0; i < n; i++) {
      data.sim().addMachine(PANEL, FAKE_PANEL + i);
    }
  }

  private static void unpower(PlanetData data, int n) {
    for (int i = 0; i < n; i++) {
      data.sim().removeMachine(PANEL, FAKE_PANEL + i);
    }
  }

  private static void finish(GameTestHelper h, boolean ok, String what) {
    if (ok) {
      h.succeed();
    } else {
      h.fail(what + " failed; see MARS-SELFTEST lines");
    }
  }

  @GameTest(template = "empty", batch = "mars_data")
  public static void planetDataLoadedFromFiles(GameTestHelper h) {
    boolean loaded = IndexDefinitions.isLoaded();
    boolean ok =
        SelfTest.check(
            "planet.data_loaded",
            "definitions loaded by the reload listener",
            "isLoaded=" + loaded,
            loaded);
    if (loaded) {
      var d = IndexDefinitions.require();
      double start =
          d.index().parameters().stream()
              .filter(p -> p.id().equals(Ids.PRESSURE))
              .findFirst()
              .orElseThrow()
              .start();
      var out = d.machines().get(RegolithOutgasserBlock.TYPE);
      double rate = out == null ? Double.NaN : out.contributions().get(0).ratePerSol();
      ok &=
          SelfTest.check(
              "planet.pressure_start",
              "0.6 kPa from parameters/pressure.json",
              "start=" + start,
              Math.abs(start - 0.6) < TOL);
      ok &=
          SelfTest.check(
              "planet.outgasser_rate",
              "0.10 kPa/sol from machines/regolith_outgasser.json",
              "rate=" + rate,
              Math.abs(rate - 0.10) < TOL);
    }
    finish(h, ok, "planetDataLoadedFromFiles");
  }

  @GameTest(template = "empty", batch = "mars_pressure", timeoutTicks = 600)
  public static void outgasserRaisesPressureThroughRealTicks(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    // A fresh planet: the order batches run in changes when a batch is added, and other tests
    // leave machines behind (this test assumes it starts with none).
    PlanetData data = PlanetManager.resetForSelfTest(level);
    double p0 = data.sim().model().snapshot().get(Ids.PRESSURE);
    long t0 = data.sim().model().simTicks();
    int before = data.sim().machineCount(RegolithOutgasserBlock.TYPE);
    power(data, 2); // two clean panels = 10 units per sol, enough for two Outgassers (8)
    h.setBlock(new BlockPos(0, 1, 0), MarsMachines.REGOLITH_OUTGASSER.get());
    h.setBlock(new BlockPos(2, 1, 0), MarsMachines.REGOLITH_OUTGASSER.get());
    int after = data.sim().machineCount(RegolithOutgasserBlock.TYPE);
    boolean ok =
        SelfTest.check(
            "outgasser.placed_registers",
            "2 more machines on the planet",
            "before="
                + before
                + " after="
                + after
                + " net rate/sol="
                + data.sim().model().netRatePerSol(Ids.PRESSURE),
            after == before + 2);
    double rateWithTwo = data.sim().model().netRatePerSol(Ids.PRESSURE);
    h.runAfterDelay(
        230,
        () -> {
          long dTicks = data.sim().model().simTicks() - t0;
          double dp = data.sim().model().snapshot().get(Ids.PRESSURE) - p0;
          double expected = rateWithTwo * dTicks / 24_000.0;
          boolean ok2 =
              SelfTest.check(
                  "outgasser.raises_pressure",
                  "pressure rises by net rate x ticks/24000 = "
                      + expected
                      + " kPa over "
                      + dTicks
                      + " sim ticks",
                  "rose by "
                      + dp
                      + " kPa over "
                      + dTicks
                      + " sim ticks (steps="
                      + dTicks / 100
                      + ")",
                  dTicks >= 200
                      && dTicks % 100 == 0
                      && Math.abs(dp - expected) <= TOL + frostAllowance(p0, p0 + dp, dTicks));
          h.destroyBlock(new BlockPos(0, 1, 0));
          double rateOne = data.sim().model().netRatePerSol(Ids.PRESSURE);
          ok2 &=
              SelfTest.check(
                  "outgasser.break_unregisters",
                  "net rate falls to half after breaking one (" + rateWithTwo / 2 + ")",
                  "rate="
                      + rateOne
                      + " machines="
                      + data.sim().machineCount(RegolithOutgasserBlock.TYPE),
                  Math.abs(rateOne - rateWithTwo / 2) < TOL
                      && data.sim().machineCount(RegolithOutgasserBlock.TYPE) == before + 1);
          h.destroyBlock(new BlockPos(2, 1, 0));
          boolean back = data.sim().machineCount(RegolithOutgasserBlock.TYPE) == before;
          ok2 &=
              SelfTest.check(
                  "outgasser.cleanup",
                  "machine count back to " + before,
                  "count=" + data.sim().machineCount(RegolithOutgasserBlock.TYPE),
                  back);
          unpower(data, 2);
          data.sim().model().set(Ids.PRESSURE, p0); // put the shared planet back
          finish(h, ok2, "outgasserRaisesPressureThroughRealTicks");
        });
    if (!ok) {
      h.fail("outgasser placement did not register; see MARS-SELFTEST lines");
    }
  }

  @GameTest(template = "empty", batch = "mars_persist")
  public static void planetSavesAndReloads(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    PlanetData data = PlanetManager.data(level);
    BlockPos at = new BlockPos(0, 1, 0);
    power(data, 1);
    h.setBlock(at, MarsMachines.REGOLITH_OUTGASSER.get());
    data.sim().model().advanceSols(2); // under the 3 sol Dome stable hold, so no gate latches here
    CompoundTag tag = data.save(new CompoundTag(), level.registryAccess());
    PlanetData back =
        PlanetData.load(
            level.dimension().location().toString(),
            PlanetManager.pace(level),
            PlanetManager.seed(level),
            tag,
            level.registryAccess());
    boolean same = data.sim().toState().equals(back.sim().toState());
    boolean ok =
        SelfTest.check(
            "save.round_trip",
            "state after NBT save and load equals the state before",
            "same="
                + same
                + " pressure="
                + back.sim().model().snapshot().get(Ids.PRESSURE)
                + " nbtKeys="
                + tag.getAllKeys(),
            same && tag.getInt("schema") == mars.index.sim.PlanetState.CURRENT_SCHEMA);
    var hist = data.sim().history();
    ok &=
        SelfTest.check(
            "save.history_round_trip",
            "the pressure history and its Outgasser event come back from NBT unchanged",
            "samples="
                + hist.samples().size()
                + " events="
                + hist.events()
                + " back="
                + back.sim().history().events(),
            hist.samples().size() >= 2
                && !hist.events().isEmpty()
                && hist.samples().equals(back.sim().history().samples())
                && hist.events().equals(back.sim().history().events()));
    double rate = back.sim().model().netRatePerSol(Ids.PRESSURE);
    ok &=
        SelfTest.check(
            "save.machines_return",
            "reloaded planet still has the placed machine's rate",
            "net rate="
                + rate
                + " machines="
                + back.sim().machineCount(RegolithOutgasserBlock.TYPE),
            rate >= 0.10 - TOL);
    CompoundTag future = tag.copy();
    future.putInt("schema", 99);
    String refused;
    try {
      PlanetData.load(
          level.dimension().location().toString(),
          PlanetManager.pace(level),
          PlanetManager.seed(level),
          future,
          level.registryAccess());
      refused = "loaded (wrong)";
    } catch (IllegalStateException e) {
      refused = "refused: " + e.getMessage();
    }
    ok &=
        SelfTest.check(
            "save.newer_schema_refused",
            "a schema 99 save is refused",
            refused,
            refused.startsWith("refused"));
    h.destroyBlock(at);
    unpower(data, 1);
    data.sim().model().set(Ids.PRESSURE, 0.6);
    finish(h, ok, "planetSavesAndReloads");
  }

  @GameTest(template = "empty", batch = "mars_monitor")
  public static void monitorShowsRealValuesAndPayloadSurvivesTheWire(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    PlanetData data = PlanetManager.data(level);
    power(data, 2);
    h.setBlock(new BlockPos(0, 1, 0), MarsMachines.REGOLITH_OUTGASSER.get());
    h.setBlock(new BlockPos(2, 1, 0), MarsMachines.REGOLITH_OUTGASSER.get());
    double p0 = data.sim().model().snapshot().get(Ids.PRESSURE);
    int others = data.sim().machineCount(RegolithOutgasserBlock.TYPE) - 2;
    MonitorView view = MonitorSender.viewFor(level);
    MonitorView.Row pr = view.rows().get(0);
    boolean ok =
        SelfTest.check(
            "monitor.pressure_row",
            "pressure row shows the planet's pressure and a rising trend with an Outgasser cause line",
            "value="
                + pr.value()
                + " trend="
                + pr.trend()
                + " rate="
                + pr.trendRate()
                + " causes="
                + pr.causes(),
            pr.trend() == MonitorView.Trend.RISING
                && pr.causes().size() == 1
                && pr.causes().get(0).count() == 2 + others
                && pr.causes().get(0).sourceKey().equals("block.mars.regolith_outgasser"));
    MonitorPayload sent = new MonitorPayload(view);
    RegistryFriendlyByteBuf buf =
        new RegistryFriendlyByteBuf(Unpooled.buffer(), level.registryAccess());
    MonitorPayload.CODEC.encode(buf, sent);
    int bytes = buf.readableBytes();
    MonitorPayload got = MonitorPayload.CODEC.decode(buf);
    ok &=
        SelfTest.check(
            "monitor.payload_round_trip",
            "decoded payload equals the sent one",
            "bytes=" + bytes + " equal=" + got.equals(sent) + " leftover=" + buf.readableBytes(),
            got.equals(sent) && buf.readableBytes() == 0);
    MonitorView.Row goalRow =
        got.view().rows().stream().filter(r -> r.goal() != null).findFirst().orElse(null);
    ok &=
        SelfTest.check(
            "monitor.goal_bar_on_the_wire",
            "the next-gate bar (fraction, percent) arrives with the payload",
            "goal=" + (goalRow == null ? "none" : goalRow.goal()),
            goalRow != null
                && goalRow.goal().fraction() >= 0
                && goalRow.goal().fraction() <= 1
                && goalRow.goal().percent().endsWith("%"));

    MonitorView withPlot =
        new MonitorView(
            view.sols(),
            view.rows(),
            new MonitorView.History(
                java.util.List.of(
                    new MonitorView.Point(0.1, 0.6),
                    new MonitorView.Point(6.0, 0.6),
                    new MonitorView.Point(16.0, 1.6)),
                java.util.List.of(
                    new MonitorView.Marker(6.0, "monitor.event.placed.regolith_outgasser", null),
                    new MonitorView.Marker(9.0, "gate.reached", "gate.mars.dome_stable")),
                "kPa",
                new mars.monitor.view.GoalLine("gate.mars.phase_2_begins", 5.0, false)));
    RegistryFriendlyByteBuf plotBuf =
        new RegistryFriendlyByteBuf(Unpooled.buffer(), level.registryAccess());
    MonitorPayload.CODEC.encode(plotBuf, new MonitorPayload(withPlot));
    int plotBytes = plotBuf.readableBytes();
    MonitorPayload gotPlot = MonitorPayload.CODEC.decode(plotBuf);
    ok &=
        SelfTest.check(
            "monitor.history_payload_round_trip",
            "plot points and markers survive the network encoding",
            "bytes="
                + plotBytes
                + " equal="
                + gotPlot.view().equals(withPlot)
                + " leftover="
                + plotBuf.readableBytes(),
            gotPlot.view().equals(withPlot)
                && plotBuf.readableBytes() == 0
                && gotPlot.view().history().markers().size() == 2
                && gotPlot.view().history().goalLine().value() == 5.0);

    FakePlayer player =
        FakePlayerFactory.get(
            level,
            new GameProfile(
                UUID.fromString("6d617273-0000-4000-8000-000000000002"), "[MonitorTest]"));
    String result;
    try {
      InteractionResult r =
          level
              .getBlockState(h.absolutePos(new BlockPos(0, 1, 0)))
              .useWithoutItem(
                  level,
                  player,
                  new BlockHitResult(
                      Vec3.ZERO,
                      net.minecraft.core.Direction.UP,
                      h.absolutePos(new BlockPos(0, 1, 0)),
                      false));
      result = "outgasser use -> " + r;
    } catch (RuntimeException e) {
      result = "threw " + e;
    }
    ok &=
        SelfTest.check(
            "monitor.use_other_block_is_harmless",
            "using an Outgasser does nothing and doesn't throw",
            result,
            !result.startsWith("threw"));
    h.setBlock(new BlockPos(4, 1, 0), MarsMachines.PLANETARY_MONITOR.get());
    BlockPos mon = h.absolutePos(new BlockPos(4, 1, 0));
    try {
      InteractionResult r =
          level
              .getBlockState(mon)
              .useWithoutItem(
                  level,
                  player,
                  new BlockHitResult(Vec3.ZERO, net.minecraft.core.Direction.UP, mon, false));
      result = "monitor use -> " + r;
    } catch (RuntimeException e) {
      result = "threw " + e;
    }
    ok &=
        SelfTest.check(
            "monitor.use_block_sends",
            "using the Monitor block is handled on the server (CONSUME) without throwing",
            result,
            result.startsWith("monitor use -> ")
                && !result.contains("PASS")
                && result.contains("CONSUME"));
    h.destroyBlock(new BlockPos(0, 1, 0));
    h.destroyBlock(new BlockPos(2, 1, 0));
    h.destroyBlock(new BlockPos(4, 1, 0));
    unpower(data, 2);
    data.sim().model().set(Ids.PRESSURE, p0);
    finish(h, ok, "monitor");
  }

  /**
   * The freeze guard, driven by hand inside one tick: freezing the whole test server stops the
   * GameTest runner's own delays (the first version of this test hung until the watchdog killed
   * it), so the tick hook is called directly while the tick-rate manager is frozen and unfrozen.
   */
  @GameTest(template = "empty", batch = "mars_freeze")
  public static void frozenLevelDoesNotAdvanceThePlanet(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    PlanetData data = PlanetManager.data(level);
    var tm = level.getServer().tickRateManager();
    var event = new net.neoforged.neoforge.event.tick.LevelTickEvent.Post(() -> true, level);
    var s0 = data.sim().toState();
    boolean ok;
    try {
      tm.setFrozen(true);
      tm.tick(); // runsNormally() is refreshed by the manager's own tick
      for (int i = 0; i < 250; i++) {
        mars.planets.PlanetEvents.onLevelTick(event);
      }
      var s1 = data.sim().toState();
      ok =
          SelfTest.check(
              "freeze.stops_clock",
              "250 tick-hook calls while frozen change nothing",
              "simTicks "
                  + s0.simTicks()
                  + " -> "
                  + s1.simTicks()
                  + ", pending "
                  + s0.pendingTicks()
                  + " -> "
                  + s1.pendingTicks(),
              s0.simTicks() == s1.simTicks() && s0.pendingTicks() == s1.pendingTicks());
    } finally {
      tm.setFrozen(false);
      tm.tick();
    }
    var s2a = data.sim().toState();
    for (int i = 0; i < 250; i++) {
      mars.planets.PlanetEvents.onLevelTick(event);
    }
    var s2 = data.sim().toState();
    // 250 calls cross a step boundary 2 or 3 times depending on where the counter started.
    long expectedTicks = ((s2a.pendingTicks() + 250) / 100) * 100L;
    ok &=
        SelfTest.check(
            "freeze.resumes",
            "250 hook calls when not frozen advance the clock by "
                + expectedTicks
                + " sim ticks (counter started at "
                + s2a.pendingTicks()
                + ")",
            "simTicks " + s2a.simTicks() + " -> " + s2.simTicks(),
            s2.simTicks() - s2a.simTicks() == expectedTicks);
    finish(h, ok, "frozenLevelDoesNotAdvanceThePlanet");
  }

  /**
   * Pause (Stage 2 slice 2, invariant I-3): with the session paused the tick hook changes nothing,
   * both with the flag alone and with the vanilla freeze that {@link SessionControl} also sets. Run
   * by hand inside one tick for the same reason as the freeze test. Third-party machines stopping
   * under {@code /tick freeze} is vanilla's rule and is NOT tested here (Mekanism and Create are
   * not on the test classpath).
   */
  @GameTest(template = "empty", batch = "mars_session")
  public static void pausedSessionDoesNotAdvanceThePlanet(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    var server = level.getServer();
    PlanetData data = PlanetManager.data(level);
    var clock = SessionData.get(server).clock();
    var tm = server.tickRateManager();
    var event = new net.neoforged.neoforge.event.tick.LevelTickEvent.Post(() -> true, level);
    boolean ok = true;
    try {
      // 1. Flag alone (server not frozen): the planet must still stop.
      clock.pause();
      var a0 = data.sim().toState();
      for (int i = 0; i < 250; i++) {
        mars.planets.PlanetEvents.onLevelTick(event);
      }
      var a1 = data.sim().toState();
      ok &=
          SelfTest.check(
              "session.flag_stops_clock",
              "250 hook calls with the pause flag set change nothing",
              "simTicks "
                  + a0.simTicks()
                  + " -> "
                  + a1.simTicks()
                  + ", pending "
                  + a0.pendingTicks()
                  + " -> "
                  + a1.pendingTicks(),
              a0.equals(a1));
      clock.resume();
      // 2. Through the real control: flag and freeze together, then resume.
      int sessionBefore = clock.sessionNumber();
      boolean paused = SessionControl.pause(server, "gametest");
      tm.tick();
      boolean frozen = !tm.runsNormally();
      var b0 = data.sim().toState();
      for (int i = 0; i < 250; i++) {
        mars.planets.PlanetEvents.onLevelTick(event);
      }
      var b1 = data.sim().toState();
      ok &=
          SelfTest.check(
              "session.pause_control",
              "SessionControl.pause sets the flag and freezes the server; the planet does not move",
              "changed="
                  + paused
                  + " paused="
                  + clock.paused()
                  + " frozen="
                  + frozen
                  + " simTicks "
                  + b0.simTicks()
                  + " -> "
                  + b1.simTicks(),
              paused && clock.paused() && frozen && b0.equals(b1));
      boolean resumed = SessionControl.resume(server, "gametest");
      tm.tick();
      var c0 = data.sim().toState();
      for (int i = 0; i < 250; i++) {
        mars.planets.PlanetEvents.onLevelTick(event);
      }
      var c1 = data.sim().toState();
      long expected = ((c0.pendingTicks() + 250) / 100) * 100L;
      ok &=
          SelfTest.check(
              "session.resume_control",
              "resume unfreezes, starts session "
                  + (sessionBefore + 1)
                  + ", and the clock runs by "
                  + expected,
              "changed="
                  + resumed
                  + " session="
                  + clock.sessionNumber()
                  + " running="
                  + clock.running()
                  + " simTicks "
                  + c0.simTicks()
                  + " -> "
                  + c1.simTicks(),
              resumed
                  && clock.sessionNumber() == sessionBefore + 1
                  && tm.runsNormally()
                  && c1.simTicks() - c0.simTicks() == expected);
      // 3. The saved form keeps the pause across a restart.
      clock.pause();
      var saved = SessionData.get(server).save(new CompoundTag(), level.registryAccess());
      var back =
          mars.session.SessionClock.restore(
              saved.getInt("schema"), saved.getBoolean("paused"), saved.getInt("sessionNumber"));
      ok &=
          SelfTest.check(
              "session.pause_survives_save",
              "a paused session saved and restored is still paused, same session number",
              "paused=" + back.paused() + " session=" + back.sessionNumber() + " nbt=" + saved,
              back.paused() && back.sessionNumber() == clock.sessionNumber());
    } finally {
      SessionControl.resume(server, "gametest-cleanup");
      tm.tick();
    }
    finish(h, ok, "pausedSessionDoesNotAdvanceThePlanet");
  }

  /**
   * Owner-accepted rule (BACKLOG #32): an Outgasser keeps contributing while its chunk is unloaded.
   * A real block is placed in a far chunk, the chunk is released, and after it has really unloaded
   * the planet must still count the machine and still rise by its rate.
   */
  @GameTest(template = "empty", batch = "mars_unloaded", timeoutTicks = 600)
  public static void outgasserKeepsWorkingWhileItsChunkIsUnloaded(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    PlanetData data = PlanetManager.data(level);
    BlockPos far = new BlockPos(48_000, 100, 48_000);
    int cx = far.getX() >> 4;
    int cz = far.getZ() >> 4;
    int before = data.sim().machineCount(RegolithOutgasserBlock.TYPE);
    power(data, 1);
    level.setChunkForced(cx, cz, true);
    level.getChunk(cx, cz); // load it now
    level.setBlockAndUpdate(far, MarsMachines.REGOLITH_OUTGASSER.get().defaultBlockState());
    boolean placed = data.sim().machineCount(RegolithOutgasserBlock.TYPE) == before + 1;
    level.setChunkForced(cx, cz, false);
    h.runAfterDelay(
        150,
        () -> {
          boolean unloaded = !level.hasChunkAt(far);
          int during = data.sim().machineCount(RegolithOutgasserBlock.TYPE);
          double rate = data.sim().model().netRatePerSol(Ids.PRESSURE);
          long t0 = data.sim().model().simTicks();
          double p0 = data.sim().model().snapshot().get(Ids.PRESSURE);
          h.runAfterDelay(
              230,
              () -> {
                long dTicks = data.sim().model().simTicks() - t0;
                double dp = data.sim().model().snapshot().get(Ids.PRESSURE) - p0;
                double expected = rate * dTicks / 24_000.0;
                boolean ok =
                    SelfTest.check(
                        "outgasser.chunk_unloaded",
                        "chunk really unloaded, machine still counted, pressure rises by "
                            + expected
                            + " kPa over "
                            + dTicks
                            + " sim ticks",
                        "placed="
                            + placed
                            + " unloaded="
                            + unloaded
                            + " machines="
                            + during
                            + " (before "
                            + before
                            + ") rate="
                            + rate
                            + " rose by "
                            + dp,
                        placed
                            && unloaded
                            && during == before + 1
                            && rate >= 0.1 - TOL
                            && dTicks >= 200
                            && Math.abs(dp - expected)
                                <= TOL + frostAllowance(p0, p0 + dp, dTicks));
                // clean up: load the chunk, remove the block, restore pressure
                level.setChunkForced(cx, cz, true);
                level.getChunk(cx, cz);
                level.setBlockAndUpdate(
                    far, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
                level.setChunkForced(cx, cz, false);
                ok &=
                    SelfTest.check(
                        "outgasser.chunk_unloaded_cleanup",
                        "machine count back to " + before,
                        "count=" + data.sim().machineCount(RegolithOutgasserBlock.TYPE),
                        data.sim().machineCount(RegolithOutgasserBlock.TYPE) == before);
                unpower(data, 1);
                data.sim().model().set(Ids.PRESSURE, p0);
                finish(h, ok, "outgasserKeepsWorkingWhileItsChunkIsUnloaded");
              });
        });
  }

  /**
   * Slice 3 with real blocks: an Outgasser alone does nothing; a real solar panel (3 x 3 array)
   * powers it; dust cuts the rate; a battery adds capacity; the Monitor's Power row says which.
   */
  @GameTest(template = "empty", batch = "mars_power")
  public static void outgasserNeedsPowerFromRealBlocks(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    PlanetData data = PlanetManager.data(level);
    var sim = data.sim();
    double r0 = sim.model().netRatePerSol(Ids.PRESSURE);
    BlockPos outPos = new BlockPos(0, 1, 0);
    BlockPos panelPos = new BlockPos(6, 1, 6);
    h.setBlock(outPos, MarsMachines.REGOLITH_OUTGASSER.get());
    double alone = sim.model().netRatePerSol(Ids.PRESSURE) - r0;
    String state1 =
        MonitorSender.viewFor(level).rows().stream()
            .filter(r -> r.labelKey().equals("monitor.row.power"))
            .map(r -> String.valueOf(r.valueKey()))
            .findFirst()
            .orElse("none");
    boolean ok =
        SelfTest.check(
            "power.outgasser_alone_unpowered",
            "an Outgasser with no panel adds 0 kPa/sol and the Power row says unpowered",
            "added " + alone + " row=" + state1,
            Math.abs(alone) < TOL && state1.equals("monitor.power.unpowered"));
    h.setBlock(panelPos, MarsMachines.SOLAR_PANEL.get());
    double clean = sim.model().netRatePerSol(Ids.PRESSURE) - r0;
    ok &=
        SelfTest.check(
            "power.real_panel_powers_it",
            "a real clean solar panel gives the Outgasser its full 0.10 kPa/sol",
            "added " + clean + " supply=" + sim.power().supplyPerSol(),
            Math.abs(clean - 0.10) < TOL && Math.abs(sim.power().supplyPerSol() - 5.0) < TOL);
    var dusty =
        MarsMachines.SOLAR_PANEL
            .get()
            .defaultBlockState()
            .setValue(mars.machines.SolarPanelBlock.DUST_STAGE, 4);
    level.setBlock(h.absolutePos(panelPos), dusty, 3);
    double dust4 = sim.model().netRatePerSol(Ids.PRESSURE) - r0;
    ok &=
        SelfTest.check(
            "power.dust_stage_cuts_output",
            "a stage 4 panel (60 %) gives 3.0 of 4 units, so 0.075 kPa/sol",
            "added " + dust4 + " supply=" + sim.power().supplyPerSol(),
            Math.abs(dust4 - 0.075) < TOL && Math.abs(sim.power().supplyPerSol() - 3.0) < TOL);
    h.setBlock(new BlockPos(2, 1, 0), MarsMachines.BATTERY_BLOCK.get());
    ok &=
        SelfTest.check(
            "power.battery_adds_capacity",
            "a placed battery adds 10 units of capacity",
            "capacity=" + sim.power().capacity(),
            Math.abs(sim.power().capacity() - 10.0) < TOL);
    h.destroyBlock(new BlockPos(2, 1, 0));
    h.destroyBlock(panelPos);
    h.destroyBlock(outPos);
    ok &=
        SelfTest.check(
            "power.cleanup",
            "rate and supply are back to the start",
            "rate "
                + sim.model().netRatePerSol(Ids.PRESSURE)
                + " (was "
                + r0
                + ") supply="
                + sim.power().supplyPerSol()
                + " capacity="
                + sim.power().capacity(),
            Math.abs(sim.model().netRatePerSol(Ids.PRESSURE) - r0) < TOL
                && sim.power().capacity() == 0.0);
    finish(h, ok, "outgasserNeedsPowerFromRealBlocks");
  }

  /**
   * The water reclaimer as a real block: it places, registers with the planet, adds its 1.0 unit
   * draw from data, changes no Index row, and the Monitor's Power row lists it with the grid state.
   */
  @GameTest(template = "empty", batch = "mars_reclaimer", timeoutTicks = 100)
  public static void waterReclaimerPlacesAndDrawsPower(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    PlanetData data = PlanetManager.resetForSelfTest(level);
    var sim = data.sim();
    h.setBlock(new BlockPos(0, 1, 0), MarsMachines.WATER_RECLAIMER.get());
    boolean ok =
        SelfTest.check(
            "reclaimer.places_and_draws",
            "a placed Water Reclaimer registers, draws 1.0 unit from data, and adds 0 kPa/sol",
            "count="
                + sim.machineCount("mars:water_reclaimer")
                + " demand="
                + sim.power().demandPerSol()
                + " rate="
                + sim.model().netRatePerSol(Ids.PRESSURE),
            sim.machineCount("mars:water_reclaimer") == 1
                && Math.abs(sim.power().demandPerSol() - 1.0) < TOL
                && Math.abs(sim.model().netRatePerSol(Ids.PRESSURE)) < TOL);
    var view = MonitorSender.viewFor(level);
    var power =
        view.rows().stream()
            .filter(r -> r.labelKey().equals("monitor.row.power"))
            .findFirst()
            .orElse(null);
    String reason =
        power == null || power.causes().isEmpty() ? "none" : power.causes().get(0).reasonKey();
    ok &=
        SelfTest.check(
            "reclaimer.monitor_unpowered",
            "with no panel the Monitor lists the reclaimer as needing power",
            "reason=" + reason,
            "monitor.cause.needs_power".equals(reason));
    h.setBlock(new BlockPos(4, 1, 0), MarsMachines.SOLAR_PANEL.get());
    var power2 =
        MonitorSender.viewFor(level).rows().stream()
            .filter(r -> r.labelKey().equals("monitor.row.power"))
            .findFirst()
            .orElse(null);
    String reason2 =
        power2 == null || power2.causes().isEmpty() ? "none" : power2.causes().get(0).reasonKey();
    ok &=
        SelfTest.check(
            "reclaimer.monitor_powered",
            "with a clean panel the Monitor lists the reclaimer as running",
            "reason=" + reason2,
            "monitor.cause.running".equals(reason2));
    ok &= phaseTwoMachinesAreGatedLoads(h);
    finish(h, ok, "waterReclaimerPlacesAndDrawsPower");
  }

  /**
   * (Run from the reclaimer test, which owns the shared-planet slot: tests that reset the planet
   * must not overlap.) The atmospheric processor and the super-greenhouse emitter: locked for a
   * survival player until "Phase 2 begins" latches, then placeable; once placed each registers,
   * draws 3 units from data and adds its balance-sheet rate only while powered.
   */
  private static boolean phaseTwoMachinesAreGatedLoads(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    PlanetData data = PlanetManager.resetForSelfTest(level);
    var sim = data.sim();
    FakePlayer player =
        FakePlayerFactory.get(
            level,
            new GameProfile(UUID.fromString("6d617273-0000-4000-8000-00000000000a"), "[Phase2]"));
    player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
    boolean lockedBefore =
        !PlanetManager.placementAllowed(level, player, "mars:atmospheric_processor")
            && !PlanetManager.placementAllowed(level, player, "mars:super_greenhouse_emitter");
    sim.gates().latch("mars:phase_2_begins", mars.gates.GateTracker.Cause.ADMIN, 0);
    boolean openAfter =
        PlanetManager.placementAllowed(level, player, "mars:atmospheric_processor")
            && PlanetManager.placementAllowed(level, player, "mars:super_greenhouse_emitter");
    boolean ok =
        SelfTest.check(
            "phase2.machines_gated",
            "processor and emitter are refused to survival players before Phase 2 begins and"
                + " allowed after",
            "lockedBefore=" + lockedBefore + " openAfter=" + openAfter,
            lockedBefore && openAfter);
    h.setBlock(new BlockPos(0, 1, 0), MarsMachines.ATMOSPHERIC_PROCESSOR.get());
    h.setBlock(new BlockPos(2, 1, 0), MarsMachines.SUPER_GREENHOUSE_EMITTER.get());
    ok &=
        SelfTest.check(
            "phase2.machines_place_and_draw",
            "both register, draw 3 units each from data, and add nothing while there is no power",
            "p="
                + sim.machineCount("mars:atmospheric_processor")
                + " e="
                + sim.machineCount("mars:super_greenhouse_emitter")
                + " demand="
                + sim.power().demandPerSol()
                + " rate="
                + sim.model().netRatePerSol(Ids.PRESSURE),
            sim.machineCount("mars:atmospheric_processor") == 1
                && sim.machineCount("mars:super_greenhouse_emitter") == 1
                && Math.abs(sim.power().demandPerSol() - 6.0) < TOL
                && Math.abs(sim.model().netRatePerSol(Ids.PRESSURE)) < TOL
                && Math.abs(sim.model().netRatePerSol(Ids.TEMPERATURE)) < TOL);
    power(data, 2);
    sim.model().advanceTicks(100); // one step so the grid share reaches the machines
    ok &=
        SelfTest.check(
            "phase2.machines_contribute_powered",
            "with power each adds its data rate: processor +0.15 kPa/sol, emitter +0.275 C/sol",
            "kPa/sol="
                + sim.model().netRatePerSol(Ids.PRESSURE)
                + " C/sol="
                + sim.model().netRatePerSol(Ids.TEMPERATURE),
            Math.abs(sim.model().netRatePerSol(Ids.PRESSURE) - 0.15) < TOL
                && Math.abs(sim.model().netRatePerSol(Ids.TEMPERATURE) - 0.275) < TOL);
    unpower(data, 2);
    sim.model().set(Ids.TEMPERATURE, 5.0);
    double leak = sim.model().lossRatePerSol(Ids.TEMPERATURE);
    sim.model().set(Ids.TEMPERATURE, -60.0);
    ok &=
        SelfTest.check(
            "phase2.temperature_loss_from_data",
            "the loaded temperature file leaks 0.4 percent of the distance above -60 C per sol:"
                + " -0.26 C/sol at 5 C",
            "leak=" + leak,
            Math.abs(leak + 0.26) < 1e-9);
    return ok;
  }

  /**
   * Slice 5 with real blocks: two Regolith Ovens and a panel on the grid, the frost sink acting on
   * real ticks, the Monitor's frost line and "Levelling off" note surviving the wire, and the
   * reservoir surviving an NBT save and load.
   */
  @GameTest(template = "empty", batch = "mars_frost", timeoutTicks = 600)
  public static void ovensAndPolarFrostFromRealBlocks(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    PlanetData data = PlanetManager.resetForSelfTest(level);
    var sim = data.sim();
    h.setBlock(new BlockPos(0, 1, 0), MarsMachines.REGOLITH_OVEN.get());
    h.setBlock(new BlockPos(2, 1, 0), MarsMachines.REGOLITH_OVEN.get());
    boolean ok =
        SelfTest.check(
            "frost.ovens_registered_unpowered",
            "two placed Ovens register and, with no panel, add 0 kPa/sol and draw 2 units",
            "ovens="
                + sim.machineCount("mars:regolith_oven")
                + " rate="
                + sim.model().netRatePerSol(Ids.PRESSURE)
                + " demand="
                + sim.power().demandPerSol(),
            sim.machineCount("mars:regolith_oven") == 2
                && Math.abs(sim.model().netRatePerSol(Ids.PRESSURE)) < TOL
                && Math.abs(sim.power().demandPerSol() - 2.0) < TOL);
    h.setBlock(new BlockPos(4, 1, 0), MarsMachines.SOLAR_PANEL.get());
    ok &=
        SelfTest.check(
            "frost.ovens_powered",
            "a real clean panel powers both Ovens: +0.02 kPa/sol, 3 units spare",
            "rate="
                + sim.model().netRatePerSol(Ids.PRESSURE)
                + " supply="
                + sim.power().supplyPerSol(),
            Math.abs(sim.model().netRatePerSol(Ids.PRESSURE) - 0.02) < TOL
                && Math.abs(sim.power().supplyPerSol() - 5.0) < TOL);
    sim.model().set(Ids.PRESSURE, 3.0);
    long t0 = sim.model().simTicks();
    h.runAfterDelay(
        230,
        () -> {
          long dTicks = sim.model().simTicks() - t0;
          double p = sim.model().snapshot().get(Ids.PRESSURE);
          // Over dTicks the Ovens add 0.02/sol and the frost takes 2 % of (P - 0.6) per sol.
          double dSols = dTicks / 24_000.0;
          double upper = 3.0 + 0.02 * dSols; // no frost
          double lower = 3.0 + 0.02 * dSols - 0.02 * 2.4 * dSols - 1e-6; // frost at the start P
          boolean ok2 =
              SelfTest.check(
                  "frost.sink_runs_on_real_ticks",
                  "at 3.0 kPa and -60 C the pressure falls: frost takes about 0.048 kPa/sol, the"
                      + " Ovens add 0.02",
                  "p=" + p + " after " + dTicks + " ticks (stored " + sim.frostStoredKpa() + ")",
                  dTicks >= 200
                      && p < 3.0
                      && p > lower
                      && p < upper
                      && sim.frostStoredKpa() > 0
                      && sim.frostRatePerSol() < 0);
          var view = MonitorSender.viewFor(level);
          var pressureRow =
              view.rows().stream()
                  .filter(r -> r.labelKey().equals("monitor.row.pressure"))
                  .findFirst()
                  .orElseThrow();
          var frostLine =
              pressureRow.causes().stream()
                  .filter(MonitorView.CauseLine::isPlanetSide)
                  .findFirst()
                  .orElse(null);
          ok2 &=
              SelfTest.check(
                  "frost.monitor_line",
                  "the Monitor lists polar frost as a negative cause with a down direction",
                  "line=" + frostLine + " trend=" + pressureRow.trend(),
                  frostLine != null
                      && frostLine.direction() < 0
                      && frostLine.rate().startsWith("\u2212")
                      && pressureRow.trend() == MonitorView.Trend.FALLING);
          RegistryFriendlyByteBuf buf =
              new RegistryFriendlyByteBuf(Unpooled.buffer(), level.registryAccess());
          MonitorPayload.CODEC.encode(buf, new MonitorPayload(view));
          MonitorPayload got = MonitorPayload.CODEC.decode(buf);
          ok2 &=
              SelfTest.check(
                  "frost.payload_round_trip",
                  "the view with the frost line survives the wire unchanged",
                  "same=" + got.view().equals(view),
                  got.view().equals(view));
          sim.model().set(Ids.PRESSURE, 1.55);
          sim.model().advanceSols(0.5);
          var notePayload = MonitorSender.viewFor(level);
          var noteRow =
              notePayload.rows().stream()
                  .filter(r -> r.labelKey().equals("monitor.row.pressure"))
                  .findFirst()
                  .orElseThrow();
          RegistryFriendlyByteBuf buf2 =
              new RegistryFriendlyByteBuf(Unpooled.buffer(), level.registryAccess());
          MonitorPayload.CODEC.encode(buf2, new MonitorPayload(notePayload));
          ok2 &=
              SelfTest.check(
                  "frost.levelling_off_note",
                  "near the 1.6 kPa balance of two Ovens the pressure row carries the Levelling"
                      + " off note, and it survives the wire",
                  "p="
                      + noteRow.value()
                      + " note="
                      + noteRow.noteKey()
                      + " trend="
                      + noteRow.trend(),
                  "monitor.estimate.levelling_off".equals(noteRow.noteKey())
                      && MonitorPayload.CODEC.decode(buf2).view().equals(notePayload));
          CompoundTag tag = data.save(new CompoundTag(), level.registryAccess());
          PlanetData back =
              PlanetData.load(
                  level.dimension().location().toString(),
                  PlanetManager.pace(level),
                  PlanetManager.seed(level),
                  tag,
                  level.registryAccess());
          ok2 &=
              SelfTest.check(
                  "frost.reservoir_nbt_round_trip",
                  "the reservoir (kPa the poles hold) comes back from NBT unchanged, schema 8",
                  "stored="
                      + sim.frostStoredKpa()
                      + " back="
                      + back.sim().frostStoredKpa()
                      + " schema="
                      + tag.getInt("schema"),
                  sim.frostStoredKpa() > 0
                      && Math.abs(sim.frostStoredKpa() - back.sim().frostStoredKpa()) < 1e-12
                      && tag.getInt("schema") == mars.index.sim.PlanetState.CURRENT_SCHEMA
                      && back.sim().toState().equals(sim.toState()));
          h.destroyBlock(new BlockPos(0, 1, 0));
          h.destroyBlock(new BlockPos(2, 1, 0));
          h.destroyBlock(new BlockPos(4, 1, 0));
          ok2 &=
              SelfTest.check(
                  "frost.ovens_cleanup",
                  "breaking the blocks removes the Ovens and the panel",
                  "ovens="
                      + sim.machineCount("mars:regolith_oven")
                      + " panels="
                      + sim.machineCount(PANEL),
                  sim.machineCount("mars:regolith_oven") == 0 && sim.machineCount(PANEL) == 0);
          finish(h, ok2, "ovensAndPolarFrostFromRealBlocks");
        });
  }

  /**
   * The starting Ovens: given to the first player on a planet, once per world. A second player, a
   * second arrival (relog) and an arrival after a save and load all get nothing.
   */
  @GameTest(template = "empty", batch = "mars_grant")
  public static void startingOvensAreGrantedOncePerWorld(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    var server = level.getServer();
    mars.planets.GrantData.resetForSelfTest(server);
    FakePlayer first =
        FakePlayerFactory.get(
            level,
            new GameProfile(UUID.fromString("6d617273-0000-4000-8000-000000000004"), "[GrantOne]"));
    FakePlayer second =
        FakePlayerFactory.get(
            level,
            new GameProfile(UUID.fromString("6d617273-0000-4000-8000-000000000005"), "[GrantTwo]"));
    var oven = MarsMachines.REGOLITH_OVEN.get().asItem();
    boolean g1 = mars.planets.GrantEvents.maybeGrant(first);
    int count1 = first.getInventory().countItem(oven);
    boolean ok =
        SelfTest.check(
            "grant.first_arrival",
            "the first player on a planet gets exactly two Regolith Ovens",
            "granted=" + g1 + " ovens=" + count1,
            g1 && count1 == 2);
    // The lander's supply chest comes with the Ovens: a chest holding 4 copper and 8 redstone.
    int chests = first.getInventory().countItem(net.minecraft.world.item.Items.CHEST);
    int copper = 0;
    int redstone = 0;
    int seeds = 0;
    int[] lander = new int[4];
    for (net.minecraft.world.item.ItemStack st : first.getInventory().items) {
      if (st.is(net.minecraft.world.item.Items.CHEST)) {
        var contents = st.get(net.minecraft.core.component.DataComponents.CONTAINER);
        if (contents != null) {
          for (net.minecraft.world.item.ItemStack in : contents.nonEmptyItems()) {
            if (in.is(net.minecraft.world.item.Items.COPPER_INGOT)) {
              copper += in.getCount();
            } else if (in.is(net.minecraft.world.item.Items.REDSTONE)) {
              redstone += in.getCount();
            } else if (in.is(net.minecraft.world.item.Items.WHEAT_SEEDS)) {
              seeds += in.getCount();
            } else if (in.is(net.minecraft.world.item.Items.CRAFTING_TABLE)) {
              lander[0] += in.getCount();
            } else if (in.is(net.minecraft.world.item.Items.FURNACE)) {
              lander[1] += in.getCount();
            } else if (in.is(net.minecraft.world.item.Items.BUCKET)) {
              lander[2] += in.getCount();
            } else if (in.is(net.minecraft.world.item.Items.COAL)) {
              lander[3] += in.getCount();
            }
          }
        }
      }
    }
    String stock = lander[0] + "/" + lander[1] + "/" + lander[2] + "/" + lander[3];
    ok &=
        SelfTest.check(
            "grant.starter_chest",
            "the first player also gets one chest holding 4 copper ingots, 10 redstone dust, the seed packet and the lander stock (1 table, 2 furnaces, 2 buckets, 16 coal)",
            "chests="
                + chests
                + " copper="
                + copper
                + " redstone="
                + redstone
                + " seeds="
                + seeds
                + " stock="
                + stock,
            chests == 1 && copper == 4 && redstone == 10 && seeds == 6 && stock.equals("1/2/2/16"));
    boolean again = mars.planets.GrantEvents.maybeGrant(first);
    boolean g2 = mars.planets.GrantEvents.maybeGrant(second);
    ok &=
        SelfTest.check(
            "grant.once_per_world",
            "arriving again (relog or death) and a second player get nothing",
            "again="
                + again
                + " second="
                + g2
                + " second ovens="
                + second.getInventory().countItem(oven),
            !again
                && !g2
                && second.getInventory().countItem(oven) == 0
                && second.getInventory().countItem(net.minecraft.world.item.Items.CHEST) == 0
                && first.getInventory().countItem(oven) == 2);
    // Dying: the player loses the items, the world flag stays set, nothing is handed out again.
    first.getInventory().clearContent();
    boolean afterDeath = mars.planets.GrantEvents.maybeGrant(first);
    ok &=
        SelfTest.check(
            "grant.death_does_not_repeat",
            "after losing the Ovens the grant is not given again",
            "granted=" + afterDeath + " ovens=" + first.getInventory().countItem(oven),
            !afterDeath && first.getInventory().countItem(oven) == 0);
    // The flag survives a save and load of the world's grant data.
    CompoundTag tag =
        mars.planets.GrantData.get(server).save(new CompoundTag(), level.registryAccess());
    ok &=
        SelfTest.check(
            "grant.flag_saved",
            "the saved grant data says granted=true",
            "nbt=" + tag,
            tag.getBoolean("granted"));
    mars.planets.GrantData.resetForSelfTest(server);
    finish(h, ok, "startingOvensAreGrantedOncePerWorld");
  }

  /**
   * Slice 9: {@code /mars pace} switches the world between standard and classroom. The pace file is
   * loaded by the reload listener; the command (run as an operator) changes the pace, the group
   * size is validated, the creative gate bypass goes off, classroom guidance rules see classroom
   * mode, the thresholds do not move, the choice is saved, and the planet's numbers survive the
   * switch.
   */
  @GameTest(template = "empty", batch = "mars_pace")
  public static void paceCommandSwitchesClassroomMode(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    var server = level.getServer();
    PlanetData data = PlanetManager.resetForSelfTest(level);
    boolean ok = true;
    try {
      var cfg = IndexDefinitions.require().pace();
      ok &=
          SelfTest.check(
              "pace.file_loaded",
              "pace.json read by the reload listener: standard x1, classroom x4",
              "standard=" + cfg.standard() + " classroom=" + cfg.classroom(),
              cfg.standard().rateMultiplier() == 1.0 && cfg.classroom().rateMultiplier() == 4.0);
      var before = PlanetManager.pace(level);
      ok &=
          SelfTest.check(
              "pace.default_standard",
              "a world that never ran /mars pace is standard with the creative bypass on",
              "pace=" + before,
              !before.classroom()
                  && before.creativeGateBypass()
                  && !mars.planets.LearningService.classroom(level));
      data.sim().model().advanceSols(1.5);
      var valuesBefore = data.sim().toState().values();
      var source = server.createCommandSourceStack().withLevel(level);
      // Classroom pace is switched off by default (owner decision 2026-11-28): the command refuses,
      // takes no checkpoint and changes nothing. The rest of this test uses setPace directly, which
      // is the code that comes back when classroom_enabled is set to true.
      int cpOff =
          mars.planets.CheckpointData.get(server)
              .of(level.dimension().location().toString())
              .list()
              .size();
      server.getCommands().performPrefixedCommand(source, "mars pace classroom 3");
      ok &=
          SelfTest.check(
              "pace.classroom_off",
              "/mars pace classroom is refused while classroom_enabled is false: still standard, no"
                  + " checkpoint",
              "cfgEnabled=" + cfg.classroomOffered() + " pace=" + PlanetManager.pace(level),
              !cfg.classroomOffered()
                  && !PlanetManager.pace(level).classroom()
                  && mars.planets.CheckpointData.get(server)
                          .of(level.dimension().location().toString())
                          .list()
                          .size()
                      == cpOff);
      PlanetManager.setPace(server, mars.index.sim.PaceConfig.Mode.CLASSROOM, 3);
      var room = PlanetManager.pace(level);
      var saved =
          mars.planets.CheckpointData.get(server).of(level.dimension().location().toString());
      ok &=
          SelfTest.check(
              "pace.auto_checkpoint",
              "changing the pace first takes a before_pace_<time> checkpoint of the planet",
              "list=" + saved.list().stream().map(e -> e.name()).toList(),
              saved.list().stream().anyMatch(e -> e.name().startsWith("before_pace_")));
      PlanetData after = PlanetManager.data(level);
      ok &=
          SelfTest.check(
              "pace.command_classroom",
              "/mars pace classroom 3 sets classroom, rates x4, group 3, creative bypass off",
              "pace=" + room,
              room.classroom()
                  && room.rateMultiplier() == 4.0
                  && room.groupSize() == 3
                  && !room.creativeGateBypass()
                  && after.sim().pace().equals(room));
      ok &=
          SelfTest.check(
              "pace.planet_kept",
              "switching the pace keeps the planet's numbers",
              "before="
                  + valuesBefore.get("mars:pressure")
                  + " after="
                  + after.sim().toState().values().get("mars:pressure"),
              valuesBefore.equals(after.sim().toState().values()));
      FakePlayer player =
          FakePlayerFactory.get(
              level,
              new GameProfile(
                  UUID.fromString("6d617273-0000-4000-8000-000000000009"), "[PaceTest]"));
      player.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
      boolean creativeRoom =
          PlanetManager.placementAllowed(level, player, "mars:regolith_outgasser");
      ok &=
          SelfTest.check(
              "pace.classroom_bypass_off",
              "in classroom a creative player is refused a gated machine",
              "allowed=" + creativeRoom,
              !creativeRoom);
      ok &=
          SelfTest.check(
              "pace.guidance_classroom",
              "LearningService sees classroom mode (teacher-only guidance rules apply)",
              "classroom=" + mars.planets.LearningService.classroom(level),
              mars.planets.LearningService.classroom(level));
      // The saved choice reads back.
      CompoundTag tag =
          mars.planets.PaceData.get(server).save(new CompoundTag(), level.registryAccess());
      var back = mars.planets.PaceData.load(tag, level.registryAccess());
      ok &=
          SelfTest.check(
              "pace.saved",
              "the pace choice survives an NBT save and load",
              "nbt=" + tag,
              back.pace(cfg).equals(room));
      // A group size outside 1 to 5 is refused and changes nothing.
      boolean refused = false;
      try {
        PlanetManager.setPace(server, mars.index.sim.PaceConfig.Mode.CLASSROOM, 9);
      } catch (IllegalArgumentException e) {
        refused = true;
      }
      ok &=
          SelfTest.check(
              "pace.group_range",
              "group size 9 is refused and the pace is unchanged",
              "refused=" + refused,
              refused && PlanetManager.pace(level).equals(room));
      // Classroom needs 3 to 5: the command refuses 1 and 2, changes nothing, takes no checkpoint.
      String planetId = level.dimension().location().toString();
      int cpBefore = mars.planets.CheckpointData.get(server).of(planetId).list().size();
      refused = false;
      try {
        PlanetManager.setPace(server, mars.index.sim.PaceConfig.Mode.CLASSROOM, 2);
      } catch (IllegalArgumentException e) {
        refused = e.getMessage().contains("3 to 5");
      }
      server.getCommands().performPrefixedCommand(source, "mars pace classroom 1");
      ok &=
          SelfTest.check(
              "pace.classroom_group_range",
              "classroom group size 1 or 2 is refused with a clear message, nothing changes, no"
                  + " checkpoint",
              "refused=" + refused,
              refused
                  && PlanetManager.pace(level).equals(room)
                  && mars.planets.CheckpointData.get(server).of(planetId).list().size()
                      == cpBefore);
      server.getCommands().performPrefixedCommand(source, "mars pace standard");
      var std = PlanetManager.pace(level);
      player.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
      ok &=
          SelfTest.check(
              "pace.command_standard",
              "/mars pace standard returns to standard, creative bypass on",
              "pace=" + std,
              !std.classroom()
                  && std.rateMultiplier() == 1.0
                  && PlanetManager.placementAllowed(level, player, "mars:regolith_outgasser"));
    } finally {
      PlanetManager.setPace(server, mars.index.sim.PaceConfig.Mode.STANDARD, null);
    }
    finish(h, ok, "paceCommandSwitchesClassroomMode");
  }

  /**
   * Slice 4 with real blocks and the real reload path: the gate files are loaded; a survival player
   * cannot place the Regolith Outgasser before "Dome stable"; a creative player can (admin route);
   * after the gate latches (real power for 3 sols) a survival player can; the gate stays latched
   * when the power is removed; the latched state survives an NBT save and load.
   */
  @GameTest(template = "empty", batch = "mars_gate")
  public static void domeStableUnlocksTheOutgasser(GameTestHelper h) {
    ServerLevel level = h.getLevel();
    PlanetData data = PlanetManager.resetForSelfTest(level); // gates cannot be un-latched
    var sim = data.sim();
    // This test is about the gate mechanics (hold, latch, unlock), not life support: run it on the
    // legacy stand-in. The real four-state condition is tested in LifeSupportGameTests.
    sim.useLegacyLifeSupport();
    var defs = IndexDefinitions.require().gates();
    boolean ok =
        SelfTest.check(
            "gate.files_loaded",
            "seven gate files read by the reload listener: dome_stable, phase_2_begins, thaw, hydrosphere,"
                + " phase_3_begins, breathable and equilibrium",
            "gates=" + defs.stream().map(mars.gates.GateDef::id).toList(),
            defs.size() == 7 && !sim.gates().isLatched("mars:dome_stable"));
    FakePlayer player =
        FakePlayerFactory.get(
            level,
            new GameProfile(UUID.fromString("6d617273-0000-4000-8000-000000000003"), "[GateTest]"));
    java.util.function.Supplier<Boolean> canPlace =
        () -> {
          var ctx =
              new net.minecraft.world.item.context.BlockPlaceContext(
                  player,
                  net.minecraft.world.InteractionHand.MAIN_HAND,
                  new net.minecraft.world.item.ItemStack(MarsMachines.REGOLITH_OUTGASSER.get()),
                  new BlockHitResult(
                      Vec3.atCenterOf(h.absolutePos(new BlockPos(0, 0, 0))),
                      net.minecraft.core.Direction.UP,
                      h.absolutePos(new BlockPos(0, 0, 0)),
                      false));
          return MarsMachines.REGOLITH_OUTGASSER.get().getStateForPlacement(ctx) != null;
        };
    boolean before = canPlace.get();
    ok &=
        SelfTest.check(
            "gate.survival_refused_before",
            "a survival player cannot place the Outgasser before Dome stable",
            "canPlace=" + before + " creative=" + player.isCreative(),
            !before && !player.isCreative());
    player.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
    var bypass = mars.MarsServerConfig.CREATIVE_GATE_BYPASS;
    boolean configured = bypass.get();
    boolean creative;
    boolean creativeWithBypassOff;
    try {
      bypass.set(true);
      creative = canPlace.get();
      bypass.set(false);
      creativeWithBypassOff = canPlace.get();
    } finally {
      bypass.set(configured);
    }
    player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
    ok &=
        SelfTest.check(
            "gate.classroom_creative_refused",
            "with creativeGateBypass off, Creative placement still requires Dome stable",
            "canPlace=" + creativeWithBypassOff,
            !creativeWithBypassOff);
    ok &=
        SelfTest.check(
            "gate.creative_route",
            "a creative player can place it (admin route)",
            "canPlace=" + creative,
            creative);
    power(data, 1);
    sim.model().advanceSols(3.2);
    boolean after = canPlace.get();
    ok &=
        SelfTest.check(
            "gate.unlocked_after_three_sols",
            "after 3 sols of life support the gate has latched and a survival player can place it",
            "latched=" + sim.gates().isLatched("mars:dome_stable") + " canPlace=" + after,
            after && sim.gates().isLatched("mars:dome_stable"));
    unpower(data, 1);
    sim.model().advanceSols(5);
    ok &=
        SelfTest.check(
            "gate.stays_latched",
            "the gate stays latched after power is removed (gates lock in)",
            "latched=" + sim.gates().isLatched("mars:dome_stable"),
            sim.gates().isLatched("mars:dome_stable"));
    PlanetData back =
        PlanetData.load(
            level.dimension().location().toString(),
            PlanetManager.pace(level),
            PlanetManager.seed(level),
            data.save(new CompoundTag(), level.registryAccess()),
            level.registryAccess());
    ok &=
        SelfTest.check(
            "gate.nbt_round_trip",
            "latched gate and cause survive an NBT save and load",
            "latched=" + back.sim().gates().isLatched("mars:dome_stable"),
            back.sim().gates().isLatched("mars:dome_stable")
                && back.sim().gates().state("mars:dome_stable").cause()
                    == mars.gates.GateTracker.Cause.REACHED);
    data.sim().model().set(Ids.PRESSURE, 0.6);
    finish(h, ok, "domeStableUnlocksTheOutgasser");
  }
}
