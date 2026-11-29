package mars.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import mars.TestData;
import mars.quest.QuestEvent.Kind;
import mars.sample.SampleMaterial;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** The survey job's state machine (build spec 1): latching, order, the dry loop, skips. */
class QuestRulesTest {
  private static QuestDef def;

  @BeforeAll
  static void load() throws Exception {
    def =
        QuestDef.parse(
            JsonParser.parseString(
                    Files.readString(
                        TestData.data("quests/first_sample.json"), StandardCharsets.UTF_8))
                .getAsJsonObject(),
            "first_sample.json");
  }

  private static List<QuestChange> post(QuestState s, Kind k) {
    return QuestRules.apply(s, QuestEvent.of(k), def);
  }

  private static List<QuestChange> post(QuestState s, Kind k, String material) {
    return QuestRules.apply(s, QuestEvent.of(k, material, 7, 2), def);
  }

  private static QuestState upTo(QuestStep last) {
    QuestState s = new QuestState();
    post(s, Kind.LANDING_DONE);
    post(s, Kind.NOTE_READ);
    if (last == QuestStep.ASK) {
      return s;
    }
    post(s, Kind.KIT_HELD);
    post(s, Kind.AT_SITE_A);
    post(s, Kind.SAMPLED, "regolith_beside_basalt");
    if (last.ordinal() <= QuestStep.SCOOP.ordinal()) {
      return s;
    }
    post(s, Kind.ANALYSED, "regolith_beside_basalt");
    if (last == QuestStep.BENCH_A) {
      return s;
    }
    post(s, Kind.AT_SITE_B);
    if (last == QuestStep.SITE_B) {
      return s;
    }
    post(s, Kind.CORED, "dry_core");
    return s;
  }

  @Test
  void theWholeJobRunsInOrderAndEveryStepLatchesOnce() {
    QuestState s = new QuestState();
    assertEquals(QuestStep.ASK, s.active());
    List<QuestChange> all = new ArrayList<>();
    all.addAll(post(s, Kind.LANDING_DONE));
    all.addAll(post(s, Kind.NOTE_READ));
    all.addAll(post(s, Kind.KIT_HELD));
    all.addAll(post(s, Kind.AT_SITE_A));
    all.addAll(post(s, Kind.SAMPLED, "regolith_beside_basalt"));
    all.addAll(post(s, Kind.ANALYSED, "regolith_beside_basalt"));
    all.addAll(post(s, Kind.AT_SITE_B));
    all.addAll(post(s, Kind.CORED, "ice_core"));
    all.addAll(post(s, Kind.ANALYSED, "ice_core"));
    long steps = all.stream().filter(c -> c.kind() == QuestChange.Kind.STEP).count();
    assertEquals(8, steps);
    assertTrue(s.finished());
    assertTrue(s.iceConfirmed());
    assertNull(s.active());
    // Posting everything again changes nothing: each step latches once.
    assertTrue(post(s, Kind.NOTE_READ).isEmpty());
    assertTrue(post(s, Kind.AT_SITE_A).isEmpty());
    assertTrue(post(s, Kind.ANALYSED, "ice_core").isEmpty());
    for (QuestStep q : QuestStep.values()) {
      assertEquals(StepStatus.DONE, s.status(q));
    }
  }

  @Test
  void stepOneNeedsTheLandingToBeOver() {
    QuestState s = new QuestState();
    assertTrue(post(s, Kind.NOTE_READ).isEmpty());
    assertEquals(StepStatus.PENDING, s.status(QuestStep.ASK));
    post(s, Kind.LANDING_DONE);
    assertFalse(post(s, Kind.NOTE_READ).isEmpty());
  }

  @Test
  void stepsTwoToFourMayComeInAnyOrderButNotBeforeStepOne() {
    QuestState s = new QuestState();
    post(s, Kind.LANDING_DONE);
    assertTrue(post(s, Kind.SAMPLED, "regolith_beside_basalt").isEmpty(), "before the note");
    post(s, Kind.NOTE_READ);
    post(s, Kind.SAMPLED, "regolith_beside_basalt");
    post(s, Kind.AT_SITE_A);
    post(s, Kind.KIT_HELD);
    assertTrue(s.status(QuestStep.KIT).complete());
    assertTrue(s.status(QuestStep.SITE_A).complete());
    assertTrue(s.status(QuestStep.SCOOP).complete());
    assertEquals(QuestStep.BENCH_A, s.active());
  }

