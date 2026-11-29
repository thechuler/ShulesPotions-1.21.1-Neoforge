package net.shule.shulespotions.Fluids;


import net.minecraft.sounds.SoundEvents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SoundAction;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.shule.shulespotions.ShulesPotions;

public class ModFluidTypes {
    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(
            NeoForgeRegistries.Keys.FLUID_TYPES,
            ShulesPotions.MODID);

    public static final DeferredHolder<FluidType,FluidType> POTION_LIQUID = FLUID_TYPES.register(
            "potion_liquid",()-> new FluidType(
                    FluidType.Properties.create()
                            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL))
    );

    public static final DeferredHolder<FluidType,FluidType> BREWING_LIQUID = FLUID_TYPES.register(
            "brewing_liquid",()-> new FluidType(
                    FluidType.Properties.create()
                            .lightLevel(15)
                            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL))
    );


    public static void register(IEventBus eventBus) {
        FLUID_TYPES.register(eventBus);
    }

}