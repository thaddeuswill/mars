package mars.quest;

/**
 * One fact the game reports to the quest. Plain data: the glue builds it, {@link QuestRules} reads
 * it. {@code collector} is a Keeper number (never a name or id), {@code sol} the whole sol, {@code
 * already} says the fact was true before the step became active (the step reads AUTO).
 */
public record QuestEvent(Kind kind, String material, int collector, int sol, boolean already) {
  public enum Kind {
    /** The Landing is over (done or skipped) for any player on the planet. */
    LANDING_DONE,
    /** A Keeper played Hana's recorded note at the Field locker. */
    NOTE_READ,
    /** A Keeper holds the kit. */
    KIT_HELD,
    AT_SITE_A,
    /** A survey sample was taken (scoop or hammer with a tube). */
    SAMPLED,
    /** The bench took a sample or a core. */
    ANALYSED,
    AT_SITE_B,
    /** A core was taken. */
    CORED
  }

  public static QuestEvent of(Kind kind) {
    return new QuestEvent(kind, "", 0, 0, false);
  }

  public static QuestEvent of(Kind kind, String material, int collector, int sol) {
    return new QuestEvent(kind, material, collector, sol, false);
  }

  public QuestEvent asAlready() {
    return new QuestEvent(kind, material, collector, sol, true);
  }
}
