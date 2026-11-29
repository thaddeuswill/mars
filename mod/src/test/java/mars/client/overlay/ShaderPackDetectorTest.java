package mars.client.overlay;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

class ShaderPackDetectorTest {
  /** A stand-in for Iris with the same shape: an interface with getInstance() and the boolean. */
  public interface FakeApi {
    boolean[] ANSWER = {false};
    int[] CALLS = {0};

    static FakeApi getInstance() {
      return () -> {
        CALLS[0]++;
        return ANSWER[0];
      };
    }

    boolean isShaderPackInUse();
  }

  @Test
  void falseWhenIrisIsNotOnTheClasspath() {
    assertFalse(new ShaderPackDetector().inUse());
  }

  @Test
  void followsTheApiAndRechecksAboutOnceASecond() {
    AtomicLong clock = new AtomicLong(0);
    ShaderPackDetector d = new ShaderPackDetector(FakeApi.class.getName(), clock::get);
    FakeApi.ANSWER[0] = true;
    FakeApi.CALLS[0] = 0;
    assertTrue(d.inUse());
    FakeApi.ANSWER[0] = false;
    clock.set(500_000_000L);
    assertTrue(d.inUse(), "cached within a second");
    assertTrue(FakeApi.CALLS[0] == 1);
    clock.set(1_100_000_000L);
    assertFalse(d.inUse(), "asked again after a second");
    assertTrue(FakeApi.CALLS[0] == 2);
  }

  @Test
  void aBrokenApiGivesFalse() {
    assertFalse(new ShaderPackDetector("java.lang.String", System::nanoTime).inUse());
  }
}
