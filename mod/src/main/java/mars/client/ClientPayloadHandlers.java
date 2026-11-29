package mars.client;

import mars.monitor.MonitorPayload;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client handlers for server payloads. Only referenced from the registrar, never loaded on a
 * server.
 */
public final class ClientPayloadHandlers {
  private ClientPayloadHandlers() {}

  public static void onMonitor(MonitorPayload payload, IPayloadContext context) {
    Minecraft.getInstance().setScreen(new MonitorScreen(payload.view()));
  }

  public static void onJournal(mars.journal.JournalPayload payload, IPayloadContext context) {
    Minecraft.getInstance().setScreen(new JournalScreen(payload.entries()));
  }

  public static void onSky(mars.sky.SkyPayload payload, IPayloadContext context) {
    mars.client.sky.SkyClient.setTarget(payload.pressureKpa());
    mars.client.sky.SkyClient.setStorm(payload.storm(), payload.haze(), payload.windDeg());
  }

  public static void onLandingPanel(
      mars.story.landing.LandingPayloads.Panel payload, IPayloadContext context) {
    LandingClient.setPanel(payload);
  }

  public static void onLandingIntro(
      mars.story.landing.LandingPayloads.Intro payload, IPayloadContext context) {
    Minecraft.getInstance().setScreen(new LandingIntroScreen());
  }

  public static void onSuitAir(
      mars.story.quest.QuestPayloads.SuitAir payload, IPayloadContext context) {
    SuitAirClient.set(payload);
  }

  public static void onResultCard(
      mars.story.quest.QuestPayloads.ResultCard payload, IPayloadContext context) {
    Minecraft.getInstance().setScreen(new ResultCardScreen(payload));
  }
}
