package mars.sample;

/**
 * What the bench keeps about one sample (build spec 3.1). The site is rounded to the nearest 10
 * blocks and the collector is a Keeper number, so the record holds nothing about a person.
 */
public record SampleRecord(String material, int siteX, int siteZ, int sol, int collector) {

  /** Round a coordinate to the nearest 10 blocks (halves round away from zero). */
  public static int roundSite(int v) {
    return (int) (Math.signum(v) * (Math.round(Math.abs(v) / 10.0) * 10L));
  }

  public static SampleRecord of(String material, int x, int z, int sol, int collector) {
    return new SampleRecord(material, roundSite(x), roundSite(z), sol, collector);
  }
}
