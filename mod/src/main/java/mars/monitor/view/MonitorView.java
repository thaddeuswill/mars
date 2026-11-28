package mars.monitor.view;

import java.util.ArrayList;
import java.util.List;
import mars.core.Ids;
import mars.core.ParameterId;
import mars.index.sim.PlanetSim;
import mars.index.sim.PlanetaryIndexModel;
import mars.power.PowerGrid;

/**
 * What the Planetary Monitor shows, as plain data built on the server from the real Index
 * (ARCHITECTURE.md 2.9, ui-specs §2 for Phase 1: pressure, temperature, and the water line). The
 * client only draws it and holds no planet state. Labels are language keys; numbers are already
 * formatted here by {@link Fmt}, so every reader of the log or screen sees the same text.
 */
public record MonitorView(double sols, List<Row> rows, History history) {

  /** A view with no pressure history (new planet, or a test that does not need one). */
  public MonitorView(double sols, List<Row> rows) {
    this(sols, rows, History.EMPTY);
  }

  /** At most this many plot points are sent; the plot is about 200 px wide. */
  public static final int MAX_PLOT_POINTS = 60;

  /** One plot point: sol and pressure. */
  public record Point(double sol, double value) {}

  /**
   * A plot marker: a vertical line at {@code sol} with a label. The label is {@code labelKey}
   * formatted with the translation of {@code argKey} when that is not null.
   */
  public record Marker(double sol, String labelKey, String argKey) {}

  /** The pressure plot: points in time order, markers, and the unit for the axis label. */
  public record History(List<Point> points, List<Marker> markers, String unit, GoalLine goalLine) {
    public static final History EMPTY = new History(List.of(), List.of(), "kPa", null);

    /** History without a goal line. */
    public History(List<Point> points, List<Marker> markers, String unit) {
      this(points, markers, unit, null);
    }

    /** True when there are at least two points and they span a sol or more (else it says so). */
    public boolean drawable() {
      return points.size() >= 2 && points.get(points.size() - 1).sol() >= points.get(0).sol() + 1.0;
    }
  }

  /** A trend in one value's direction; steady below {@link #EPSILON} per sol. */
  public enum Trend {
    RISING("monitor.trend.rising"),
    STEADY("monitor.trend.steady"),
    FALLING("monitor.trend.falling");

    private final String key;

    Trend(String key) {
      this.key = key;
    }

    public String key() {
      return key;
    }
  }

  /** How a row's state is coloured (always paired with a word or a shape, never colour alone). */
  public enum Tone {
    NORMAL,
    GOOD,
    SHORT,
    NONE,
    /** The starved-machine alert only (its own colour and shape on the screen). */
    ALERT
  }

  /** Label key of the starved-machine alert row (the only row with {@link Tone#ALERT}). */
  public static final String ALERT_ROW = "monitor.row.alert";

  /** True for the starved-machine alert row. */
  public static boolean isAlert(Row row) {
    return ALERT_ROW.equals(row.labelKey());
  }

  /**
   * The alert's sentence key for the machine lines it carries: one type of one machine, one type of
   * several, or several types ("3 machines starved", so the line never grows).
   */
  public static String alertKey(List<CauseLine> starved) {
    if (starved.size() == 1) {
      return starved.get(0).count() > 1
          ? "monitor.alert.starved.many"
          : "monitor.alert.starved.one";
    }
    return "monitor.alert.starved.mixed";
  }

  /** Total machines across the alert's lines. */
  public static int alertTotal(List<CauseLine> starved) {
    return starved.stream().mapToInt(CauseLine::count).sum();
  }

