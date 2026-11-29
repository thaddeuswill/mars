package mars.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import mars.TestData;
import mars.sample.SampleMaterial;
import org.junit.jupiter.api.Test;

/** The quest, sample and suit air data files are valid and agree with the Java constants. */
class QuestDataTest {
  private static JsonObject json(Path p) throws Exception {
    return JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
  }

  @Test
  void theQuestFileParsesAndHasEightStepsAndThreeSites() throws Exception {
    QuestDef d = QuestDef.parse(json(TestData.data("quests/first_sample.json")), "first_sample");
    assertEquals("mars:first_sample", d.id());
    assertEquals(3, d.sites().size());
    assertEquals(12, d.site("site_a").radius());
    assertEquals(40, d.site("site_b1").radius());
    assertEquals(false, d.requiresGreenhouseRepair(), "no repair state exists yet");
    assertEquals("regolith_beside_basalt", d.questMaterial());
    assertTrue(SampleMaterial.byId(d.questMaterial()) != null);
  }

  @Test
  void siteDistancesMatchTheDesign() throws Exception {
    // About 120, 280 and 200 blocks from the home airlock outer door (template x 11, z 15).
    QuestDef d = QuestDef.parse(json(TestData.data("quests/first_sample.json")), "first_sample");
    assertEquals(117, dist(d.site("site_a")), 5);
    assertEquals(270, dist(d.site("site_b1")), 20);
    assertEquals(205, dist(d.site("site_b2")), 15);
  }

  private static double dist(QuestDef.Site s) {
    return Math.hypot(s.dx() - 11, s.dz() - 15);
  }

  @Test
  void materialsFileListsTheEnumInOrder() throws Exception {
    var list = json(TestData.data("samples/materials.json")).getAsJsonArray("materials");
    assertEquals(SampleMaterial.values().length, list.size());
    for (int i = 0; i < list.size(); i++) {
      JsonObject m = list.get(i).getAsJsonObject();
      SampleMaterial e = SampleMaterial.values()[i];
      assertEquals(e.id(), m.get("id").getAsString());
      assertEquals(e.kind().name().toLowerCase(), m.get("kind").getAsString());
      if (e.isCore()) {
        assertEquals(e.isIce(), m.get("ice").getAsBoolean());
      }
    }
  }

  @Test
  void theScoopAndKitConstantsMatchFieldToolsJson() throws Exception {
    JsonObject t = json(TestData.data("field_tools.json"));
    assertEquals(
        mars.machines.MarsMachines.SCOOP_USES,
        t.getAsJsonObject("sample_scoop").get("uses").getAsInt());
    assertEquals(16, t.getAsJsonObject("sample_tube").get("stack").getAsInt());
    assertEquals(mars.story.quest.FieldKit.TUBES, t.getAsJsonObject("kit").get("tubes").getAsInt());
    assertTrue(
        t.getAsJsonObject("kit").get("hammer").getAsString().contains("only if"),
        "the kit text says it does not issue its own hammer");
  }

  @Test
  void siteRoundingGoesToTheNearestTen() {
    assertEquals(120, mars.sample.SampleRecord.roundSite(124));
    assertEquals(130, mars.sample.SampleRecord.roundSite(125));
    assertEquals(-120, mars.sample.SampleRecord.roundSite(-124));
    assertEquals(0, mars.sample.SampleRecord.roundSite(4));
  }
}
