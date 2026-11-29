package net.shule.shulespotions.Blocks;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.shule.shulespotions.Blocks.Entities.BasicCauldronBE;
import net.shule.shulespotions.ShulesPotions;

import java.util.function.Supplier;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ShulesPotions.MODID);

    public static final Supplier<BlockEntityType<BasicCauldronBE>> BASIC_CAULDRON_BE =
            BLOCK_ENTITIES.register("basic_cauldron_be", () ->
                    BlockEntityType.Builder.of(
                            BasicCauldronBE::new,
                            ModBlocks.IRON_CAULDRON.get()
                    ).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }

}