  /**
   * One Monitor row. {@code valueKey} replaces {@code value} when the number has no meaning (the
   * boiling point below the triple point). {@code trend} and {@code trendRate} may be null. {@code
   * emphasis} marks the one goal or problem row that is drawn large. {@code side} is a
   * right-aligned text on the value line (goal progress). The detail line is {@code detailKey} with
   * {@code detailArgs} on the left and {@code detailRightKey} (formatted with {@code detailRight})
   * and a battery-style bar ({@code bar} 0..1, or -1 for none) on the right.
   */
  public record Row(
      String labelKey,
      String value,
      String valueKey,
      Trend trend,
      String trendRate,
      List<CauseLine> causes,
      Tone tone,
      boolean emphasis,
      String side,
      String detailKey,
      List<String> detailArgs,
      String detailRightKey,
      String detailRight,
      double bar,
      String noteKey,
      Goal goal) {

    /** Without a note or goal bar. */
    public Row(
        String labelKey,
        String value,
        String valueKey,
        Trend trend,
        String trendRate,
        List<CauseLine> causes,
        Tone tone,
        boolean emphasis,
        String side,
        String detailKey,
        List<String> detailArgs,
        String detailRightKey,
        String detailRight,
        double bar) {
      this(
          labelKey,
          value,
          valueKey,
          trend,
          trendRate,
          causes,
          tone,
          emphasis,
          side,
          detailKey,
          detailArgs,
          detailRightKey,
          detailRight,
          bar,
          null,
          null);
    }

    /** Without a goal bar. */
    public Row(
        String labelKey,
        String value,
        String valueKey,
        Trend trend,
        String trendRate,
        List<CauseLine> causes,
        Tone tone,
        boolean emphasis,
        String side,
        String detailKey,
        List<String> detailArgs,
        String detailRightKey,
        String detailRight,
        double bar,
        String noteKey) {
      this(
          labelKey,
          value,
          valueKey,
          trend,
          trendRate,
          causes,
          tone,
          emphasis,
          side,
          detailKey,
          detailArgs,
          detailRightKey,
          detailRight,
          bar,
          noteKey,
          null);
    }

    public Row(
        String labelKey,
        String value,
        String valueKey,
        Trend trend,
        String trendRate,
        List<CauseLine> causes) {
      this(
          labelKey,
          value,
          valueKey,
          trend,
          trendRate,
          causes,
          Tone.NORMAL,
          false,
          null,
          null,
          List.of(),
          null,
          null,
          -1);
    }

    public Row with(Tone tone, boolean emphasis) {
      return new Row(
          labelKey,
          value,
          valueKey,
          trend,
          trendRate,
          causes,
          tone,
          emphasis,
          side,
          detailKey,
          detailArgs,
          detailRightKey,
          detailRight,
          bar,
          noteKey,
          goal);
    }

    /** The same row with one detail line under its main line (no arguments). */
    public Row withDetail(String detailKey) {
      return new Row(
          labelKey,
          value,
          valueKey,
          trend,
          trendRate,
          causes,
          tone,
          emphasis,
          side,
          detailKey,
          List.of(),
          detailRightKey,
          detailRight,
          bar,
          noteKey,
          goal);
    }

    /** The same row without its detail line. */
    public Row withoutDetail() {
      return withDetail(null);
    }

    /** The same row with another list of cause lines. */
    public Row withCauses(List<CauseLine> newCauses) {
      return new Row(
          labelKey,
          value,
          valueKey,
          trend,
          trendRate,
          newCauses,
          tone,
          emphasis,
          side,
          detailKey,
          detailArgs,
          detailRightKey,
          detailRight,
          bar,
          noteKey,
          goal);
    }

    /** The same row with another goal bar (null for none). */
    public Row withGoal(Goal newGoal) {
      return new Row(
          labelKey,
          value,
          valueKey,
          trend,
          trendRate,
          causes,
          tone,
          emphasis,
          side,
          detailKey,
          detailArgs,
          detailRightKey,
          detailRight,
          bar,
          noteKey,
          newGoal);
    }

    /** The same row with a wrapped note under its lines (two lines on the panel). */
    public Row withNote(String noteKey) {
      return new Row(
          labelKey,
          value,
          valueKey,
          trend,
          trendRate,
          causes,
          tone,
          emphasis,
          side,
          detailKey,
          detailArgs,
          detailRightKey,
          detailRight,
          bar,
          noteKey,
          goal);
    }
  }

  /**
   * The next-gate bar under the goal line: {@code fraction} 0..1 (log scale for pressure, see
   * {@link GoalProgress}), its {@code percent} text, and the optional time estimate: {@code etaKey}
   * is a language key formatted with {@code etaArg} ("~%s sols at this rate"), or null for none.
   */
  public record Goal(double fraction, String percent, String etaKey, String etaArg) {}

  /**
   * "Regolith Outgasser ×2: +0.20 kPa/sol". {@code sourceKey} is a language key. {@code reasonKey}
   * (nullable) is a plain-words reason the screen shows instead of the rate ("needs power").
   */
  public record CauseLine(
      String sourceKey, int count, String rate, String reasonKey, int direction) {
    public CauseLine(String sourceKey, int count, String rate, String reasonKey) {
      this(sourceKey, count, rate, reasonKey, 0);
    }

    public CauseLine(String sourceKey, int count, String rate) {
      this(sourceKey, count, rate, null, 0);
    }

    /** {@link #direction} value for the storm line: drawn with a cloud shape. */
    public static final int CLOUD = 2;

    /**
     * A planet-side line (the polar frost): {@code sourceKey} is a sentence with the rate in it,
     * drawn with a shape (down for a loss, up for a gain) and a sign, never colour alone.
     */
    public boolean isPlanetSide() {
      return direction != 0;
    }
  }

  /** Below this net rate (kPa per sol) a pressure reads steady: it rounds to 0.00 on screen. */
  public static final double PRESSURE_STEADY = 0.005;

  public static final double EPSILON = 1e-9;

  /** The storm lines (f1-storm-spec.md 3.1): the expected-storm line, the active line, the cut. */
  public static final String STORM_EXPECTED = "monitor.storm.expected";

  public static final String STORM_ACTIVE = "monitor.storm.active";
  public static final String STORM_CUT = "monitor.power.cause.storm";

  /**
   * Time left in plain words, to the nearest half sol, with its "about": "about half a sol", "about
   * 1 sol", "about 1.5 sols", "under half a sol".
   */
  public static String etaWords(double sols) {
    double half = Math.round(sols * 2) / 2.0;
    if (half <= 0) {
      return "under half a sol";
    }
    if (half == 0.5) {
      return "about half a sol";
    }
    if (half == 1.0) {
      return "about 1 sol";
    }
    return "about "
        + (half == Math.rint(half) ? Long.toString((long) half) : Double.toString(half))
        + " sols";
  }

  /** The Power row's panel-dust cause line (f1-storm-spec.md 3.1). */
  public static final String DUST_LINE = "monitor.power.cause.dust";

  /** True when some row has a cause line with this source key. */
  public boolean hasCause(String sourceKey) {
    return rows.stream()
        .anyMatch(r -> r.causes().stream().anyMatch(c -> c.sourceKey().equals(sourceKey)));
  }

