package mars.quest;

import java.util.ArrayList;
import java.util.List;
import mars.sample.SampleMaterial;

/**
 * The quest's rules (build spec 1.2 to 1.4), pure. {@link #apply} never throws and ignores an event
 * that is out of order: the state stays as it was and the list is empty. Steps 2 to 4 may happen in
 * any order once step 1 is done; from step 5 the order is strict (a bench result needs a sample, a
 * core needs the cold bank). A dry core still counts as a core. Nothing here touches an Index
 * value: samples are evidence.
 */
public final class QuestRules {
  private QuestRules() {}

  public static List<QuestChange> apply(QuestState s, QuestEvent e, QuestDef d) {
    if (e == null || e.kind() == null) {
      return List.of();
    }
    List<QuestChange> out = new ArrayList<>();
    switch (e.kind()) {
      case LANDING_DONE -> {
        if (!s.landingDone()) {
          s.markLandingDone();
          out.add(QuestChange.simple(QuestChange.Kind.LANDING_DONE));
        }
      }
      case NOTE_READ -> latch(s, QuestStep.ASK, e, out);
      case KIT_HELD -> latch(s, QuestStep.KIT, e, out);
      case AT_SITE_A -> latch(s, QuestStep.SITE_A, e, out);
      case AT_SITE_B -> latch(s, QuestStep.SITE_B, e, out);
      case SAMPLED -> {
        if (d.questMaterial().equals(e.material())) {
          latch(s, QuestStep.SCOOP, e, out);
        }
      }
      case CORED -> {
        SampleMaterial m = SampleMaterial.byId(e.material());
        if (m != null && m.isCore()) {
          latch(s, QuestStep.CORE, e, out);
        }
      }
      case ANALYSED -> analysed(s, e, d, out);
    }
    return out;
  }

  private static void analysed(QuestState s, QuestEvent e, QuestDef d, List<QuestChange> out) {
    SampleMaterial m = SampleMaterial.byId(e.material());
    if (m == null) {
      return;
    }
    if (!m.isCore()) {
      // The quest sample at the bench latches step 5; any other surface sample is kept as an
      // optional result, but only once the job has started.
      if (d.questMaterial().equals(m.id())) {
        if (s.ready(QuestStep.BENCH_A) && s.status(QuestStep.BENCH_A) == StepStatus.PENDING) {
          s.record(new QuestState.Result(m.id(), e.collector(), e.sol()));
          latch(s, QuestStep.BENCH_A, e, out);
        }
      } else if (s.status(QuestStep.ASK).complete()) {
        s.record(new QuestState.Result(m.id(), e.collector(), e.sol()));
      }
      return;
    }
    // A core: the bench takes it only after the core step is complete.
    if (!s.status(QuestStep.CORE).complete()) {
      return;
    }
    s.record(new QuestState.Result(m.id(), e.collector(), e.sol()));
    if (s.status(QuestStep.BENCH_B) != StepStatus.PENDING) {
      return; // already finished: extra cores are only kept as results
    }
    if (m.isIce()) {
      s.confirmIce();
      latch(s, QuestStep.BENCH_B, e, out);
      return;
    }
    // A dry core: useful evidence, then back to the cold bank. Never a dead end.
    s.addDry();
    s.set(QuestStep.SITE_B, StepStatus.PENDING);
    s.set(QuestStep.CORE, StepStatus.PENDING);
    out.add(QuestChange.attempt(QuestChange.Kind.DRY_LOOP, s.attempt(d)));
    if (s.dryCores() == d.guidedAfterDry()) {
      out.add(QuestChange.attempt(QuestChange.Kind.ICE_FLAG, s.attempt(d)));
    }
  }

  /**
   * True when the bench may read a survey sample: the scoop step is complete (done, auto or
   * skipped). Before that the bench takes nothing and says so (build spec 9, "fails if skipped").
   */
  public static boolean benchOpen(QuestState s) {
    return s.status(QuestStep.SCOOP).complete();
  }

  /**
   * Which core a drill gives: ice when the column scan found ice, or when the ice patch has been
   * flagged and the core is taken at the flag (the guided attempt always finds ice). Else dry.
   */
  public static SampleMaterial coreOutcome(
      QuestState s, QuestDef d, boolean scanFoundIce, boolean atFlag) {
    return scanFoundIce || (s.iceFlagRevealed(d) && atFlag)
        ? SampleMaterial.ICE_CORE
        : SampleMaterial.DRY_CORE;
  }

  /** Complete {@code step} once, if its turn has come. Returns nothing when it already latched. */
  private static void latch(QuestState s, QuestStep step, QuestEvent e, List<QuestChange> out) {
    if (s.status(step) != StepStatus.PENDING || !s.ready(step)) {
      return;
    }
    StepStatus st = e.already() ? StepStatus.AUTO : StepStatus.DONE;
    s.set(step, st);
    out.add(QuestChange.step(step, st));
    if (step == QuestStep.BENCH_B) {
      out.add(QuestChange.simple(QuestChange.Kind.FINISHED));
    }
  }

  // ---- operator and player skips (never a dead end) ----

  /**
   * Skip the active step. Returns the step skipped (for the glue to hand out its items) or null.
   */
  public static QuestStep skip(QuestState s, List<QuestChange> out) {
    QuestStep a = s.active();
    if (a == null) {
      return null;
    }
    s.set(a, StepStatus.SKIPPED);
    out.add(QuestChange.step(a, StepStatus.SKIPPED));
    if (a == QuestStep.BENCH_B) {
      out.add(QuestChange.simple(QuestChange.Kind.FINISHED));
    }
    return a;
  }

  /**
   * Operator: put the job at {@code step}. Earlier steps that are still open read SKIPPED; this
   * step and later ones go back to PENDING. The Landing counts as done.
   */
  public static List<QuestChange> setStep(QuestState s, QuestStep step) {
    s.markLandingDone();
    for (QuestStep q : QuestStep.values()) {
      if (q.ordinal() < step.ordinal()) {
        if (s.status(q) == StepStatus.PENDING) {
          s.set(q, StepStatus.SKIPPED);
        }
      } else {
        s.set(q, StepStatus.PENDING);
      }
    }
    return List.of(QuestChange.simple(QuestChange.Kind.RESET));
  }

  /** Operator: forget everything. */
  public static List<QuestChange> reset(QuestState s) {
    s.clear();
    return List.of(QuestChange.simple(QuestChange.Kind.RESET));
  }
}
