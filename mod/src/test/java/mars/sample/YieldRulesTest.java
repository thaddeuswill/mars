package mars.sample;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import mars.TestData;
import mars.sample.YieldRules.Decision;
import mars.sample.YieldRules.Tool;
import org.junit.jupiter.api.Test;

/** Which block gives which survey sample: the pure rules and the shipped data (spec 3.2). */
class YieldRulesTest {
  private static JsonObject json(Path p) throws Exception {
    return JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
  }

  private static YieldRules shipped() throws Exception {
    return YieldRules.parse(json(TestData.data("samples/yields.json")), "yields.json");
  }

  private static Decision scoop(YieldRules r, Set<String> cats, boolean basaltNear) {
    return r.decide(Tool.SCOOP, cats, c -> basaltNear && c.equals("basalt"), true);
  }

  @Test
  void looseSoilBesideBasaltIsTheQuestSampleAndLooseSoilAloneIsTheComparison() throws Exception {
    YieldRules r = shipped();
    Decision beside = scoop(r, Set.of("loose"), true);
    assertEquals(Decision.Kind.SAMPLE, beside.kind());
    assertEquals(SampleMaterial.REGOLITH_BESIDE_BASALT, beside.material());
    Decision alone = scoop(r, Set.of("loose"), false);
    assertEquals(SampleMaterial.LOOSE_REGOLITH, alone.material());
  }

  @Test
  void scoopOnCrustOrIceGivesNoSampleAndSaysWhy() throws Exception {
    YieldRules r = shipped();
    Decision crust = scoop(r, Set.of("duricrust"), true);
    assertEquals(Decision.Kind.HINT, crust.kind());
    assertEquals("quest.bell.hint.scoop_hard", crust.hintKey());
    Decision ice = scoop(r, Set.of("ice"), true);
    assertEquals(Decision.Kind.HINT, ice.kind());
    assertEquals("quest.bell.hint.scoop_ice", ice.hintKey());
  }

  @Test
  void hammerTakesChipsFromBareRockOnly() throws Exception {
    YieldRules r = shipped();
    Decision bare = r.decide(Tool.HAMMER, Set.of("basalt"), c -> false, true);
    assertEquals(SampleMaterial.BASALT_CHIP, bare.material());
    Decision covered = r.decide(Tool.HAMMER, Set.of("basalt"), c -> false, false);
    assertEquals(Decision.Kind.NOTHING, covered.kind(), "rock under another block is not bare");
    Decision crust = r.decide(Tool.HAMMER, Set.of("duricrust"), c -> false, false);
    assertEquals(SampleMaterial.DURICRUST_CHIP, crust.material());
    assertEquals(
        Decision.Kind.NOTHING,
        r.decide(Tool.HAMMER, Set.of("loose"), c -> true, true).kind(),
        "a hammer on loose soil is just a hammer");
  }

  @Test
  void aBlockOutsideEveryCategoryIsNotATarget() throws Exception {
    assertEquals(Decision.Kind.NOTHING, scoop(shipped(), Set.of(), true).kind());
  }

  @Test
  void theNearCheckIsAskedOnlyWhenTheRuleNeedsIt() throws Exception {
    int[] asked = {0};
    shipped()
        .decide(
            Tool.HAMMER,
            Set.of("duricrust"),
            c -> {
              asked[0]++;
              return false;
            },
            true);
    assertEquals(0, asked[0]);
  }

  @Test
  void shippedDataHasEveryTagAndEveryMaterialIsReachableOrReserved() throws Exception {
    YieldRules r = shipped();
    assertEquals(6, r.basaltRadius());
    assertEquals(8, r.maxCarried());
    for (String c : r.categories()) {
      Path tag = TestData.data("tags/block/" + YieldRules.tagName(c) + ".json");
      assertTrue(Files.exists(tag), "missing block tag file for category " + c);
      assertFalse(json(tag).getAsJsonArray("values").isEmpty(), c + " tag is empty");
    }
    // The materials the rules can give: the four surface ones. The two cores are slice S4.
    Set<String> given = new java.util.HashSet<>();
    r.rules().forEach(x -> given.add(x.material() == null ? "" : x.material()));
    for (SampleMaterial m : SampleMaterial.values()) {
      assertEquals(!m.isCore(), given.contains(m.id()), m.id());
    }
  }

  @Test
  void theCategoriesTagsNameRealBlocks() throws Exception {
    // Each mars: block named in a tag must be a block the mod registers (checked by text here).
    String terrain =
        Files.readString(
            Path.of("src/main/java/mars/world/MarsTerrainBlocks.java"), StandardCharsets.UTF_8);
    for (String c : shipped().categories()) {
      for (var v :
          json(TestData.data("tags/block/" + YieldRules.tagName(c) + ".json"))
              .getAsJsonArray("values")) {
        String id = v.getAsString();
        if (id.startsWith("mars:")) {
          assertTrue(
              terrain.contains("\"" + id.substring(5) + "\""), id + " is not a terrain block");
        }
      }
    }
  }

  @Test
  void badDataIsRefusedWithAClearMessage() {
    JsonObject o =
        JsonParser.parseString(
                "{\"basalt_radius\":6,\"max_carried\":8,\"rules\":[{\"tool\":\"scoop\",\"target\":\"loose\"}]}")
            .getAsJsonObject();
    IllegalStateException e =
        assertThrows(IllegalStateException.class, () -> YieldRules.parse(o, "x.json"));
    assertTrue(e.getMessage().contains("material or a hint"));
    JsonObject bad =
        JsonParser.parseString(
                "{\"basalt_radius\":6,\"max_carried\":8,\"rules\":[{\"tool\":\"scoop\",\"target\":\"loose\",\"material\":\"gold\"}]}")
            .getAsJsonObject();
    assertThrows(IllegalStateException.class, () -> YieldRules.parse(bad, "x.json"));
  }
}