  /**
   * The view without one cause line (the server uses it to hold the dust line for a player whose
   * Landing is not over yet, f1-storm-spec.md 3).
   */
  public MonitorView withoutCause(String sourceKey) {
    List<Row> out = new ArrayList<>();
    for (Row r : rows) {
      out.add(
          r.causes().stream().anyMatch(c -> c.sourceKey().equals(sourceKey))
              ? r.withCauses(
                  r.causes().stream().filter(c -> !c.sourceKey().equals(sourceKey)).toList())
              : r);
    }
    return new MonitorView(sols, List.copyOf(out), history);
  }

  /** The Outside air line that gives way first on a full panel. */
  public static final String OUTSIDE_AIR = "monitor.pressure.outside_air";

  /** The same text, kept when the panel is full (the plot gives way instead): Landing step 3. */
  public static final String OUTSIDE_AIR_PINNED = "monitor.pressure.outside_air.pinned";

  /**
   * The view with the Outside air line pinned: shown even when the plot has to go. The server uses
   * it for a player whose Landing step 3 ("Find the Outside air line") is still open.
   */
  public MonitorView withPinnedOutsideAir() {
    List<Row> out = new ArrayList<>();
    for (Row r : rows) {
      out.add(OUTSIDE_AIR.equals(r.detailKey()) ? r.withDetail(OUTSIDE_AIR_PINNED) : r);
    }
    return new MonitorView(sols, List.copyOf(out), history);
  }

  /**
   * A copy without the estimate lines this player may not see (CR-T8): a row note or a goal's time
   * estimate whose language key {@code visible} rejects is removed, not blanked, and nothing says a
   * line is missing. Returns this view unchanged when nothing is removed. Cost: one pass over the
   * rows.
   */
  public MonitorView hidingLines(java.util.function.Predicate<String> visible) {
    List<Row> out = new ArrayList<>(rows.size());
    boolean changed = false;
    for (Row r : rows) {
      Row n = r;
      if (n.noteKey() != null && !visible.test(n.noteKey())) {
        n = n.withNote(null);
      }
      if (n.detailKey() != null && !visible.test(n.detailKey())) {
        n = n.withoutDetail();
      }
      if (n.causes().stream().anyMatch(c -> !causeVisible(c, visible))) {
        n = n.withCauses(n.causes().stream().filter(c -> causeVisible(c, visible)).toList());
      }
      if (n.goal() != null && n.goal().etaKey() != null && !visible.test(n.goal().etaKey())) {
        Goal g = n.goal();
        n = n.withGoal(new Goal(g.fraction(), g.percent(), null, null));
      }
      changed |= n != r;
      out.add(n);
    }
    return changed ? new MonitorView(sols, List.copyOf(out), history) : this;
  }

  private static boolean causeVisible(CauseLine c, java.util.function.Predicate<String> visible) {
    return visible.test(c.sourceKey()) && (c.reasonKey() == null || visible.test(c.reasonKey()));
  }

  public static MonitorView of(PlanetSim sim) {
    PlanetaryIndexModel model = sim.model();
    var snap = model.snapshot();
    List<Row> rows = new ArrayList<>();

    ParameterId pressure = Ids.PRESSURE;
    double p = snap.get(pressure);
    double sources = model.netRatePerSol(pressure);
    double frostRate = sim.frostRatePerSol();
    double net = sources + frostRate;
    List<CauseLine> causes = machineCauses(sim, pressure, "kPa");
    // The polar frost is a cause line like any machine, but it is the planet pushing back: a sign
    // and a shape, no warning colour. Hidden while its rate rounds to 0.00 (at the baseline, and
    // until about 0.85 kPa).
    if (Math.round(Math.abs(frostRate) * 100) != 0) {
      boolean gives = frostRate > 0;
      causes.add(
          new CauseLine(
              gives ? "monitor.cause.polar_frost_release" : "monitor.cause.polar_frost",
              0,
              Fmt.signed(frostRate, 2) + "\u00a0kPa",
              null,
              gives ? 1 : -1));
    }
    boolean levelling =
        frostRate < 0 && sources > 0 && Math.abs(net) < PRESSURE_STEADY && pressureGoalOpen(sim);
    Row pressureRow =
        new Row(
                "monitor.row.pressure",
                Fmt.withUnit(p, p < 10 ? 2 : 1, "kPa"),
                null,
                Math.abs(net) < PRESSURE_STEADY ? Trend.STEADY : trend(net),
                rate(net, "kPa"),
                causes)
            .with(Tone.NORMAL, true);
    // "Levelling off": the sink balances the sources and the pressure goal is still ahead.
    pressureRow = levelling ? pressureRow.withNote("monitor.estimate.levelling_off") : pressureRow;
    // Outside air (landing-spec T4): what the planet's air is made of, static in Phase 1. It is
    // the pressure row's own second line (9 GUI px), so no row is added to a busy panel.
    if (!sim.gates().isLatched("mars:phase_2_begins")) {
      pressureRow = pressureRow.withDetail(OUTSIDE_AIR);
    }
    rows.add(pressureRow);

    double t = snap.get(Ids.TEMPERATURE);
    double warmSources = model.netRatePerSol(Ids.TEMPERATURE);
    double leak = model.lossRatePerSol(Ids.TEMPERATURE);
    double tempNet = warmSources + leak;
    List<CauseLine> tempCauses = machineCauses(sim, Ids.TEMPERATURE, "°C");
    // "Warming fades without emitters": shown only when the leak is the larger effect (the planet
    // is cooling) and its rate does not round to 0.00.
    if (-leak > warmSources && Math.round(Math.abs(leak) * 100) != 0) {
      tempCauses.add(
          new CauseLine(
              "monitor.cause.temperature_leak", 0, Fmt.signed(leak, 2) + "\u00a0°C", null, -1));
    }
    rows.add(
        new Row(
            "monitor.row.temperature",
            Fmt.withUnit(t, 0, "°C"),
            null,
            trend(tempNet),
            rate(tempNet, "°C"),
            tempCauses));

    double boil = snap.get(Ids.BOILING_POINT);
    if (Double.isNaN(boil)) {
      rows.add(
          new Row("monitor.row.water_boils", "", "monitor.water.no_liquid", null, null, List.of()));
    } else {
      rows.add(
          new Row(
              "monitor.row.water_boils", Fmt.withUnit(boil, 0, "°C"), null, null, null, List.of()));
    }
    hydrosphereRow(sim, snap.get(Ids.HYDROSPHERE)).ifPresent(rows::add);
    gasRow(sim, Ids.O2_PARTIAL, "monitor.row.oxygen").ifPresent(rows::add);
    gasRow(sim, Ids.CO2_PARTIAL, "monitor.row.co2").ifPresent(rows::add);
    powerRow(sim).ifPresent(rows::add);
    airRow(sim).ifPresent(rows::add);
    waterRow(sim).ifPresent(rows::add);
    domeRow(sim).ifPresent(rows::add);
    // The alert is the first row on the panel: rare, one line, only while a machine that feeds
    // the Index is starved.
    alertRow(sim).ifPresent(a -> rows.add(0, a));
    gateRows(sim, rows, net);
    // One short tag, only in a classroom world, so a standard world adds no height.
    if (sim.pace().classroom() && sim.pace().classroomShown()) {
      rows.add(new Row("monitor.row.pace", "", null, null, null, List.of()));
    }
    return new MonitorView(model.sols(), List.copyOf(rows), historyOf(sim));
  }

