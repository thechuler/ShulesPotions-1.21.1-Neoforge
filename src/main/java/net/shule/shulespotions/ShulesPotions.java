package net.shule.shulespotions;


import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.shule.shulespotions.Blocks.ModBlockEntities;
import net.shule.shulespotions.Blocks.ModBlocks;
import net.shule.shulespotions.BrewingSystem.ModAlchemicalStats;
import net.shule.shulespotions.Cauldron.CauldronActions.ModCauldronActions;
import net.shule.shulespotions.DataComponents.ModDataComponents;
import net.shule.shulespotions.DataMaps.ModDataMaps;
import net.shule.shulespotions.Fluids.ModFluidTypes;
import net.shule.shulespotions.Fluids.ModFluids;
import net.shule.shulespotions.Items.Custom.Bottles.AbstractBottleItem;
import net.shule.shulespotions.Items.ModCreativeTab;
import net.shule.shulespotions.Items.ModItems;
import net.shule.shulespotions.Registries.ModRegistries;


@Mod(ShulesPotions.MODID)
public class ShulesPotions {

    public static final String MODID = "shulespotions";

    public ShulesPotions(IEventBus modEventBus, ModContainer modContainer) {

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(ModRegistries::registerRegistries);
        modEventBus.addListener(ModDataMaps::registerDataMaps);
        modEventBus.addListener(this::registerCapabilities);


        modEventBus.addListener(this::addCreative);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        ModDataComponents.register(modEventBus);
        ModCreativeTab.register(modEventBus);
        ModItems.register(modEventBus);
        ModAlchemicalStats.register(modEventBus);
        ModFluids.register(modEventBus);
        ModFluidTypes.register(modEventBus);
        ModCauldronActions.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ModBlockEntities.BASIC_CAULDRON_BE.get(),
                (be, side) -> be.getFluidTank()
        );

        event.registerItem(
                Capabilities.FluidHandler.ITEM,
                (stack, ctx) -> ((AbstractBottleItem) stack.getItem()).createFluidHandler(stack),
                ModItems.SMALL_POTION_BOTTLE.get()
        );
    }

    private void commonSetup(FMLCommonSetupEvent event) {
    }


    private void addCreative(BuildCreativeModeTabContentsEvent event) {

    }






}
