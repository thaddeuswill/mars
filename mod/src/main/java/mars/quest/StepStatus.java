package mars.quest;

/** What happened to one step (same words as the Landing). ACTIVE is derived: the lowest PENDING. */
public enum StepStatus {
  PENDING,
  DONE,
  /** The fact was already true when the step became active. */
  AUTO,
  SKIPPED;

  public boolean complete() {
    return this != PENDING;
  }
}