  /** The Thaw gate: the Surface water row appears from here on (and earlier if it is above 0). */
  static final String THAW = "mars:thaw";

  /**
   * The Surface water row (the Hydrosphere: percent of the surface with liquid water). Shown once
   * the Thaw has latched (the ice extractor unlocks there) or whenever the value is above 0 (an
   * admin value or an older save is never hidden). Causes: one line per machine type and the loss
   * line ("Water freezes or sinks back"). Cost: one pass over the cause list.
   */
  static java.util.Optional<Row> hydrosphereRow(PlanetSim sim, double h) {
    if (Double.isNaN(h) || !(sim.gates().isLatched(THAW) || h > 0.0)) {
      return java.util.Optional.empty();
    }
    double sources = sim.model().netRatePerSol(Ids.HYDROSPHERE);
    double loss = sim.model().lossRatePerSol(Ids.HYDROSPHERE);
    double net = sources + loss;
    List<CauseLine> causes = machineCauses(sim, Ids.HYDROSPHERE, "%");
    if (Math.round(Math.abs(loss) * 100) != 0) {
      causes.add(
          new CauseLine(
              "monitor.cause.hydrosphere_loss", 0, Fmt.signed(loss, 2) + "\u00a0%", null, -1));
    }
    return java.util.Optional.of(
        new Row(
            "monitor.row.hydrosphere",
            Fmt.withUnit(h, 1, "%"),
            null,
            trend(net),
            rate(net, "%"),
            causes));
  }

  /** True while a pressure goal (a gate that compares pressure) has not latched yet. */
  private static boolean pressureGoalOpen(PlanetSim sim) {
    for (mars.gates.GateDef d : sim.gates().defs()) {
      if (!sim.gates().isLatched(d.id())
          && d.condition() instanceof mars.gates.Condition.Compare c
          && c.parameter().equals(Ids.PRESSURE)) {
        return true;
      }
    }
    return false;
  }

  /**
   * The plot data: the stored samples thinned to at most {@link #MAX_PLOT_POINTS} (first and last
   * always kept), plus the current value as the last point. Markers come from the stored events.
   */
  static History historyOf(PlanetSim sim) {
    var stored = sim.history().samples();
    List<Point> pts = new ArrayList<>();
    for (var s : stored) {
      pts.add(new Point(s.sol(), s.value()));
    }
    double now = sim.model().sols();
    double p = sim.model().snapshot().get(Ids.PRESSURE);
    if (pts.isEmpty() || now > pts.get(pts.size() - 1).sol() + 1e-9) {
      pts.add(new Point(now, p));
    }
    if (pts.size() > MAX_PLOT_POINTS) {
      List<Point> thin = new ArrayList<>(MAX_PLOT_POINTS);
      int n = pts.size();
      for (int i = 0; i < MAX_PLOT_POINTS; i++) {
        thin.add(pts.get((int) Math.round(i * (n - 1) / (double) (MAX_PLOT_POINTS - 1))));
      }
      pts = thin;
    }
    List<Marker> marks = new ArrayList<>();
    for (var e : sim.history().events()) {
      String path = e.id().substring(e.id().indexOf(':') + 1);
      marks.add(
          switch (e.kind()) {
            case MACHINE_PLACED -> new Marker(e.sol(), "monitor.event.placed." + path, null);
            case GATE_LATCHED ->
                new Marker(
                    e.sol(),
                    "gate.reached",
                    sim.gates().defs().stream()
                        .filter(d -> d.id().equals(e.id()))
                        .map(mars.gates.GateDef::nameKey)
                        .findFirst()
                        .orElse("gate." + e.id().replace(':', '.')));
          });
    }
    return new History(
        List.copyOf(pts),
        List.copyOf(marks),
        sim.model().unit(Ids.PRESSURE),
        GoalLine.next(sim.gates().defs(), sim.gates()::isLatched));
  }

