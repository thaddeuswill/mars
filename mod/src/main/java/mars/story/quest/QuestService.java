package mars.story.quest;

import java.util.List;
import mars.planets.PlanetManager;
import mars.quest.QuestChange;
import mars.quest.QuestEvent;
import mars.quest.QuestRules;
import mars.quest.QuestState;
import mars.quest.QuestStep;
import mars.story.landing.LandingData;
import mars.story.landing.LandingService;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The Minecraft side of the first survey job (build spec 1): turns game events into {@link
 * QuestEvent}s for the pure {@link QuestRules}, then says what changed (BELL lines) and posts a
 * {@link QuestStepEvent} for the learning log. The state is per planet; one tick lookup per event.
 * Samples are evidence: nothing here reads or writes a Planetary Index value.
 *
 * <p>Cost: a once-a-second pass per player on a planet: a saved-data lookup, two item counts at
 * most while the kit step is open, and the suit air counter ({@link SuitAirService}).
 */
public final class QuestService {
  private static final Logger LOG = LoggerFactory.getLogger("mars");

  private QuestService() {}

  public static SurveyData data(ServerLevel level) {
    return SurveyData.get(level);
  }

  /** Apply one event to the planet's job and announce what changed. Never throws on bad order. */
  public static List<QuestChange> apply(ServerLevel level, QuestEvent event) {
    SurveyData d = data(level);
    List<QuestChange> changes =
        QuestRules.apply(d.quest(), event, QuestDefinitions.require().quest());
    if (!changes.isEmpty()) {
      d.setDirty();
      announce(level, d.quest(), changes);
    }
    return changes;
  }

  /** Announce changes to every player on the planet and post the learning events. */
  static void announce(ServerLevel level, QuestState q, List<QuestChange> changes) {
    for (QuestChange c : changes) {
      switch (c.kind()) {
        case STEP -> {
          NeoForge.EVENT_BUS.post(new QuestStepEvent(level, "quest_step", c.step().id()));
          tell(level, nextLine(q));
        }
        case DRY_LOOP -> {
          NeoForge.EVENT_BUS.post(
              new QuestStepEvent(level, "quest_dry_loop", "attempt_" + c.attempt()));
          tell(level, Component.translatable("quest.next.dry"));
        }
        case FINISHED -> {
          NeoForge.EVENT_BUS.post(new QuestStepEvent(level, "quest_finished", "first_sample"));
          tell(level, Component.translatable("quest.bell.finished"));
        }
        default -> {}
      }
    }
  }

  /** "Field job: next step text", or the finished line. */
  static Component nextLine(QuestState q) {
    QuestStep a = q.active();
    return a == null
        ? Component.translatable("quest.bell.finished")
        : Component.translatable("quest.bell.next", Component.translatable(a.textKey()));
  }

  private static void tell(ServerLevel level, Component text) {
    for (ServerPlayer p : level.players()) {
      p.sendSystemMessage(LandingService.bell(text));
    }
  }

  // ---- the once-a-second pass ----

  @SubscribeEvent
  public static void onPlayerTick(PlayerTickEvent.Post e) {
    if (e.getEntity() instanceof ServerPlayer p
        && p.tickCount % 20 == 0
        && PlanetManager.isPlanet(p.serverLevel())
        && QuestDefinitions.isLoaded()) {
      secondFor(p);
    }
  }

