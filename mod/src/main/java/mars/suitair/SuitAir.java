package mars.suitair;

/**
 * One player's short-trip suit air (build spec 2.3), pure. It counts down only while the player is
 * outside, warns when the air left is close to the walk home, and says EMPTY once when it reaches
 * zero. The warning levels are shapes plus text in the HUD, never colour alone. A level repeats
 * after {@code repeatAfterSeconds} while it holds.
 *
 * <p>Cost: a handful of doubles; one call per player per second.
 */
public final class SuitAir {
  public enum Level {
    NONE,
    WARN1,
    WARN2
  }

  private double capacity;
  private double secondsLeft;
  private Level level = Level.NONE;
  private double sinceAlert;
  private boolean emptySaid;

  /** A full tank of {@code capacitySeconds}. */
  public SuitAir(double capacitySeconds) {
    refill(capacitySeconds);
  }

  public record Saved(double capacity, double secondsLeft) {}

  public Saved toSaved() {
    return new Saved(capacity, secondsLeft);
  }

  public static SuitAir fromSaved(Saved s) {
    SuitAir a = new SuitAir(Math.max(1.0, s.capacity()));
    a.secondsLeft = Math.max(0.0, Math.min(a.capacity, s.secondsLeft()));
    a.emptySaid = a.secondsLeft <= 0.0;
    return a;
  }

  public double secondsLeft() {
    return secondsLeft;
  }

  public double capacity() {
    return capacity;
  }

  public Level level() {
    return level;
  }

  public boolean empty() {
    return secondsLeft <= 0.0;
  }

  /** Fill the tank to a size (a refill at the habitat, or a new tier). */
  public void refill(double capacitySeconds) {
    capacity = capacitySeconds;
    secondsLeft = capacitySeconds;
    level = Level.NONE;
    sinceAlert = 0.0;
    emptySaid = false;
  }

  /** After an emergency recall: a small amount of air, warnings reset. */
  public void recall(double seconds) {
    secondsLeft = Math.min(capacity, seconds);
    level = Level.NONE;
    sinceAlert = 0.0;
    emptySaid = false;
  }

  /**
   * Advance by {@code dt} seconds. {@code homeBlocks} is the walking distance to the nearest home
   * airlock. Returns what to tell the player now.
   */
  public Alert tick(boolean outside, double dt, double homeBlocks, SuitAirParams p) {
    if (!outside) {
      level = Level.NONE;
      sinceAlert = 0.0;
      return Alert.NONE;
    }
    secondsLeft = Math.max(0.0, secondsLeft - dt);
    sinceAlert += dt;
    if (secondsLeft <= 0.0) {
      level = Level.WARN2;
      if (!emptySaid) {
        emptySaid = true;
        return Alert.EMPTY;
      }
      return Alert.NONE;
    }
    double home = p.homeSeconds(homeBlocks);
    Level now =
        secondsLeft <= p.warn2At(home)
            ? Level.WARN2
            : secondsLeft <= p.warn1At(home) ? Level.WARN1 : Level.NONE;
    boolean rose = now.ordinal() > level.ordinal();
    boolean repeat = now != Level.NONE && now == level && sinceAlert >= p.repeatAfterSeconds();
    level = now;
    if (rose || repeat) {
      sinceAlert = 0.0;
      return now == Level.WARN2 ? Alert.WARN2 : Alert.WARN1;
    }
    return Alert.NONE;
  }
}