  /** Sols of air left under which the Air row asks for attention (balance sheet 2d.6, Low). */
  static final double AIR_LOW_SOLS = 2.0;

  /** Sols of air left under which the state is Critical (10 minutes at standard pace). */
  static final double AIR_CRITICAL_SOLS = 0.5;

  /**
   * The Air row (balance sheet 2d.6): stored oxygen out of the tank capacity, with the net a sol as
   * the trend. A falling net adds one planet-side line ("Air falling: about N sols left"); empty
   * tanks add the Blackout line. Shows only on a planet with the life-support model that has a
   * report. Text is straw-man wording (keys in en_us.json) for the Instructional Designer.
   */
  private static java.util.Optional<Row> airRow(PlanetSim sim) {
    var life = sim.life();
    if (life == null || life.report() == null) {
      return java.util.Optional.empty();
    }
    var r = life.report();
    List<CauseLine> lines = new ArrayList<>();
    boolean empty = r.o2Stored() <= EPSILON && r.started();
    boolean falling = r.started() && r.o2Net() < -EPSILON;
    boolean low = falling && r.solsOfAirLeft() < AIR_LOW_SOLS;
    if (empty) {
      lines.add(new CauseLine("monitor.air.empty", 0, "", null, -1));
      lines.add(new CauseLine("monitor.air.blackout", 0, "", null, -1));
    } else if (falling) {
      lines.add(
          new CauseLine(
              "monitor.air.falling", 0, Fmt.number(Math.max(0.1, r.solsOfAirLeft()), 1), null, -1));
    }
    Tone tone = empty || low ? Tone.SHORT : falling ? Tone.NORMAL : Tone.GOOD;
    Trend trend = r.started() ? trend(r.o2Net()) : Trend.STEADY;
    return java.util.Optional.of(
        new Row(
                "monitor.row.air",
                Fmt.number(r.o2Stored(), 0) + " / " + Fmt.number(r.o2Capacity(), 0),
                null,
                trend,
                Fmt.signed(r.o2Net(), 0) + "/sol",
                lines)
            .with(tone, empty || low));
  }

  /**
   * The Water row (balance sheet 2d.6: water speaks up only when it is a problem). Quiet while the
   * water lasts at least {@code waterLastSols} (or is not falling); then the stored water, the net
   * a sol and one line ("Water low: about N sols left" or "No water"). Keeping it quiet is also
   * what leaves room for the history plot in the normal state (see the slice 2 report).
   */
  private static java.util.Optional<Row> waterRow(PlanetSim sim) {
    var life = sim.life();
    if (life == null || life.report() == null) {
      return java.util.Optional.empty();
    }
    var r = life.report();
    List<CauseLine> lines = new ArrayList<>();
    boolean none = r.waterStored() <= EPSILON && r.started();
    boolean lasting = r.waterNetPerSol() >= -EPSILON;
    boolean low = r.started() && !lasting && r.waterSolsLeft() < life.params().waterLastSols();
    if (!none && !low) {
      return java.util.Optional.empty();
    }
    if (none) {
      lines.add(new CauseLine("monitor.water.none", 0, "", null, -1));
    } else if (low) {
      lines.add(new CauseLine("monitor.water.low", 0, Fmt.number(r.waterSolsLeft(), 1), null, -1));
    }
    return java.util.Optional.of(
        new Row(
                "monitor.row.water",
                Fmt.number(r.waterStored(), 0)
                    + " / "
                    + Fmt.number(life.params().waterTankCapacity(), 0),
                null,
                r.started() ? trend(r.waterNetPerSol()) : Trend.STEADY,
                Fmt.signed(r.waterNetPerSol(), 1) + "/sol",
                lines)
            .with(none || low ? Tone.SHORT : Tone.GOOD, none));
  }

  /**
   * The first life-support state that is not true, as a key suffix for "Waiting: ..." on the Dome
   * stable goal; null when all four are true or the planet has no life-support model.
   */
  private static String failingState(PlanetSim sim) {
    var life = sim.life();
    if (life == null || life.report() == null) {
      return null;
    }
    if (!life.report().started()) {
      return "landing";
    }
    var st = life.states();
    return !st.sealed()
        ? "sealed"
        : !st.airOk() ? "air_ok" : !st.waterOk() ? "water_ok" : !st.powerOk() ? "power_ok" : null;
  }

  /**
   * The Dome row: shows only when the planet has a registered dome (a Planetary Monitor placed).
   * One word: Sealed, Leaking, Too big to check, or Checking. A problem is drawn large like a
   * stalled machine; the cap is in the dome rules, not on the panel. Straw-man wording (keys in
   * en_us.json) until the Instructional Designer's pass.
   */
  private static java.util.Optional<Row> domeRow(PlanetSim sim) {
    var status = sim.domes().overall();
    if (status == null) {
      return java.util.Optional.empty();
    }
    String key =
        switch (status) {
          case SEALED -> "monitor.dome.sealed";
          case LEAKING -> "monitor.dome.leaking";
          case TOO_BIG -> "monitor.dome.too_big";
          case UNKNOWN -> "monitor.dome.checking";
        };
    boolean problem =
        status == mars.dome.DomeSeals.Status.LEAKING
            || status == mars.dome.DomeSeals.Status.TOO_BIG;
    Tone tone =
        switch (status) {
          case SEALED -> Tone.GOOD;
          case LEAKING, TOO_BIG -> Tone.SHORT;
          case UNKNOWN -> Tone.NORMAL;
        };
    return java.util.Optional.of(
        new Row(
            "monitor.row.dome",
            "",
            key,
            null,
            null,
            List.of(),
            tone,
            problem,
            null,
            null,
            List.of(),
            null,
            null,
            -1));
  }

