package net.shule.shulespotions.Blocks;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.shule.shulespotions.Blocks.Custom.BasicCauldronBlock;
import net.shule.shulespotions.Cauldron.CauldronConfig;
import net.shule.shulespotions.Cauldron.CauldronVisualConfig;
import net.shule.shulespotions.Cauldron.InstabilityEvent;
import net.shule.shulespotions.Items.ModItems;
import net.shule.shulespotions.ShulesPotions;

import java.util.function.Supplier;

public class ModBlocks {

    public static DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ShulesPotions.MODID);

    public static final DeferredBlock<BasicCauldronBlock> IRON_CAULDRON = registerBlock("potion_cauldron",
            () -> new BasicCauldronBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON),
                    CauldronConfig.builder().build(), CauldronVisualConfig.DEFAULT, InstabilityEvent.NONE
            ));


    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> block) {
        DeferredBlock<T> registered = BLOCKS.register(name, block);
        ModItems.ITEMS.registerSimpleBlockItem(name, registered);
        return registered;
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
