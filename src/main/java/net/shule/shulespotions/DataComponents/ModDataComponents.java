package net.shule.shulespotions.DataComponents;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.shule.shulespotions.BrewingSystem.BrewingLiquid;
import net.shule.shulespotions.BrewingSystem.PotionLiquid;
import net.shule.shulespotions.ShulesPotions;

import java.util.function.UnaryOperator;

public class ModDataComponents {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENT_TYPES =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, ShulesPotions.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BrewingLiquid>> BREWING_LIQUID =
            register("brewing_liquid", builder -> builder
                    .persistent(BrewingLiquid.CODEC)
                    .networkSynchronized(BrewingLiquid.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PotionLiquid>> POTION_LIQUID =
            register("potion_liquid", builder -> builder
                    .persistent(PotionLiquid.CODEC)
                    .networkSynchronized(PotionLiquid.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> FLUID_CONTENT =
            register("fluid_content", builder -> builder
                    .persistent(SimpleFluidContent.CODEC)
                    .networkSynchronized(SimpleFluidContent.STREAM_CODEC));

    private static <T> DeferredHolder<DataComponentType<?>, DataComponentType<T>> register(
            String name, UnaryOperator<DataComponentType.Builder<T>> builderOperator) {
        return DATA_COMPONENT_TYPES.register(name, () -> builderOperator.apply(DataComponentType.builder()).build());
    }

    public static void register(IEventBus eventBus) {
        DATA_COMPONENT_TYPES.register(eventBus);
    }
}