  /**
   * The Monitor's word for a powered machine, from the same {@link mars.power.MachineLook} that
   * sets the block's {@code machine_state}: off is "needs power", idle is "low power", running is
   * {@code whenRunning}.
   */
  static String powerReason(PowerGrid.State grid, String whenRunning) {
    return switch (mars.power.MachineLook.of(grid)) {
      case OFF -> "monitor.cause.needs_power";
      case IDLE -> "monitor.cause.low_power";
      case RUNNING -> whenRunning;
    };
  }

  /**
   * One cause line per machine type that contributes to {@code parameter}; a powered machine says
   * why it is slow when the grid is short or empty.
   */
  private static List<CauseLine> machineCauses(PlanetSim sim, ParameterId parameter, String unit) {
    List<CauseLine> causes = new ArrayList<>();
    var powerState = sim.power().state(sim.stepSols());
    for (PlanetaryIndexModel.Cause c : sim.model().causes(parameter)) {
      boolean needsPower = sim.machineDrawsPower(c.source());
      String reason = !needsPower ? null : powerReason(powerState, null);
      reason = reason != null ? reason : unmetReason(sim, c.source());
      causes.add(
          new CauseLine(sourceKey(c.source()), c.count(), rate(c.ratePerSol(), unit), reason));
    }
    // Vats and scrubbers move gas between two values: they are causes of the O2 and CO2 rows.
    for (PlanetaryIndexModel.Cause c : sim.conversionCauses(parameter)) {
      String reason = powerReason(powerState, null);
      reason = sim.machineDrawsPower(c.source()) ? reason : null;
      reason = reason != null ? reason : unmetReason(sim, c.source());
      if (reason == null && !sim.machineHasInput(c.source())) {
        reason = "monitor.cause.no_input";
      }
      causes.add(
          new CauseLine(sourceKey(c.source()), c.count(), rate(c.ratePerSol(), unit), reason));
    }
    return causes;
  }

  /**
   * Why a machine with its own condition does nothing right now: "needs water" when the hydrosphere
   * line fails, otherwise "too cold" (the ice extractor's and the vat's temperature line). Null
   * when the condition holds or the machine has none.
   */
  private static String unmetReason(PlanetSim sim, String type) {
    if (sim.machineRequirementMet(type)) {
      return null;
    }
    ParameterId p = sim.machineRequirementShortfall(type);
    return Ids.HYDROSPHERE.equals(p) ? "monitor.cause.needs_water" : "monitor.cause.too_cold";
  }

  /**
   * The oxygen and carbon dioxide rows (partial pressures in kPa). Each shows once a vat or
   * scrubber is placed, Phase 3 has begun, or the value has moved from its start (CO2 from the
   * first Outgasser on). The net rate adds the machines that change the value directly and the gas
   * converters; the polar frost counts for CO2 (it is CO2 ice). Cause lines show only a problem
   * (needs power, needs water, too cold, nothing to use), like every machine line on the panel.
   * Cost: one pass over the cause list per row.
   */
  static java.util.Optional<Row> gasRow(PlanetSim sim, ParameterId id, String labelKey) {
    double now = sim.model().current(id);
    if (Double.isNaN(now)) {
      return java.util.Optional.empty();
    }
    // Not before Phase 2 begins: the first sols of Outgasser work already crowd the panel, and the
    // CO2 of Phase 1 is read from the pressure row (all of the air is CO2 there).
    boolean moved =
        Math.abs(now - sim.model().start(id)) > 0.05
            && sim.gates().isLatched("mars:phase_2_begins");
    if (!(moved || sim.convertsGas() || sim.gates().isLatched("mars:phase_3_begins"))) {
      return java.util.Optional.empty();
    }
    boolean co2 = id.equals(Ids.CO2_PARTIAL);
    double net = sim.model().netRatePerSol(id);
    for (PlanetaryIndexModel.Cause c : sim.conversionCauses(id)) {
      net += c.ratePerSol();
    }
    if (co2 && now > 0) {
      net += sim.frostRatePerSol();
    }
    List<CauseLine> causes = machineCauses(sim, id, "kPa");
    return java.util.Optional.of(
        new Row(
            labelKey,
            Fmt.withUnit(now, now < 10 ? 2 : 1, "kPa"),
            null,
            trend(net),
            rate(net, "kPa"),
            causes));
  }

