package mars.machines;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

/**
 * Rock Hammer: the first field tool (docs/science/field-tools.md, Apollo geology hammer, VERIFIED
 * NTRS 20110007961). A pickaxe-class tool of the stone tier, so it mines the six {@code
 * needs_stone_tool} blocks and keeps the iron-tier {@code magnetic_ore} for the later drill. The
 * game-sized part is the wear: a real hammer does not break. {@link #USES} is mirrored in {@code
 * data/mars/field_tools.json}, and a unit test compares the two. Durability and repair are
 * INVENTED.
 */
public class RockHammerItem extends PickaxeItem {
  /** Uses before it breaks (INVENTED; data/mars/field_tools.json). */
  public static final int USES = 120;

  /** The stone tier with the hammer's own wear. */
  public static final Tier TIER =
      new Tier() {
        @Override
        public int getUses() {
          return USES;
        }

        @Override
        public float getSpeed() {
          return 3.0f;
        }

        @Override
        public float getAttackDamageBonus() {
          return 0.0f;
        }

        @Override
        public TagKey<Block> getIncorrectBlocksForDrops() {
          return BlockTags.INCORRECT_FOR_STONE_TOOL;
        }

        @Override
        public int getEnchantmentValue() {
          return 5;
        }

        @Override
        public Ingredient getRepairIngredient() {
          return Ingredient.of(net.minecraft.world.item.Items.IRON_INGOT);
        }
      };

  public RockHammerItem() {
    super(TIER, new Item.Properties().attributes(createAttributes(TIER, 1.0f, -2.8f)));
  }

  /**
   * Right-click bare basalt or crust with an empty sample tube in the pack: a chip goes in the tube
   * (build spec 3.2). Breaking the block still drops the block as before; only this use makes a
   * survey sample.
   */
  @Override
  public net.minecraft.world.InteractionResult useOn(
      net.minecraft.world.item.context.UseOnContext context) {
    if (context.getPlayer() instanceof net.minecraft.server.level.ServerPlayer p) {
      return mars.story.quest.SampleService.useTool(
          p,
          context.getLevel(),
          context.getClickedPos(),
          context.getItemInHand(),
          context.getHand(),
          mars.sample.YieldRules.Tool.HAMMER);
    }
    return net.minecraft.world.InteractionResult.PASS;
  }

  @Override
  public void appendHoverText(
      net.minecraft.world.item.ItemStack stack,
      Item.TooltipContext context,
      java.util.List<net.minecraft.network.chat.Component> tooltip,
      net.minecraft.world.item.TooltipFlag flag) {
    tooltip.add(
        net.minecraft.network.chat.Component.translatable("item.mars.rock_hammer.tooltip")
            .withStyle(net.minecraft.ChatFormatting.GRAY));
    tooltip.add(
        net.minecraft.network.chat.Component.translatable("item.mars.rock_hammer.sample")
            .withStyle(net.minecraft.ChatFormatting.GRAY));
  }
}
