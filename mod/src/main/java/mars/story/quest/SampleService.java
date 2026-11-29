package mars.story.quest;

import java.util.HashSet;
import java.util.Set;
import mars.hull.StarterDome;
import mars.landing.Step;
import mars.landing.Targets;
import mars.machines.MarsMachines;
import mars.machines.field.FieldComponents;
import mars.machines.field.SampleData;
import mars.planets.PlanetManager;
import mars.quest.QuestDef;
import mars.quest.QuestEvent;
import mars.quest.QuestRules;
import mars.quest.QuestState;
import mars.quest.QuestStep;
import mars.sample.ResultCards;
import mars.sample.SampleMaterial;
import mars.sample.SampleRecord;
import mars.sample.SiteDirection;
import mars.sample.YieldRules;
import mars.story.landing.LandingService;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Survey samples in the world (build spec 3 and 4): the scoop and the hammer fill a tube, and
 * Hana's bench reads it. The pure rules are {@link YieldRules} and {@link QuestRules}; this class
 * is the Minecraft side. Samples are evidence: nothing here reads or writes a Planetary Index
 * value. Cost: per use, one saved-data lookup; the 13 x 13 x 13 look for basalt runs only when the
 * clicked block is a scoop target.
 */
public final class SampleService {
  private SampleService() {}

  // ---- where things are ----

  /** The dome's north-west floor corner; where a dome would stand on a world that has none. */
  public static BlockPos domeCorner(ServerLevel level) {
    BlockPos o = StarterDome.data(level).origin();
    return o != null
        ? o
        : new BlockPos(
            StarterDome.ARRIVAL_X - mars.dome.DomeTemplate.SPAWN_X,
            0,
            StarterDome.ARRIVAL_Z - mars.dome.DomeTemplate.SPAWN_Z);
  }

  /** The home airlock's outer door, on the ground: {x, z}. Samples are located from here. */
  public static int[] airlock(ServerLevel level) {
    BlockPos c = domeCorner(level);
    int[] t = Targets.of(Step.AIRLOCK);
    return new int[] {c.getX() + t[0], c.getZ() + t[2]};
  }

  /** A survey site's centre in the world (x, z; y is 0). */
  public static BlockPos siteWorld(ServerLevel level, QuestDef.Site site) {
    BlockPos c = domeCorner(level);
    return new BlockPos(c.getX() + site.dx(), 0, c.getZ() + site.dz());
  }

  /** The whole sol now: the first sol is 1. */
  public static int sol(ServerLevel level) {
    return (int) Math.floor(PlanetManager.data(level).sim().model().sols()) + 1;
  }

  /** Direction word key suffix and distance from the airlock to a site: {point, blocks}. */
  public static Object[] heading(ServerLevel level, String siteId) {
    var site = QuestDefinitions.require().quest().site(siteId);
    if (site == null) {
      return new Object[] {"north", 0};
    }
    BlockPos w = siteWorld(level, site);
    int[] a = airlock(level);
    double dx = w.getX() - a[0];
    double dz = w.getZ() - a[1];
    return new Object[] {SiteDirection.point(dx, dz), SiteDirection.distance(dx, dz)};
  }

  /** BELL tells the player where Site A is (the words, not a map marker). */
  public static void tellSiteA(ServerPlayer p) {
    Object[] h = heading(p.serverLevel(), "site_a");
    p.sendSystemMessage(
        LandingService.bell(
            Component.translatable(
                "quest.bell.site_a", Component.translatable("sample.dir." + h[0]), h[1])));
  }

  // ---- taking a sample ----

  private static TagKey<Block> tag(String category) {
    return TagKey.create(
        Registries.BLOCK,
        ResourceLocation.fromNamespaceAndPath("mars", YieldRules.tagName(category)));
  }

  static Set<String> categories(YieldRules rules, BlockState state) {
    Set<String> out = new HashSet<>();
    for (String c : rules.categories()) {
      if (state.is(tag(c))) {
        out.add(c);
      }
    }
    return out;
  }

