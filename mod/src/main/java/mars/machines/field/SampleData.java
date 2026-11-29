package mars.machines.field;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * What a survey sample carries (build spec 3.1): the material id, where it was taken as an offset
 * from the home airlock rounded to 10 blocks (east, south), the sol, the collector's Keeper number
 * (never a name or an account id), the planet it came from, and the named site ("site_a") or empty.
 * There is no free text, so nothing personal can be written on it. The label a player reads is
 * built from these fields in the tooltip.
 */
public record SampleData(
    String material, int east, int south, int sol, int collector, String planet, String site) {

  public static final Codec<SampleData> CODEC =
      RecordCodecBuilder.create(
          i ->
              i.group(
                      Codec.STRING.fieldOf("material").forGetter(SampleData::material),
                      Codec.INT.fieldOf("east").forGetter(SampleData::east),
                      Codec.INT.fieldOf("south").forGetter(SampleData::south),
                      Codec.INT.fieldOf("sol").forGetter(SampleData::sol),
                      Codec.INT.fieldOf("collector").forGetter(SampleData::collector),
                      Codec.STRING.fieldOf("planet").forGetter(SampleData::planet),
                      Codec.STRING.fieldOf("site").forGetter(SampleData::site))
                  .apply(i, SampleData::new));

  public static final StreamCodec<RegistryFriendlyByteBuf, SampleData> STREAM_CODEC =
      StreamCodec.of(
          (buf, d) -> {
            ByteBufCodecs.STRING_UTF8.encode(buf, d.material());
            buf.writeVarInt(d.east());
            buf.writeVarInt(d.south());
            buf.writeVarInt(d.sol());
            buf.writeVarInt(d.collector());
            ByteBufCodecs.STRING_UTF8.encode(buf, d.planet());
            ByteBufCodecs.STRING_UTF8.encode(buf, d.site());
          },
          buf ->
              new SampleData(
                  ByteBufCodecs.STRING_UTF8.decode(buf),
                  buf.readVarInt(),
                  buf.readVarInt(),
                  buf.readVarInt(),
                  buf.readVarInt(),
                  ByteBufCodecs.STRING_UTF8.decode(buf),
                  ByteBufCodecs.STRING_UTF8.decode(buf)));
}
