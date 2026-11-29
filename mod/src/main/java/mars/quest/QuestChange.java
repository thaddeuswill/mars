package mars.quest;

/** One thing the quest did, returned so the glue can log it, say a BELL line or update the HUD. */
public record QuestChange(Kind kind, QuestStep step, StepStatus status, int attempt) {
  public enum Kind {
    LANDING_DONE,
    /** A step left PENDING. */
    STEP,
    /** A dry core sent the job back to the cold bank. */
    DRY_LOOP,
    /** Two dry cores: the ice patch is flagged. */
    ICE_FLAG,
    /** The last step is complete. */
    FINISHED,
    /** An operator set or reset the state. */
    RESET
  }

  static QuestChange step(QuestStep s, StepStatus st) {
    return new QuestChange(Kind.STEP, s, st, 0);
  }

  static QuestChange simple(Kind k) {
    return new QuestChange(k, null, null, 0);
  }

  static QuestChange attempt(Kind k, int attempt) {
    return new QuestChange(k, null, null, attempt);
  }
}
