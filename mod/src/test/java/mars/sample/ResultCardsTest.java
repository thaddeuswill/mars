package mars.sample;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;
import mars.TestData;
import org.junit.jupiter.api.Test;

/** One result card per material, in plain words (spec 4.2; CR-T1 to CR-T8, CR-F9). */
class ResultCardsTest {
  private static JsonObject lang() throws Exception {
    return JsonParser.parseString(
            Files.readString(
                TestData.pack().resolve("assets/mars/lang/en_us.json"), StandardCharsets.UTF_8))
        .getAsJsonObject();
  }

  private static int words(String s) {
    return s.trim().split("\\s+").length;
  }

  @Test
  void everyMaterialHasANameATitleATextAndANextLine() throws Exception {
    JsonObject l = lang();
    Set<String> titles = new HashSet<>();
    for (SampleMaterial m : SampleMaterial.values()) {
      for (String k :
          new String[] {
            ResultCards.nameKey(m),
            ResultCards.titleKey(m),
            ResultCards.textKey(m),
            ResultCards.nextKey(m)
          }) {
        assertTrue(l.has(k), "missing " + k);
        assertTrue(!l.get(k).getAsString().isBlank(), k + " is blank");
      }
      assertTrue(titles.add(l.get(ResultCards.titleKey(m)).getAsString()), "titles differ");
    }
  }

  @Test
  void cardsAreShortAndShortSentencedAndStartTheNextLineWithNext() throws Exception {
    JsonObject l = lang();
    for (SampleMaterial m : SampleMaterial.values()) {
      String text = l.get(ResultCards.textKey(m)).getAsString();
      assertTrue(words(text) <= 38, m.id() + " card has " + words(text) + " words (spec: 38)");
      for (String sentence : text.split("(?<=[.!?])\\s+")) {
        assertTrue(words(sentence) <= 16, m.id() + ": " + sentence);
      }
      assertTrue(l.get(ResultCards.nextKey(m)).getAsString().startsWith("Next: "), m.id());
    }
  }

  @Test
  void cardsNameNoGasAndMakeNoPredictions() throws Exception {
    // CR-F9: a card must not give away a forecast answer.
    Pattern forbidden =
        Pattern.compile(
            "CO2|carbon dioxide|\\bO2\\b|oxygen|nitrogen|kPa|pressure|temperature|degrees|storm|forecast|will (rise|fall|grow)",
            Pattern.CASE_INSENSITIVE);
    JsonObject l = lang();
    for (var e : l.entrySet()) {
      if (e.getKey().startsWith("sample.") || e.getKey().startsWith("item.mars.sample")) {
        assertTrue(
            !forbidden.matcher(e.getValue().getAsString()).find(),
            e.getKey() + " names a gas or predicts: " + e.getValue().getAsString());
      }
    }
  }

  @Test
  void textUsesUsSpellingAndTheWordSurveySample() throws Exception {
    JsonObject l = lang();
    Pattern british =
        Pattern.compile("analyse|colour|grey|metre|labelled|centre", Pattern.CASE_INSENSITIVE);
    for (var e : l.entrySet()) {
      if (e.getKey().startsWith("sample.") || e.getKey().startsWith("item.mars.sample")) {
        assertTrue(!british.matcher(e.getValue().getAsString()).find(), e.getKey());
      }
    }
    assertEquals("Survey Sample", l.get("item.mars.sample").getAsString());
    assertTrue(l.get("sample.taken").getAsString().contains("Survey sample"));
    assertTrue(l.get("item.mars.sample.game").getAsString().contains("survey sample"));
  }

  @Test
  void theSoilCardNamesTheColdBankDirectionWithTwoArguments() throws Exception {
    String next =
        lang().get(ResultCards.nextKey(SampleMaterial.REGOLITH_BESIDE_BASALT)).getAsString();
    assertTrue(next.contains("%1$s") && next.contains("%2$s"), next);
    assertNotEquals(
        lang().get(ResultCards.textKey(SampleMaterial.LOOSE_REGOLITH)),
        lang().get(ResultCards.textKey(SampleMaterial.BASALT_CHIP)));
  }

  @Test
  void everyDirectionPointHasAWord() throws Exception {
    JsonObject l = lang();
    for (String p : SiteDirection.POINTS) {
      assertTrue(l.has("sample.dir." + p), p);
    }
    assertEquals(8, SiteDirection.POINTS.length);
  }

  @Test
  void theBenchTooltipCarriesTheRealIdeaLabel() throws Exception {
    JsonObject l = lang();
    assertTrue(
        l.get("block.mars.sample_bench.tooltip")
            .getAsString()
            .startsWith("Game-sized version of a real idea"));
    assertTrue(
        l.get("sample.card.real").getAsString().startsWith("Game-sized version of a real idea"));
  }
}
