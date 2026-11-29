package mars.machines.field;

import mars.story.quest.SampleService;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

/**
 * The Sampling Scoop. Right-click loose soil with an empty sample tube in the pack: the tube is
 * filled and becomes a survey sample, the scoop wears one use, and the block stays (build spec
 * 3.2). What counts as a target, and what each target gives, is data ({@code
 * data/mars/samples/yields.json}). Cost: one tag check on a click; a 13 x 13 x 13 block look for
 * basalt only when the soil is a target.
 */
public class SampleScoopItem extends FieldItem {
  public SampleScoopItem(Properties properties) {
    super("sample_scoop", properties);
  }

  @Override
  public InteractionResult useOn(UseOnContext context) {
    if (context.getPlayer() instanceof ServerPlayer p) {
      return SampleService.useTool(
          p,
          context.getLevel(),
          context.getClickedPos(),
          context.getItemInHand(),
          context.getHand(),
          mars.sample.YieldRules.Tool.SCOOP);
    }
    // The server decides; it swings the arm when a sample is made.
    return InteractionResult.PASS;
  }
}
