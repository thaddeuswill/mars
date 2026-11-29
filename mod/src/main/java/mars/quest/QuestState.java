package mars.quest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * One planet's survey job (build spec 1.1). Every Keeper's action moves the same state; a step that
 * is complete stays complete (like a gate). The one exception is the dry-core loop, which sends
 * steps 6 to 8 back while step 8 is still open. Pure; the saved form holds names and numbers only,
 * so an unknown name from another build reads as the default.
 *
 * <p>Cost: eight enum slots, a few counters and a short list (at most {@link #MAX_RESULTS}); every
 * call is a loop of at most eight.
 */
public final class QuestState {
  /** The most results kept (older ones are dropped); a bench card shows the last few. */
  public static final int MAX_RESULTS = 32;

  /** One analysed sample: material id, Keeper number, sol. No names, no ids. */
  public record Result(String material, int collector, int sol) {}

  private final StepStatus[] steps = new StepStatus[QuestStep.values().length];
  private boolean landingDone;
  private boolean noteAnnounced;
  private int dryCores;
  private boolean iceConfirmed;
  private final List<Result> results = new ArrayList<>();

  public QuestState() {
    Arrays.fill(steps, StepStatus.PENDING);
  }

  /** The saved form. */
  public record Saved(
      List<StepStatus> steps,
      boolean landingDone,
      boolean noteAnnounced,
      int dryCores,
      boolean iceConfirmed,
      List<Result> results) {}

  public Saved toSaved() {
    return new Saved(
        List.of(steps), landingDone, noteAnnounced, dryCores, iceConfirmed, List.copyOf(results));
  }

  public static QuestState fromSaved(Saved s) {
    QuestState q = new QuestState();
    q.restore(s);
    return q;
  }

  /** Overwrite this state with a saved one. */
  public void restore(Saved s) {
    for (int i = 0; i < steps.length; i++) {
      StepStatus st = i < s.steps().size() ? s.steps().get(i) : null;
      steps[i] = st == null ? StepStatus.PENDING : st;
    }
    landingDone = s.landingDone();
    noteAnnounced = s.noteAnnounced();
    dryCores = Math.max(0, s.dryCores());
    iceConfirmed = s.iceConfirmed();
    results.clear();
    for (Result r : s.results()) {
      if (r != null && results.size() < MAX_RESULTS) {
        results.add(r);
      }
    }
  }

  public StepStatus status(QuestStep step) {
    return steps[step.ordinal()];
  }

  /** The lowest PENDING step, or null when every step is complete. */
  public QuestStep active() {
    for (QuestStep s : QuestStep.values()) {
      if (!status(s).complete()) {
        return s;
      }
    }
    return null;
  }

  public boolean landingDone() {
    return landingDone;
  }

  public boolean noteAnnounced() {
    return noteAnnounced;
  }

  /** True when the last step is complete (done, auto or skipped). */
  public boolean finished() {
    return status(QuestStep.BENCH_B).complete();
  }

  /** True only when a core analysed as ice: the planet-level fact other systems read. */
  public boolean iceConfirmed() {
    return iceConfirmed;
  }

  public int dryCores() {
    return dryCores;
  }

  /** 1-based attempt at the core, capped at {@code max}: "Core 2 of up to 3". */
  public int attempt(QuestDef def) {
    return Math.min(def.maxAttempts(), dryCores + 1);
  }

  /** The second candidate site (the old rover track) is shown after the first dry core. */
  public boolean secondSiteRevealed() {
    return dryCores >= 1;
  }

  /** After {@code guided_after_dry} dry cores the ice patch is flagged. */
  public boolean iceFlagRevealed(QuestDef def) {
    return dryCores >= def.guidedAfterDry();
  }

  public List<Result> results() {
    return List.copyOf(results);
  }

  /** True when every step before {@code step} is complete (and the Landing is over for step 1). */
  boolean ready(QuestStep step) {
    if (step == QuestStep.ASK) {
      return landingDone;
    }
    return switch (step) {
      case KIT, SITE_A, SCOOP -> status(QuestStep.ASK).complete();
      default -> status(QuestStep.of(step.number() - 1)).complete();
    };
  }

  // ---- mutators, package-private: only QuestRules and the operator calls below change state ----

  void set(QuestStep step, StepStatus status) {
    steps[step.ordinal()] = status;
  }

  void markLandingDone() {
    landingDone = true;
  }

  /** The glue says the "note is waiting" line has been shown. */
  public void markNoteAnnounced() {
    noteAnnounced = true;
  }

  void addDry() {
    dryCores++;
  }

  void confirmIce() {
    iceConfirmed = true;
  }

  void record(Result r) {
    if (results.size() >= MAX_RESULTS) {
      results.remove(0);
    }
    results.add(r);
  }

  void clear() {
    Arrays.fill(steps, StepStatus.PENDING);
    landingDone = false;
    noteAnnounced = false;
    dryCores = 0;
    iceConfirmed = false;
    results.clear();
  }
}
