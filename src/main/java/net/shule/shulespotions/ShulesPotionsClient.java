package net.shule.shulespotions;


import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.fluids.FluidStack;
import net.shule.shulespotions.Blocks.ModBlockEntities;
import net.shule.shulespotions.BrewingSystem.BrewingLiquid;
import net.shule.shulespotions.BrewingSystem.PotionLiquid;
import net.shule.shulespotions.Client.DrinkHudOverlay;
import net.shule.shulespotions.Client.Tooltip.ClientBottleTooltip;
import net.shule.shulespotions.Fluids.ModFluidTypes;
import net.shule.shulespotions.Blocks.Renders.BasicCauldronRender;
import net.shule.shulespotions.Items.Custom.Bottles.AbstractBottleItem;
import net.shule.shulespotions.Items.Custom.Bottles.BottleTooltipComponent;
import net.shule.shulespotions.Items.ModItems;


@Mod(value = ShulesPotions.MODID, dist = Dist.CLIENT)

@EventBusSubscriber(modid = ShulesPotions.MODID, value = Dist.CLIENT)
public class ShulesPotionsClient {
    public ShulesPotionsClient(ModContainer container) {

        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(
                    ModItems.SMALL_BOTTLE.get(),
                    ResourceLocation.fromNamespaceAndPath(ShulesPotions.MODID, "fill_level"),
                    (stack, level, entity, seed) -> {
                        if (stack.getItem() instanceof AbstractBottleItem bottle && bottle.getCapacity() > 0) {
                            return (float) bottle.getFluidAmount(stack) / bottle.getCapacity();
                        }
                        return 0.0F;
                    }
            );
        });
    }


    @SubscribeEvent
    static void onRegisterTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(BottleTooltipComponent.class, ClientBottleTooltip::new);
    }

    @SubscribeEvent
    static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(
                VanillaGuiLayers.HOTBAR,
                ResourceLocation.fromNamespaceAndPath(ShulesPotions.MODID, "drink_hud"),
                DrinkHudOverlay::render
        );
    }

    @SubscribeEvent
    static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.BASIC_CAULDRON_BE.get(), BasicCauldronRender::new);
    }

    @SubscribeEvent
    static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return ResourceLocation.fromNamespaceAndPath(ShulesPotions.MODID,"block/brewing_liquid");
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return ResourceLocation.withDefaultNamespace("block/water_flow");
            }

            @Override
            public int getTintColor(FluidStack stack) {
                int defaultColor = 0x3F76E4;

                int color = PotionLiquid.from(stack)
                        .map(p -> p.properties().color())
                        .or(() -> BrewingLiquid.from(stack).map(b -> b.properties().color()))
                        .filter(c -> c != -1)
                        .orElse(defaultColor);

                return 0xFF000000 | color;
            }
        }, ModFluidTypes.BREWING_LIQUID.get(),ModFluidTypes.POTION_LIQUID.get());
    }



    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event){
        event.register((itemStack, i) ->
        {

                if (i==0 && itemStack.getItem() instanceof AbstractBottleItem bottleItem) {
                    if (bottleItem.getFluidAmount(itemStack) > 0) {
                        return 0xFF000000 | bottleItem.getPotionColor(itemStack);
                    }
                }
            return -1;

        },
                ModItems.SMALL_BOTTLE.get()

        );


    }



}
