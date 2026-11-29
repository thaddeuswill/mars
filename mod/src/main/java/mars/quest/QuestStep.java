package mars.quest;

/** The eight steps of the first survey job, in order (build spec 1.2). */
public enum QuestStep {
  ASK,
  KIT,
  SITE_A,
  SCOOP,
  BENCH_A,
  SITE_B,
  CORE,
  BENCH_B;

  /** 1 to 8, as in the keys {@code quest.step.N}. */
  public int number() {
    return ordinal() + 1;
  }

  public String textKey() {
    return "quest.step." + number();
  }

  /** Lower-case id used in commands and data: ask, kit, site_a, scoop, bench_a, ... */
  public String id() {
    return name().toLowerCase(java.util.Locale.ROOT);
  }

  public static QuestStep of(int number) {
    return values()[number - 1];
  }
}