  /**
   * The starved-machine alert (BACKLOG #49; inspiration survey item 8): one row, shown only while
   * the grid cannot meet demand AND a placed machine that changes an Index row draws power. Which
   * machines are listed in its cause lines (type and count); the reason says "needs power" (no
   * power at all) or "low power" (a share). Loads that change no Index row (the reclaimer) are not
   * alerted: their state stays in the Power row. Cost: one pass over the placed machine types.
   */
  static java.util.Optional<Row> alertRow(PlanetSim sim) {
    var state = sim.power().state(sim.stepSols());
    if (state != PowerGrid.State.SHORT && state != PowerGrid.State.UNPOWERED) {
      return java.util.Optional.empty();
    }
    List<CauseLine> starved = new ArrayList<>();
    for (String type : sim.placedTypes()) {
      if (sim.machineDrawsPower(type) && sim.contributionCount(type) > 0) {
        String why = powerReason(state, null);
        starved.add(new CauseLine(sourceKey(type), sim.machineCount(type), "", why));
      }
    }
    if (starved.isEmpty()) {
      return java.util.Optional.empty();
    }
    return java.util.Optional.of(
        new Row(
            ALERT_ROW,
            "",
            null,
            null,
            null,
            starved,
            Tone.ALERT,
            false,
            null,
            null,
            List.of(),
            null,
            null,
            -1));
  }

  /**
   * The Power row: shows only when the planet has any power machine. The state word is the answer
   * to "why is my Outgasser slow?"; the cause lines give supply, demand and battery in power units
   * (1 unit = 1 kWh, balance sheet 2b).
   */
  private static java.util.Optional<Row> powerRow(PlanetSim sim) {
    var grid = sim.power();
    if (grid.supplyPerSol() <= 0 && grid.demandPerSol() <= 0 && grid.capacity() <= 0) {
      return java.util.Optional.empty();
    }
    String key =
        switch (grid.state(sim.stepSols())) {
          case IDLE, POWERED -> "monitor.power.powered";
          case SHORT -> "monitor.power.short";
          case UNPOWERED -> "monitor.power.unpowered";
        };
    List<CauseLine> lines = new ArrayList<>();
    // "Panel dust -n %": the average share of clean solar output the dust takes (one line, a loss:
    // a shape and a sign, never colour alone). It replaces the old "dusty, makes less" count line.
    int dustLoss = sim.panelDustLossPercent();
    if (dustLoss > 0) {
      lines.add(new CauseLine(DUST_LINE, 0, Fmt.MINUS + dustLoss + "\u00a0%", null, -1));
    }
    // The storm: one forecast line while it is coming (a cloud), then the active line and its cut
    // (the cut is the storm's own share, never the net). No power or light word before it locks.
    switch (sim.stormMode()) {
      case WARNED ->
          lines.add(
              new CauseLine(
                  STORM_EXPECTED, 0, etaWords(sim.stormEtaSols()), null, CauseLine.CLOUD));
      case ACTIVE, ENDING -> {
        lines.add(
            new CauseLine(STORM_ACTIVE, 0, etaWords(sim.stormEtaSols()), null, CauseLine.CLOUD));
        int cut = (int) Math.round(sim.stormCutFraction() * 100);
        if (cut > 0) {
          lines.add(new CauseLine(STORM_CUT, 0, Fmt.MINUS + cut + "\u00a0%", null, -1));
        }
      }
      default -> {}
    }
    // Powered machines that change no Index row (the water reclaimer): the only place they show.
    for (String type : sim.placedTypes()) {
      if (sim.machineDrawsPower(type) && sim.contributionCount(type) == 0) {
        String why = powerReason(grid.state(sim.stepSols()), "monitor.cause.running");
        lines.add(new CauseLine(sourceKey(type), sim.machineCount(type), "", why));
      }
    }
    boolean problem =
        grid.state(sim.stepSols()) != PowerGrid.State.IDLE
            && grid.state(sim.stepSols()) != PowerGrid.State.POWERED;
    Tone tone =
        switch (grid.state(sim.stepSols())) {
          case IDLE, POWERED -> Tone.GOOD;
          case SHORT -> Tone.SHORT;
          case UNPOWERED -> Tone.NONE;
        };
    boolean hasBattery = grid.capacity() > 0;
    return java.util.Optional.of(
        new Row(
            "monitor.row.power",
            "",
            key,
            null,
            null,
            lines,
            tone,
            problem,
            null,
            "monitor.power.summary",
            List.of(Fmt.signed(grid.supplyPerSol(), 1), Fmt.signed(-grid.demandPerSol(), 1)),
            null,
            hasBattery
                ? Fmt.number(grid.charge(), 1) + " / " + Fmt.number(grid.capacity(), 1)
                : null,
            hasBattery ? Math.max(0, Math.min(1, grid.charge() / grid.capacity())) : -1));
  }

