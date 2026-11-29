package mars.sample;

/**
 * The bench's result card keys, one card per material (build spec 4.2), pure. The words live in the
 * language file as {@code sample.result.<material>.title|text|next}; a unit test checks that every
 * material has all three and that the text is short and plain.
 */
public final class ResultCards {
  private ResultCards() {}

  public static String titleKey(SampleMaterial m) {
    return "sample.result." + m.id() + ".title";
  }

  public static String textKey(SampleMaterial m) {
    return "sample.result." + m.id() + ".text";
  }

  /**
   * The "where to prospect next" line. It takes the direction and distance as its two arguments.
   */
  public static String nextKey(SampleMaterial m) {
    return "sample.result." + m.id() + ".next";
  }

  /** The short name of a sample's material, for tooltips and chat. */
  public static String nameKey(SampleMaterial m) {
    return "sample.material." + m.id();
  }
}
