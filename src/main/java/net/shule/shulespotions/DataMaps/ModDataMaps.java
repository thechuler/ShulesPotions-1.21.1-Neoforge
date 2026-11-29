package net.shule.shulespotions.DataMaps;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import net.shule.shulespotions.BrewingSystem.AlchemicalProperties;
import net.shule.shulespotions.ShulesPotions;

public class ModDataMaps {

    public static final DataMapType<Item, AlchemicalProperties> ITEM_ALCHEMICAL_PROPERTIES =
            DataMapType.builder(
                            ResourceLocation.fromNamespaceAndPath(ShulesPotions.MODID, "alchemical_properties"),
                            Registries.ITEM,
                            AlchemicalProperties.CODEC)
                    .synced(AlchemicalProperties.CODEC, false)
                    .build();

    public static final DataMapType<Fluid, AlchemicalProperties> FLUID_ALCHEMICAL_PROPERTIES =
            DataMapType.builder(
                            ResourceLocation.fromNamespaceAndPath(ShulesPotions.MODID, "alchemical_properties"),
                            Registries.FLUID,
                            AlchemicalProperties.CODEC)
                    .synced(AlchemicalProperties.CODEC, false)
                    .build();

   

    public static void registerDataMaps(RegisterDataMapTypesEvent event) {
        event.register(ITEM_ALCHEMICAL_PROPERTIES);
        event.register(FLUID_ALCHEMICAL_PROPERTIES);
    }
}