  /**
   * Gate state in plain language, one goal line: the first gate not yet reached, with its progress
   * on the value line and what it needs on the detail line, plus "Goals 1 / 2" when some are
   * reached. When every gate is reached the line reads "Goals reached 2 / 2". Gates lock in, so a
   * reached goal is never lost.
   */
  private static void gateRows(PlanetSim sim, List<Row> rows, double pressureNet) {
    var tracker = sim.gates();
    int reached = 0;
    for (mars.gates.GateDef d : tracker.defs()) {
      if (tracker.isLatched(d.id())) {
        reached++;
      }
    }
    String count = reached + " / " + tracker.defs().size();
    for (mars.gates.GateDef d : tracker.defs()) {
      if (tracker.isLatched(d.id())) {
        continue;
      }
      String base = "monitor.gate." + d.id().substring(d.id().indexOf(':') + 1);
      String side = null;
      String detailKey = base + ".progress";
      Goal goal = null;
      var st = tracker.state(d.id());
      // A hold gate whose counter has not started shows the first condition still unmet (what
      // the player should work on); once it counts, or while it waits, the counter is the news.
      mars.gates.Condition.Compare unmet =
          d.hold() != null && st.heldSols() <= 0 ? unmetPart(d.condition(), sim) : null;
      if (d.hold() != null && unmet == null) {
        double need = tracker.holdSols(d);
        side = Fmt.number(Math.min(st.heldSols(), need), 1) + " / " + Fmt.number(need, 0) + " sols";
        if (st.falseSols() > 0) {
          detailKey = base + ".waiting";
        }
        String failing = d.id().equals("mars:dome_stable") ? failingState(sim) : null;
        if (failing != null) {
          detailKey = base + ".waiting." + failing; // names the state that is not true yet
        }
        double held = Math.min(st.heldSols(), need);
        goal = new Goal(held / need, GoalProgress.percent(held / need, false), null, null);
      } else if ((unmet != null ? unmet : focus(d.condition(), sim))
          instanceof mars.gates.Condition.Compare c) {
        String unit = sim.model().unit(c.parameter());
        double now = sim.model().current(c.parameter());
        boolean upper =
            c.op() == mars.gates.Condition.Op.LE || c.op() == mars.gates.Condition.Op.LT;
        int places = c.value() == Math.rint(c.value()) ? 0 : 1;
        side =
            Fmt.number(now, 2)
                + " / "
                + Fmt.number(c.value(), places)
                + " "
                + unit
                + (upper ? " or less" : "");
        boolean isPressure = c.parameter().equals(Ids.PRESSURE);
        double f =
            upper
                ? (now <= c.value() ? 1.0 : Math.max(0, Math.min(1, c.value() / now)))
                : GoalProgress.fraction(
                    now, sim.model().start(c.parameter()), c.value(), isPressure);
        String etaKey = null;
        String etaArg = null;
        if (isPressure) {
          long eta = GoalProgress.etaSols(now, c.value(), pressureNet, PRESSURE_STEADY);
          etaKey =
              eta < 0
                  ? "monitor.goal.not_rising"
                  : eta == 0
                      ? "monitor.goal.eta_soon"
                      : eta == 1 ? "monitor.goal.eta_one" : "monitor.goal.eta";
          etaArg = eta > 1 ? Long.toString(eta) : null;
        }
        goal = new Goal(f, GoalProgress.percent(f, false), etaKey, etaArg);
      }
      rows.add(
          new Row(
              "monitor.row.next_goal",
              "",
              d.nameKey(),
              null,
              null,
              List.of(),
              Tone.NORMAL,
              true,
              side,
              detailKey,
              List.of(),
              reached > 0 ? "monitor.goals.count" : null,
              reached > 0 ? count : null,
              -1,
              null,
              goal));
      return;
    }
    if (reached > 0) {
      rows.add(new Row("monitor.row.goals_reached", count, null, null, null, List.of()));
    }
  }

  /**
   * The first part of a gate's condition that is not met now, for a hold gate whose counter has not
   * started: the condition itself or the first unmet comparison of an {@code all} (any direction).
   * Null when the condition holds, when it has no comparison to show (the Dome stable stand-in), or
   * when it is not a plain comparison list.
   */
  private static mars.gates.Condition.Compare unmetPart(mars.gates.Condition c, PlanetSim sim) {
    mars.gates.Condition.Context ctx =
        new mars.gates.Condition.Context() {
          @Override
          public double value(ParameterId id) {
            return sim.model().current(id);
          }

          @Override
          public boolean machineState(String name) {
            return false;
          }
        };
    if (c instanceof mars.gates.Condition.Compare cmp) {
      return cmp.eval(ctx) ? null : cmp;
    }
    if (c instanceof mars.gates.Condition.All all) {
      for (mars.gates.Condition part : all.parts()) {
        if (!(part instanceof mars.gates.Condition.Compare)) {
          return null;
        }
      }
      for (mars.gates.Condition part : all.parts()) {
        if (!part.eval(ctx)) {
          return (mars.gates.Condition.Compare) part;
        }
      }
    }
    return null;
  }

  /**
   * The comparison the next-goal row shows for a gate without a hold: the condition itself, or for
   * an {@code all} the first "at least" part that is not met yet (pressure is listed first, so
   * pressure leads and warmth follows). Null when there is none to show.
   */
  private static mars.gates.Condition focus(mars.gates.Condition c, PlanetSim sim) {
    if (c instanceof mars.gates.Condition.Compare) {
      return c;
    }
    if (c instanceof mars.gates.Condition.All all) {
      mars.gates.Condition.Context ctx =
          new mars.gates.Condition.Context() {
            @Override
            public double value(ParameterId id) {
              return sim.model().current(id);
            }

            @Override
            public boolean machineState(String name) {
              return false;
            }
          };
      for (mars.gates.Condition part : all.parts()) {
        if (part instanceof mars.gates.Condition.Compare cmp
            && (cmp.op() == mars.gates.Condition.Op.GE || cmp.op() == mars.gates.Condition.Op.GT)
            && !cmp.eval(ctx)) {
          return part;
        }
      }
    }
    return null;
  }

  /**
   * {@code mars:regolith_outgasser} becomes the block's name key {@code
   * block.mars.regolith_outgasser}.
   */
  static String sourceKey(String source) {
    return "block." + source.replace(':', '.');
  }

  private static Trend trend(double net) {
    return net > EPSILON ? Trend.RISING : net < -EPSILON ? Trend.FALLING : Trend.STEADY;
  }

  private static String rate(double perSol, String unit) {
    return Fmt.signed(perSol, 2) + " " + unit + "/sol";
  }
}
