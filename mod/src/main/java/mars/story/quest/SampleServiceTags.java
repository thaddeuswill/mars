package mars.story.quest;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/** The block tags the sampling rules and Site A use (data/mars/tags/block/sample_*.json). */
public final class SampleServiceTags {
  private SampleServiceTags() {}

  public static final TagKey<Block> LOOSE = of("loose");
  public static final TagKey<Block> BASALT = of("basalt");
  public static final TagKey<Block> DURICRUST = of("duricrust");
  public static final TagKey<Block> ICE = of("ice");

  private static TagKey<Block> of(String category) {
    return TagKey.create(
        Registries.BLOCK,
        ResourceLocation.fromNamespaceAndPath("mars", mars.sample.YieldRules.tagName(category)));
  }
}
