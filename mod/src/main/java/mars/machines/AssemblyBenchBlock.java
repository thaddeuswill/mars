package mars.machines;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Assembly Bench (ARCHITECTURE.md 2.28): right-click and a chest-shaped list of buildable parts
 * opens; click one and, if the player carries the counted stacks, they are taken and the part is
 * given. Unpowered: it is a worktable, not a machine, so a blackout never blocks rebuilding. Costs
 * come from {@code data/mars/recipe_costs.json}. Game-sized version of a real idea: crews assemble
 * hardware on a bench (ISS maintenance workbench); the counted-stack menu is a game device. Server
 * side only: the client sees the stock chest screen.
 */
public class AssemblyBenchBlock extends Block {
  private static final Logger LOG = LoggerFactory.getLogger("mars");

  public AssemblyBenchBlock(Properties properties) {
    super(properties);
  }

  @Override
  protected InteractionResult useWithoutItem(
      BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
    if (level.isClientSide || !(player instanceof ServerPlayer sp)) {
      return InteractionResult.SUCCESS;
    }
    BenchCosts costs = load(sp);
    if (costs == null) {
      return InteractionResult.FAIL;
    }
    sp.openMenu(
        new SimpleMenuProvider(
            (id, inv, p) -> new BenchMenu(id, inv, costs, pos),
            Component.translatable("block.mars.assembly_bench")));
    return InteractionResult.CONSUME;
  }

  static BenchCosts load(ServerPlayer player) {
    ResourceLocation file = ResourceLocation.fromNamespaceAndPath("mars", "recipe_costs.json");
    var res = player.server.getResourceManager().getResource(file);
    if (res.isEmpty()) {
      LOG.warn("Bench costs missing: {}", file);
      return null;
    }
    try (Reader r = new InputStreamReader(res.get().open(), StandardCharsets.UTF_8)) {
      return BenchCosts.parse(r, file.toString());
    } catch (Exception e) {
      LOG.warn("Bench costs unreadable: {}", e.toString());
      return null;
    }
  }
}
