package mars.client.overlay;

import java.lang.reflect.Method;
import java.util.function.LongSupplier;

/**
 * Asks Iris whether a shader pack is running, without a compile-time dependency. Iris publishes
 * {@code net.irisshaders.iris.api.v0.IrisApi} (an interface) with the static {@code getInstance()}
 * and {@code boolean isShaderPackInUse()} (read from the Iris source, branch 1.21.1, file {@code
 * common/src/api/java/net/irisshaders/iris/api/v0/IrisApi.java}). We call them by reflection. Any
 * failure, including Iris not being installed, gives false. The answer is cached and asked again
 * about once a second.
 *
 * <p>Cost: a reflective call at most once per second; a field read otherwise.
 */
public final class ShaderPackDetector {
  static final String API_CLASS = "net.irisshaders.iris.api.v0.IrisApi";
  static final long RECHECK_NANOS = 1_000_000_000L;

  private final String apiClass;
  private final LongSupplier clock;
  private boolean resolved;
  private Method getInstance;
  private Method inUse;
  private boolean cached;
  private long lastCheck;
  private boolean everChecked;

  public ShaderPackDetector() {
    this(API_CLASS, System::nanoTime);
  }

  /** For tests: another class name and a fake clock. */
  ShaderPackDetector(String apiClass, LongSupplier clock) {
    this.apiClass = apiClass;
    this.clock = clock;
  }

  /** True when a shader pack is rendering. Re-asked at most once a second. */
  public boolean inUse() {
    long now = clock.getAsLong();
    if (everChecked && now - lastCheck < RECHECK_NANOS) {
      return cached;
    }
    everChecked = true;
    lastCheck = now;
    cached = probe();
    return cached;
  }

  private boolean probe() {
    try {
      if (!resolved) {
        resolved = true; // resolve once; a missing class stays missing for this session
        Class<?> api = Class.forName(apiClass);
        getInstance = api.getMethod("getInstance");
        inUse = api.getMethod("isShaderPackInUse");
      }
      if (getInstance == null || inUse == null) {
        return false;
      }
      return Boolean.TRUE.equals(inUse.invoke(getInstance.invoke(null)));
    } catch (Throwable t) { // NOSONAR: absent or changed API must never crash the client
      return false;
    }
  }
}
