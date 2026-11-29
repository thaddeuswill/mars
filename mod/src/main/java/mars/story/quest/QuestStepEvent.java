package mars.story.quest;

import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.Event;

/**
 * What the survey job did, posted on the NeoForge bus so the learning log (Codex, {@code
 * mars/learning}) can write it without this package knowing the log. {@code type} is one of
 * "quest_step", "quest_skipped", "quest_dry_loop", "quest_finished", "quest_operator"; {@code
 * subject} is the step id or the operator action. Planet level: it names no player.
 */
public class QuestStepEvent extends Event {
  private final ServerLevel level;
  private final String type;
  private final String subject;

  public QuestStepEvent(ServerLevel level, String type, String subject) {
    this.level = level;
    this.type = type;
    this.subject = subject;
  }

  public ServerLevel level() {
    return level;
  }

  public String type() {
    return type;
  }

  public String subject() {
    return subject;
  }
}
