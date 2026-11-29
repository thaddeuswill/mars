package mars.story.quest;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import mars.planets.PlanetManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * {@code /mars suitair} shows the player's suit air; {@code /mars suitair set <seconds>} is for
 * operators (permission level 2). The sample return has its own commands in {@code mars.sample}'s
 * owner (none yet); the survey-job commands of slices S1 to S3 left with the merge.
 */
public final class QuestCommands {
  private QuestCommands() {}

  public static void register(RegisterCommandsEvent event) {
    event
        .getDispatcher()
        .register(
            Commands.literal("mars")
                .then(
                    Commands.literal("suitair")
                        .executes(QuestCommands::air)
                        .then(
                            Commands.literal("set")
                                .requires(s -> s.hasPermission(2))
                                .then(
                                    Commands.argument(
                                            "seconds", IntegerArgumentType.integer(0, 3600))
                                        .executes(QuestCommands::airSet)))));
  }

  private static ServerPlayer planetPlayer(CommandContext<CommandSourceStack> c) {
    ServerPlayer p = c.getSource().getPlayer();
    if (p == null || !PlanetManager.isPlanet(p.serverLevel()) || !QuestDefinitions.isLoaded()) {
      c.getSource().sendFailure(Component.translatable("landing.command.no_planet"));
      return null;
    }
    return p;
  }

  private static int air(CommandContext<CommandSourceStack> c) {
    ServerPlayer p = planetPlayer(c);
    if (p == null) {
      return 0;
    }
    var a = SuitAirService.air(p);
    c.getSource()
        .sendSuccess(
            () ->
                Component.literal(
                    "Suit air "
                        + Math.round(a.secondsLeft())
                        + " of "
                        + Math.round(a.capacity())
                        + " s"),
            false);
    return 1;
  }

  private static int airSet(CommandContext<CommandSourceStack> c) {
    ServerPlayer p = planetPlayer(c);
    if (p == null) {
      return 0;
    }
    var a = SuitAirService.air(p);
    int s = IntegerArgumentType.getInteger(c, "seconds");
    a.recall(Math.min(s, a.capacity()));
    QuestService.data(p.serverLevel()).setDirty();
    c.getSource().sendSuccess(() -> Component.literal("Suit air set to " + s + " s"), true);
    return 1;
  }
}
