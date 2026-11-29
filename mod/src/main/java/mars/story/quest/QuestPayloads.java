package mars.story.quest;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * The small payloads of the survey job's UI. Network protocol 5 added the suit air bar; protocol 6
 * the bench's result card.
 */
public final class QuestPayloads {
  private QuestPayloads() {}

  /**
   * Server to client: the suit air bar. {@code show} false hides it. Seconds are whole numbers;
   * {@code reserve} is where the reserve tick stands on the bar; {@code level} is 0 none, 1 "turn
   * back soon", 2 "turn back now"; {@code home} is the walk home in seconds.
   */
  public record SuitAir(boolean show, int left, int capacity, int reserve, int level, int home)
      implements CustomPacketPayload {
    public static final Type<SuitAir> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath("mars", "suit_air"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SuitAir> CODEC =
        StreamCodec.of(
            (buf, p) -> {
              buf.writeBoolean(p.show());
              buf.writeVarInt(p.left());
              buf.writeVarInt(p.capacity());
              buf.writeVarInt(p.reserve());
              buf.writeVarInt(p.level());
              buf.writeVarInt(p.home());
            },
            buf ->
                new SuitAir(
                    buf.readBoolean(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readVarInt()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
      return TYPE;
    }

    public static SuitAir hidden() {
      return new SuitAir(false, 0, 0, 0, 0, 0);
    }
  }

  /**
   * Server to client: show the bench's result card. All words come from the language file by the
   * material id; the direction word and distance fill the "next" line. {@code again} is true when
   * the card is the last result shown a second time.
   */
  public record ResultCard(String material, int sol, String dir, int dist, boolean again)
      implements CustomPacketPayload {
    public static final Type<ResultCard> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath("mars", "result_card"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ResultCard> CODEC =
        StreamCodec.of(
            (buf, p) -> {
              buf.writeUtf(p.material(), 64);
              buf.writeVarInt(p.sol());
              buf.writeUtf(p.dir(), 16);
              buf.writeVarInt(p.dist());
              buf.writeBoolean(p.again());
            },
            buf ->
                new ResultCard(
                    buf.readUtf(64),
                    buf.readVarInt(),
                    buf.readUtf(16),
                    buf.readVarInt(),
                    buf.readBoolean()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
      return TYPE;
    }
  }
}
