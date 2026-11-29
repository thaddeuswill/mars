package mars.story.quest;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * The small payloads of the field UI: the suit air bar (network protocol 5). The result card of
 * protocol 6 left with the merge (protocol 7).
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
}