  private static boolean near(Level level, BlockPos pos, String category, int radius) {
    TagKey<Block> t = tag(category);
    for (BlockPos q :
        BlockPos.betweenClosed(
            pos.offset(-radius, -radius, -radius), pos.offset(radius, radius, radius))) {
      if (level.getBlockState(q).is(t)) {
        return true;
      }
    }
    return false;
  }

  public static int carried(ServerPlayer p) {
    return FieldKit.count(p, MarsMachines.SAMPLE.get());
  }

  private static void say(ServerPlayer p, String key) {
    p.displayClientMessage(Component.translatable(key), true);
  }

  /**
   * A player used the scoop or the hammer on a block. Returns PASS when the block is not a sampling
   * target for this tool (the item then behaves as before), CONSUME when it was one (a sample, or a
   * line that says why not).
   */
  public static InteractionResult useTool(
      ServerPlayer p,
      Level level,
      BlockPos pos,
      ItemStack tool,
      InteractionHand hand,
      YieldRules.Tool kind) {
    if (!(level instanceof ServerLevel sl) || !QuestDefinitions.isLoaded()) {
      return InteractionResult.PASS;
    }
    YieldRules rules = QuestDefinitions.require().yields();
    BlockState state = level.getBlockState(pos);
    Set<String> cats = categories(rules, state);
    if (cats.isEmpty()) {
      return InteractionResult.PASS;
    }
    boolean open = level.getBlockState(pos.above()).isAir();
    YieldRules.Decision d =
        rules.decide(kind, cats, c -> near(level, pos, c, rules.basaltRadius()), open);
    switch (d.kind()) {
      case NOTHING -> {
        return InteractionResult.PASS;
      }
      case HINT -> {
        say(p, d.hintKey());
        return InteractionResult.CONSUME;
      }
      default -> {}
    }
    if (!PlanetManager.isPlanet(sl)) {
      say(p, "sample.refuse.planet");
      return InteractionResult.CONSUME;
    }
    if (FieldKit.count(p, MarsMachines.SAMPLE_TUBE.get()) < 1) {
      say(p, "sample.refuse.no_tube");
      return InteractionResult.CONSUME;
    }
    if (carried(p) >= rules.maxCarried()) {
      say(p, "sample.refuse.full");
      return InteractionResult.CONSUME;
    }
    collect(sl, p, pos, state, d.material(), tool, hand);
    return InteractionResult.CONSUME;
  }

  /** Fill one tube: the tube becomes a survey sample, the tool wears one use. Public for tests. */
  public static ItemStack collect(
      ServerLevel level,
      ServerPlayer p,
      BlockPos pos,
      BlockState state,
      SampleMaterial material,
      ItemStack tool,
      InteractionHand hand) {
    SurveyData sd = SurveyData.get(level);
    int keeper = sd.keeperNumber(p.getUUID());
    int sol = sol(level);
    int[] a = airlock(level);
    int east = SampleRecord.roundSite(pos.getX() - a[0]);
    int south = SampleRecord.roundSite(pos.getZ() - a[1]);
    var siteA = QuestDefinitions.require().quest().site("site_a");
    BlockPos centre = siteA == null ? null : siteWorld(level, siteA);
    boolean atSiteA =
        centre != null
            && Math.hypot(pos.getX() - centre.getX(), pos.getZ() - centre.getZ()) <= siteA.radius();
    SampleData data =
        new SampleData(
            material.id(),
            east,
            south,
            sol,
            keeper,
            level.dimension().location().toString(),
            atSiteA ? "site_a" : "");
    ItemStack sample = new ItemStack(MarsMachines.SAMPLE.get());
    sample.set(FieldComponents.SAMPLE.get(), data);
    removeOneTube(p);
    ItemHandlerHelper.giveItemToPlayer(p, sample.copy());
    tool.hurtAndBreak(1, p, LivingEntity.getSlotForHand(hand));
    p.swing(hand, true);
    level.playSound(
        null,
        pos,
        state.getSoundType().getBreakSound(),
        net.minecraft.sounds.SoundSource.PLAYERS,
        0.8f,
        1.1f);
    p.displayClientMessage(
        Component.translatable(
            "sample.taken", Component.translatable(ResultCards.nameKey(material))),
        true);
    NeoForge.EVENT_BUS.post(
        new SampleEvent(level, "sample_collected", material.id(), east, south, sol, keeper));
    QuestService.apply(level, QuestEvent.of(QuestEvent.Kind.SAMPLED, material.id(), keeper, sol));
    return sample;
  }