  @Test
  void skippedStepsAreRejected_laterStepsNeedEarlierOnes() {
    QuestState s = upTo(QuestStep.ASK);
    // The bench before a sample, the cold bank before the first result, a core before the bank,
    // the second bench before a core: each leaves the state exactly as it was.
    QuestState before = QuestState.fromSaved(s.toSaved());
    assertTrue(post(s, Kind.ANALYSED, "regolith_beside_basalt").isEmpty());
    assertTrue(post(s, Kind.AT_SITE_B).isEmpty());
    assertTrue(post(s, Kind.CORED, "ice_core").isEmpty());
    assertTrue(post(s, Kind.ANALYSED, "ice_core").isEmpty());
    assertEquals(before.toSaved(), s.toSaved());
    // The same on the way: a core is rejected until the bank step is done.
    QuestState t = upTo(QuestStep.BENCH_A);
    assertTrue(post(t, Kind.CORED, "ice_core").isEmpty());
    assertTrue(post(t, Kind.ANALYSED, "ice_core").isEmpty());
    assertEquals(QuestStep.SITE_B, t.active());
  }

  @Test
  void aSampleOfTheWrongMaterialDoesNotLatchTheQuestStep() {
    QuestState s = upTo(QuestStep.ASK);
    assertTrue(post(s, Kind.SAMPLED, "basalt_chip").isEmpty());
    assertEquals(StepStatus.PENDING, s.status(QuestStep.SCOOP));
    assertTrue(post(s, Kind.SAMPLED, "ice_core").isEmpty());
    assertTrue(post(s, Kind.SAMPLED, "no_such_material").isEmpty());
  }

  @Test
  void aDryCoreStillCountsAsACoreThenSendsTheJobBackToTheBank() {
    QuestState s = upTo(QuestStep.SITE_B);
    List<QuestChange> core = post(s, Kind.CORED, "dry_core");
    assertEquals(StepStatus.DONE, s.status(QuestStep.CORE), "a dry core still counts");
    assertEquals(1, core.size());
    List<QuestChange> bench = post(s, Kind.ANALYSED, "dry_core");
    assertTrue(bench.stream().anyMatch(c -> c.kind() == QuestChange.Kind.DRY_LOOP));
    assertEquals(QuestStep.SITE_B, s.active());
    assertEquals(StepStatus.PENDING, s.status(QuestStep.CORE));
    assertEquals(StepStatus.PENDING, s.status(QuestStep.BENCH_B));
    assertEquals(StepStatus.DONE, s.status(QuestStep.BENCH_A), "earlier steps stay latched");
    assertEquals(2, s.attempt(def));
    assertTrue(s.secondSiteRevealed());
    assertFalse(s.iceFlagRevealed(def));
    assertFalse(s.iceConfirmed());
    assertFalse(s.finished());
  }

  @Test
  void afterTwoDryCoresTheIceFlagShowsAndTheThirdAttemptIsGuidedToIce() {
    QuestState s = upTo(QuestStep.SITE_B);
    post(s, Kind.CORED, "dry_core");
    post(s, Kind.ANALYSED, "dry_core");
    post(s, Kind.AT_SITE_B);
    post(s, Kind.CORED, "dry_core");
    List<QuestChange> second = post(s, Kind.ANALYSED, "dry_core");
    assertTrue(second.stream().anyMatch(c -> c.kind() == QuestChange.Kind.ICE_FLAG));
    assertTrue(s.iceFlagRevealed(def));
    assertEquals(3, s.attempt(def));
    // A core away from the flag with no ice in the scan stays dry; at the flag it is ice.
    assertEquals(SampleMaterial.DRY_CORE, QuestRules.coreOutcome(s, def, false, false));
    assertEquals(SampleMaterial.ICE_CORE, QuestRules.coreOutcome(s, def, false, true));
    assertEquals(SampleMaterial.ICE_CORE, QuestRules.coreOutcome(s, def, true, false));
    post(s, Kind.AT_SITE_B);
    post(s, Kind.CORED, "ice_core");
    post(s, Kind.ANALYSED, "ice_core");
    assertTrue(s.finished());
    assertTrue(s.iceConfirmed());
    assertEquals(3, s.attempt(def), "the attempt number never passes the maximum");
  }

  @Test
  void beforeTheFlagTheGuidedRuleDoesNotApply() {
    QuestState s = upTo(QuestStep.SITE_B);
    assertEquals(SampleMaterial.DRY_CORE, QuestRules.coreOutcome(s, def, false, true));
  }

  @Test
  void anExtraCoreAfterTheJobIsOnlyKeptAsAResult() {
    QuestState s = upTo(QuestStep.SITE_B);
    post(s, Kind.CORED, "ice_core");
    post(s, Kind.ANALYSED, "ice_core");
    assertTrue(s.finished());
    int dry = s.dryCores();
    assertTrue(post(s, Kind.ANALYSED, "dry_core").isEmpty());
    assertEquals(dry, s.dryCores());
    assertTrue(s.finished());
  }

