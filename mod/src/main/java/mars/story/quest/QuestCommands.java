package mars.story.quest;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import mars.planets.PlanetManager;
import mars.quest.QuestEvent;
import mars.quest.QuestState;
import mars.quest.QuestStep;
import mars.sample.SampleMaterial;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * {@code /mars quest status|kit|skip_step|air} for any player; {@code set <n>}, {@code reset},
 * {@code event <kind> [material]} and {@code air set <seconds>} for operators (permission level 2).
 * Operator actions are logged on the server without any player name (QuestService) and posted as
 * {@link QuestStepEvent}.
 */
public final class QuestCommands {
  private QuestCommands() {}

  public static void register(RegisterCommandsEvent event) {
    event
        .getDispatcher()
        .register(
            Commands.literal("mars")
                .then(
                    Commands.literal("quest")
                        .then(Commands.literal("status").executes(QuestCommands::status))
                        .then(Commands.literal("kit").executes(QuestCommands::kit))
                        .then(Commands.literal("skip_step").executes(QuestCommands::skip))
                        .then(
                            Commands.literal("set")
                                .requires(s -> s.hasPermission(2))
                                .then(
                                    Commands.argument("n", IntegerArgumentType.integer(1, 8))
                                        .executes(QuestCommands::set)))
                        .then(
                            Commands.literal("reset")
                                .requires(s -> s.hasPermission(2))
                                .executes(QuestCommands::reset))
                        .then(
                            Commands.literal("event")
                                .requires(s -> s.hasPermission(2))
                                .then(
                                    Commands.argument("kind", StringArgumentType.word())
                                        .executes(c -> post(c, ""))
                                        .then(
                                            Commands.argument("material", StringArgumentType.word())
                                                .executes(
                                                    c ->
                                                        post(
                                                            c,
                                                            StringArgumentType.getString(
                                                                c, "material"))))))
                        .then(
                            Commands.literal("air")
                                .executes(QuestCommands::air)
                                .then(
                                    Commands.literal("set")
                                        .requires(s -> s.hasPermission(2))
                                        .then(
                                            Commands.argument(
                                                    "seconds", IntegerArgumentType.integer(0, 3600))
                                                .executes(QuestCommands::airSet))))));
  }

  private static ServerPlayer planetPlayer(CommandContext<CommandSourceStack> c) {
    ServerPlayer p = c.getSource().getPlayer();
    if (p == null || !PlanetManager.isPlanet(p.serverLevel()) || !QuestDefinitions.isLoaded()) {
      c.getSource().sendFailure(Component.translatable("landing.command.no_planet"));
      return null;
    }
    return p;
  }

  private static int status(CommandContext<CommandSourceStack> c) {
    ServerPlayer p = planetPlayer(c);
    if (p == null) {
      return 0;
    }
    QuestState q = QuestService.data(p.serverLevel()).quest();
    var def = QuestDefinitions.require().quest();
    StringBuilder sb = new StringBuilder("Survey job: [");
    for (QuestStep s : QuestStep.values()) {
      sb.append(q.status(s).name().charAt(0));
    }
    QuestStep a = q.active();
    sb.append("] landing ")
        .append(q.landingDone() ? "over" : "running")
        .append(", active ")
        .append(a == null ? "none (finished)" : a.number() + " " + a.id())
        .append(", core attempt ")
        .append(q.attempt(def))
        .append(" of ")
        .append(def.maxAttempts())
        .append(", ice flag ")
        .append(q.iceFlagRevealed(def))
        .append(", ice confirmed ")
        .append(q.iceConfirmed());
    c.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
    return 1;
  }

  private static int kit(CommandContext<CommandSourceStack> c) {
    ServerPlayer p = planetPlayer(c);
    if (p == null) {
      return 0;
    }
    FieldKit.issue(p, c.getSource().hasPermission(2));
    return 1;
  }

  private static int skip(CommandContext<CommandSourceStack> c) {
    ServerPlayer p = planetPlayer(c);
    if (p == null) {
      return 0;
    }
    QuestStep s = QuestService.skipStep(p);
    c.getSource()
        .sendSuccess(
            () -> Component.literal(s == null ? "Nothing to skip." : "Skipped step " + s.id()),
            false);
    return s == null ? 0 : 1;
  }

  private static int set(CommandContext<CommandSourceStack> c) {
    ServerPlayer p = planetPlayer(c);
    if (p == null) {
      return 0;
    }
    QuestStep step = QuestStep.of(IntegerArgumentType.getInteger(c, "n"));
    QuestService.setStep(p.serverLevel(), step);
    c.getSource().sendSuccess(() -> Component.literal("Survey job set to step " + step.id()), true);
    return 1;
  }

  private static int reset(CommandContext<CommandSourceStack> c) {
    ServerPlayer p = planetPlayer(c);
    if (p == null) {
      return 0;
    }
    QuestService.reset(p.serverLevel());
    c.getSource().sendSuccess(() -> Component.literal("Survey job reset"), true);
    return 1;
  }

  private static int post(CommandContext<CommandSourceStack> c, String material) {
    ServerPlayer p = planetPlayer(c);
    if (p == null) {
      return 0;
    }
    String kind = StringArgumentType.getString(c, "kind").toUpperCase(java.util.Locale.ROOT);
    QuestEvent.Kind k;
    try {
      k = QuestEvent.Kind.valueOf(kind);
    } catch (IllegalArgumentException e) {
      c.getSource().sendFailure(Component.literal("Unknown kind " + kind));
      return 0;
    }
    if (!material.isEmpty() && SampleMaterial.byId(material) == null) {
      c.getSource().sendFailure(Component.literal("Unknown material " + material));
      return 0;
    }
    var changes = QuestService.apply(p.serverLevel(), QuestEvent.of(k, material, 0, 0));
    c.getSource()
        .sendSuccess(
            () -> Component.literal("Event " + kind + ": " + changes.size() + " change(s)"), true);
    return changes.size();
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