  private static void removeOneTube(ServerPlayer p) {
    var inv = p.getInventory();
    for (int i = 0; i < inv.getContainerSize(); i++) {
      ItemStack s = inv.getItem(i);
      if (s.is(MarsMachines.SAMPLE_TUBE.get())) {
        s.shrink(1);
        return;
      }
    }
  }

  // ---- the bench ----

  /** What the bench did, for tests and messages. */
  public enum BenchResult {
    /** Not a planet, or the data is not loaded. */
    IGNORED,
    /** The job has not reached the bench step; nothing was taken. */
    NOT_READY,
    /** The sample came from another planet; nothing was taken. */
    OTHER_PLANET,
    /** The label could not be read; nothing was taken. */
    UNREADABLE,
    /** A sample was read, kept as a result and shown as a card. */
    ANALYSED,
    /** The last result card was shown again. */
    REPEATED,
    /** Empty hand and no result yet. */
    EMPTY
  }

  /** The bench clicked with {@code held} (a sample, or empty for the last card). */
  public static BenchResult useBench(ServerPlayer p, ItemStack held) {
    ServerLevel level = p.serverLevel();
    if (!PlanetManager.isPlanet(level) || !QuestDefinitions.isLoaded()) {
      return BenchResult.IGNORED;
    }
    SampleData data = held.isEmpty() ? null : held.get(FieldComponents.SAMPLE.get());
    QuestState q = SurveyData.get(level).quest();
    if (data == null) {
      var results = q.results();
      if (results.isEmpty()) {
        say(p, "sample.bench.empty");
        return BenchResult.EMPTY;
      }
      var last = results.get(results.size() - 1);
      SampleMaterial m = SampleMaterial.byId(last.material());
      if (m == null) {
        say(p, "sample.bench.empty");
        return BenchResult.EMPTY;
      }
      showCard(p, m, last.sol(), true);
      return BenchResult.REPEATED;
    }
    if (!QuestRules.benchOpen(q)) {
      p.sendSystemMessage(LandingService.bell(Component.translatable("sample.bench.not_ready")));
      QuestStep a = q.active();
      if (a != null) {
        p.sendSystemMessage(LandingService.bell(QuestService.nextLine(q)));
      }
      return BenchResult.NOT_READY;
    }
    if (!level.dimension().location().toString().equals(data.planet())) {
      p.sendSystemMessage(LandingService.bell(Component.translatable("sample.bench.other_planet")));
      return BenchResult.OTHER_PLANET;
    }
    SampleMaterial m = SampleMaterial.byId(data.material());
    if (m == null) {
      p.sendSystemMessage(LandingService.bell(Component.translatable("sample.bench.unreadable")));
      return BenchResult.UNREADABLE;
    }
    held.shrink(1);
    NeoForge.EVENT_BUS.post(
        new SampleEvent(
            level,
            "sample_analysed",
            m.id(),
            data.east(),
            data.south(),
            data.sol(),
            data.collector()));
    p.sendSystemMessage(
        LandingService.bell(
            Component.translatable(
                "sample.bench.result_saved", Component.translatable(ResultCards.nameKey(m)))));
    QuestService.apply(
        level, QuestEvent.of(QuestEvent.Kind.ANALYSED, m.id(), data.collector(), data.sol()));
    LandingService.firePlanet(level, "sample:" + m.id());
    showCard(p, m, data.sol(), false);
    return BenchResult.ANALYSED;
  }

  private static void showCard(ServerPlayer p, SampleMaterial m, int sol, boolean again) {
    Object[] h = heading(p.serverLevel(), "site_b1");
    PacketDistributor.sendToPlayer(
        p, new QuestPayloads.ResultCard(m.id(), sol, (String) h[0], (Integer) h[1], again));
  }
}