  @Test
  void resultsKeepOnlyMaterialKeeperNumberAndSol() {
    QuestState s = upTo(QuestStep.SCOOP);
    post(s, Kind.ANALYSED, "regolith_beside_basalt");
    post(s, Kind.ANALYSED, "basalt_chip");
    assertEquals(2, s.results().size());
    assertEquals(new QuestState.Result("regolith_beside_basalt", 7, 2), s.results().get(0));
    for (int i = 0; i < 50; i++) {
      post(s, Kind.ANALYSED, "loose_regolith");
    }
    assertEquals(QuestState.MAX_RESULTS, s.results().size());
  }

  @Test
  void anAlreadyTrueFactReadsAuto() {
    QuestState s = upTo(QuestStep.ASK);
    QuestRules.apply(s, QuestEvent.of(Kind.KIT_HELD).asAlready(), def);
    assertEquals(StepStatus.AUTO, s.status(QuestStep.KIT));
  }

  @Test
  void skippingTheActiveStepMovesOnAndNeverDeadEnds() {
    QuestState s = new QuestState();
    List<QuestChange> out = new ArrayList<>();
    for (int i = 0; i < 8; i++) {
      assertEquals(QuestStep.of(i + 1), QuestRules.skip(s, out));
    }
    assertTrue(s.finished());
    assertFalse(s.iceConfirmed(), "skipping is not evidence");
    assertNull(QuestRules.skip(s, out));
    assertTrue(out.stream().anyMatch(c -> c.kind() == QuestChange.Kind.FINISHED));
  }

  @Test
  void operatorSetAndResetWork() {
    QuestState s = new QuestState();
    QuestRules.setStep(s, QuestStep.SITE_B);
    assertEquals(QuestStep.SITE_B, s.active());
    assertEquals(StepStatus.SKIPPED, s.status(QuestStep.KIT));
    assertTrue(s.landingDone());
    post(s, Kind.AT_SITE_B);
    assertEquals(QuestStep.CORE, s.active());
    QuestRules.reset(s);
    assertEquals(QuestStep.ASK, s.active());
    assertFalse(s.landingDone());
    assertTrue(s.results().isEmpty());
  }

  @Test
  void theSavedFormRoundTripsAndReadsUnknownNamesAsDefaults() {
    QuestState s = upTo(QuestStep.SITE_B);
    post(s, Kind.CORED, "dry_core");
    post(s, Kind.ANALYSED, "dry_core");
    QuestState back = QuestState.fromSaved(s.toSaved());
    assertEquals(s.toSaved(), back.toSaved());
    var short_ = new QuestState.Saved(List.of(StepStatus.DONE), true, false, -3, false, List.of());
    QuestState odd = QuestState.fromSaved(short_);
    assertEquals(StepStatus.DONE, odd.status(QuestStep.ASK));
    assertEquals(StepStatus.PENDING, odd.status(QuestStep.BENCH_B));
    assertEquals(0, odd.dryCores());
  }

  @Test
  void theBenchOpensWhenTheScoopStepIsCompleteAndNotBefore() {
    QuestState s = new QuestState();
    assertFalse(QuestRules.benchOpen(s));
    post(s, Kind.LANDING_DONE);
    post(s, Kind.NOTE_READ);
    assertFalse(QuestRules.benchOpen(s), "the note alone does not open the bench");
    post(s, Kind.SAMPLED, "loose_regolith");
    assertFalse(QuestRules.benchOpen(s), "a comparison sample is not the quest sample");
    post(s, Kind.SAMPLED, "regolith_beside_basalt");
    assertTrue(QuestRules.benchOpen(s));
    // The kit and the walk to Site A come in any order (spec 1.1), so they never block the bench.
    assertEquals(StepStatus.PENDING, s.status(QuestStep.KIT));
    // A sample taken before the note is read is ignored: the job never reaches the bench.
    QuestState early = new QuestState();
    post(early, Kind.LANDING_DONE);
    post(early, Kind.SAMPLED, "regolith_beside_basalt");
    assertFalse(QuestRules.benchOpen(early));
    post(early, Kind.ANALYSED, "regolith_beside_basalt");
    assertEquals(StepStatus.PENDING, early.status(QuestStep.BENCH_A));
  }

  @Test
  void aSecondSurfaceSampleAtTheBenchIsKeptAsAResultOnly() {
    QuestState s = upTo(QuestStep.SCOOP);
    post(s, Kind.ANALYSED, "regolith_beside_basalt");
    assertEquals(StepStatus.DONE, s.status(QuestStep.BENCH_A));
    int results = s.results().size();
    post(s, Kind.ANALYSED, "basalt_chip");
    assertEquals(results + 1, s.results().size());
    assertEquals(StepStatus.DONE, s.status(QuestStep.BENCH_A));
    assertEquals(QuestStep.SITE_B, s.active(), "the job moves on to the cold bank");
  }

  @Test
  void neverThrowsOnNullOrUnknown() {
    QuestState s = new QuestState();
    assertTrue(QuestRules.apply(s, null, def).isEmpty());
    assertTrue(QuestRules.apply(s, new QuestEvent(null, "", 0, 0, false), def).isEmpty());
  }
}
