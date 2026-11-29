package mars.machines.field;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The data components of the field items: {@code mars:sample}. */
public final class FieldComponents {
  private FieldComponents() {}

  public static final DeferredRegister.DataComponents COMPONENTS =
      DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, "mars");

  public static final DeferredHolder<DataComponentType<?>, DataComponentType<SampleData>> SAMPLE =
      COMPONENTS.registerComponentType(
          "sample",
          b -> b.persistent(SampleData.CODEC).networkSynchronized(SampleData.STREAM_CODEC));

  public static void register(IEventBus bus) {
    COMPONENTS.register(bus);
  }
}
