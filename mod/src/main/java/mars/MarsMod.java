package mars;

import mars.planets.TravelCommands;
import mars.selftest.SelfTest;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point of the Mars companion mod. Stage 2 slice 1: Planetary Index saved per planet,
 * Regolith Outgasser, Planetary Monitor.
 */
@Mod(MarsMod.MOD_ID)
public final class MarsMod {
  public static final String MOD_ID = "mars";
  private static final Logger LOG = LoggerFactory.getLogger("mars");

  public MarsMod(IEventBus modBus, ModContainer container) {
    container.registerConfig(ModConfig.Type.SERVER, MarsServerConfig.SPEC);
    SelfTest.installIfEnabled(modBus);
    SelfTest.step("mod_constructed");
    mars.machines.MarsMachines.register(modBus);
    mars.hull.HullBlocks.register(modBus);
    mars.habitat.HabitatBlocks.register(modBus);
    mars.sample.SampleReturn.register(modBus);
    mars.world.MarsTerrainBlocks.register(modBus);
    mars.dimension.MarsWorldgen.register(modBus);
    NeoForge.EVENT_BUS.addListener(TravelCommands::register);
    NeoForge.EVENT_BUS.addListener(mars.admin.IndexCommands::register);
    NeoForge.EVENT_BUS.addListener(mars.planets.PlanetEvents::addReloadListeners);
    NeoForge.EVENT_BUS.addListener(mars.planets.PlanetEvents::onLevelTick);
    NeoForge.EVENT_BUS.addListener(mars.planets.PlanetEvents::onServerStarted);
    NeoForge.EVENT_BUS.addListener(mars.planets.PlanetManager::onChunkLoad);
    NeoForge.EVENT_BUS.addListener(mars.admin.SessionCommands::register);
    NeoForge.EVENT_BUS.addListener(mars.admin.AdminCommands::register);
    NeoForge.EVENT_BUS.addListener(mars.admin.HazardCommands::register);
    NeoForge.EVENT_BUS.addListener(mars.admin.LearningCommands::register);
    NeoForge.EVENT_BUS.addListener(mars.planets.LearningService::onLoggedIn);
    NeoForge.EVENT_BUS.addListener(mars.planets.LearningService::onChangedDimension);
    NeoForge.EVENT_BUS.addListener(mars.planets.GrantEvents::onChangedDimension);
    NeoForge.EVENT_BUS.addListener(mars.planets.GrantEvents::onLoggedIn);
    NeoForge.EVENT_BUS.addListener(mars.sample.SampleReturn::onLogin);
    NeoForge.EVENT_BUS.addListener(mars.sample.SampleReturn::onChangedDimension);
    NeoForge.EVENT_BUS.addListener(mars.sample.SampleReturn::onLanding);
    NeoForge.EVENT_BUS.addListener(mars.sample.SampleReturn::onStorm);
    modBus.addListener(mars.monitor.MonitorNetwork::register);
    NeoForge.EVENT_BUS.register(mars.story.landing.LandingService.class);
    NeoForge.EVENT_BUS.addListener(mars.story.landing.LandingCommands::register);
    NeoForge.EVENT_BUS.register(mars.story.quest.QuestService.class);
    NeoForge.EVENT_BUS.register(mars.story.quest.SuitAirService.class);
    NeoForge.EVENT_BUS.addListener(mars.story.quest.QuestCommands::register);
    NeoForge.EVENT_BUS.addListener(mars.sky.SkySync::onChangedDimension);
    NeoForge.EVENT_BUS.addListener(mars.sky.SkySync::onLoggedIn);
    NeoForge.EVENT_BUS.addListener(mars.sky.SkySync::onRespawn);
    // Client-only sky and fog (slice 6). The class is only touched on a client.
    if (FMLEnvironment.dist.isClient()) {
      mars.client.sky.SkyClient.init(modBus);
      container.registerConfig(ModConfig.Type.CLIENT, mars.client.overlay.ShaderOverlayConfig.SPEC);
      mars.client.overlay.ShaderOverlayClient.init(modBus);
      mars.client.LandingClient.init(modBus);
      mars.client.SuitAirClient.init(modBus);
      mars.client.atmosphere.DustClient.init();
      mars.client.JournalClient.init(modBus);
    }
    // Dev-only screenshot helper: client only, and only with -Dmars.devtools=true.
    if (FMLEnvironment.dist.isClient() && Boolean.getBoolean("mars.devtools")) {
      mars.client.dev.DevTools.init();
    }
    LOG.info("Mars companion mod constructed (stage 2 slice 1)");
  }
}
