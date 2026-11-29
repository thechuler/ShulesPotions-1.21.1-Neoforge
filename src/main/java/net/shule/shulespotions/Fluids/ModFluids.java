package net.shule.shulespotions.Fluids;


import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.shule.shulespotions.ShulesPotions;

public class ModFluids {
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(
            Registries.FLUID,
            ShulesPotions.MODID);


    public static final DeferredHolder<Fluid,FlowingFluid> POTION_LIQUID_FLOWING = FLUIDS.register(
            "potion_liquid_flowing",
            () -> new BaseFlowingFluid.Flowing(ModFluids.POTION_LIQUID_PROPERTIES)
    );

    public static final DeferredHolder<Fluid,FlowingFluid> POTION_LIQUID_SOURCE= FLUIDS.register(
            "potion_liquid_source",
            () -> new BaseFlowingFluid.Source(ModFluids.POTION_LIQUID_PROPERTIES)
    );

    private static final BaseFlowingFluid.Properties POTION_LIQUID_PROPERTIES =
            new BaseFlowingFluid.Properties(
                    ModFluidTypes.POTION_LIQUID,
                    POTION_LIQUID_SOURCE,
                    POTION_LIQUID_FLOWING
            );


    public static final DeferredHolder<Fluid,FlowingFluid> BREWING_LIQUID_FLOWING = FLUIDS.register(
            "brewing_liquid_flowing",
            () -> new BaseFlowingFluid.Flowing(ModFluids.BREWING_LIQUID_PROPERTIES)
    );

    public static final DeferredHolder<Fluid,FlowingFluid> BREWING_LIQUID_SOURCE= FLUIDS.register(
            "brewing_liquid_source",
            () -> new BaseFlowingFluid.Source(ModFluids.BREWING_LIQUID_PROPERTIES)
    );

    private static final BaseFlowingFluid.Properties BREWING_LIQUID_PROPERTIES =
            new BaseFlowingFluid.Properties(
                    ModFluidTypes.BREWING_LIQUID,
                    BREWING_LIQUID_SOURCE,
                    BREWING_LIQUID_FLOWING
            );





    public static void register(IEventBus eventBus) {
        FLUIDS.register(eventBus);
    }
}