  /** One second for one player; public so a GameTest can drive it. */
  public static void secondFor(ServerPlayer p) {
    ServerLevel level = p.serverLevel();
    SurveyData d = data(level);
    long now = level.getServer().getTickCount();
    QuestState q = d.quest();
    // Any player's finished or skipped Landing opens the job (a world that was already past it
    // too).
    if (!q.landingDone() && LandingData.get(level).anyOver()) {
      apply(level, QuestEvent.of(QuestEvent.Kind.LANDING_DONE));
      d.setLandingDoneTick(now);
    }
    if (q.landingDone() && d.landingDoneTick() < 0) {
      d.setLandingDoneTick(now);
    }
    var def = QuestDefinitions.require().quest();
    if (q.landingDone()
        && !q.noteAnnounced()
        && now - d.landingDoneTick() >= def.requestDelaySeconds() * 20L) {
      q.markNoteAnnounced();
      d.setDirty();
      tell(level, Component.translatable("quest.bell.note_ready"));
    }
    if (q.status(QuestStep.ASK).complete()
        && !q.status(QuestStep.KIT).complete()
        && FieldKit.holdsKit(p)) {
      apply(level, QuestEvent.of(QuestEvent.Kind.KIT_HELD));
    }
    // Site A is built the first time the job needs it, then the walk there is noticed.
    if (q.status(QuestStep.ASK).complete()) {
      SiteAService.ensure(level);
      if (q.status(QuestStep.SITE_A) == mars.quest.StepStatus.PENDING) {
        var site = def.site("site_a");
        var c = SampleService.siteWorld(level, site);
        if (Math.hypot(p.getX() - (c.getX() + 0.5), p.getZ() - (c.getZ() + 0.5)) <= site.radius()) {
          apply(level, QuestEvent.of(QuestEvent.Kind.AT_SITE_A));
        }
      }
    }
    SuitAirService.second(p);
  }

  // ---- the Field locker ----

  /**
   * A player used the Field locker: fills the suit air, plays Hana's recorded note the first time,
   * and gives the kit (or re-issues what is missing). Free, never refused for good.
   */
  public static void useLocker(ServerPlayer p, boolean replayNote) {
    ServerLevel level = p.serverLevel();
    if (!PlanetManager.isPlanet(level) || !QuestDefinitions.isLoaded()) {
      return;
    }
    SuitAirService.refill(p);
    SurveyData d = data(level);
    QuestState q = d.quest();
    if (!q.landingDone()) {
      p.sendSystemMessage(LandingService.bell(Component.translatable("quest.bell.not_yet")));
      return;
    }
    boolean first = !q.status(QuestStep.ASK).complete();
    if (first) {
      apply(level, QuestEvent.of(QuestEvent.Kind.NOTE_READ));
    }
    if (first || replayNote) {
      p.sendSystemMessage(
          Component.translatable("quest.hana.note")
              .withStyle(ChatFormatting.ITALIC, ChatFormatting.AQUA));
    }
    FieldKit.issue(p, false);
    if (first || replayNote) {
      SampleService.tellSiteA(p);
    }
    if (q.status(QuestStep.ASK).complete()
        && !q.status(QuestStep.KIT).complete()
        && FieldKit.holdsKit(p)) {
      apply(level, QuestEvent.of(QuestEvent.Kind.KIT_HELD));
    }
  }

  /** Skip the active step (any player; logged). Steps 1 and 2 still hand out the kit. */
  public static QuestStep skipStep(ServerPlayer p) {
    ServerLevel level = p.serverLevel();
    SurveyData d = data(level);
    java.util.ArrayList<QuestChange> out = new java.util.ArrayList<>();
    QuestStep skipped = QuestRules.skip(d.quest(), out);
    if (skipped == null) {
      return null;
    }
    d.setDirty();
    if (skipped == QuestStep.ASK || skipped == QuestStep.KIT) {
      FieldKit.issue(p, true);
    }
    announce(level, d.quest(), out);
    NeoForge.EVENT_BUS.post(new QuestStepEvent(level, "quest_skipped", skipped.id()));
    LOG.info("Survey job: step {} skipped on {}", skipped.id(), level.dimension().location());
    return skipped;
  }

  /** Operator: put the job at a step. Logged without any player name. */
  public static void setStep(ServerLevel level, QuestStep step) {
    SurveyData d = data(level);
    QuestRules.setStep(d.quest(), step);
    d.setDirty();
    NeoForge.EVENT_BUS.post(new QuestStepEvent(level, "quest_operator", "set_" + step.id()));
    LOG.info("Survey job: operator set step {} on {}", step.id(), level.dimension().location());
  }

  /** Operator: forget the job (kits and suit air are kept). Logged. */
  public static void reset(ServerLevel level) {
    SurveyData d = data(level);
    QuestRules.reset(d.quest());
    d.setLandingDoneTick(-1);
    NeoForge.EVENT_BUS.post(new QuestStepEvent(level, "quest_operator", "reset"));
    LOG.info("Survey job: operator reset on {}", level.dimension().location());
  }
}
