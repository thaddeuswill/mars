package mars.suitair;

/** What the counter wants the player told this second. */
public enum Alert {
  NONE,
  /** "Turn back soon." */
  WARN1,
  /** "Turn back now." */
  WARN2,
  /** The tank ran out: recall the player. Said once. */
  EMPTY
}
