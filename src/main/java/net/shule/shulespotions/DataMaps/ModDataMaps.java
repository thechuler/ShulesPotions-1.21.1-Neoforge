package net.shule.shulespotions.DataMaps;

import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import net.shule.shulespotions.BrewingSystem.AlchemicalProperties;
import net.shule.shulespotions.BrewingSystem.StatNameRule;
import net.shule.shulespotions.Registries.Custom.AlchemicalStat;
import net.shule.shulespotions.Registries.ModRegistries;
import net.shule.shulespotions.ShulesPotions;

import java.util.List;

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

   

    public static final DataMapType<AlchemicalStat, List<StatNameRule>> STAT_NAME_PREFIXES =
            DataMapType.builder(
                            ResourceLocation.fromNamespaceAndPath(ShulesPotions.MODID, "name_prefixes"),
                            ModRegistries.ALCHEMICAL_STAT_KEY,
                            StatNameRule.CODEC.listOf())
                    .build();

    public static final DataMapType<AlchemicalStat, List<StatNameRule>> STAT_NAME_NOUNS =
            DataMapType.builder(
                            ResourceLocation.fromNamespaceAndPath(ShulesPotions.MODID, "name_nouns"),
                            ModRegistries.ALCHEMICAL_STAT_KEY,
                            StatNameRule.CODEC.listOf())
                    .build();

    public static final DataMapType<MobEffect, List<String>> EFFECT_NAME_SUFFIXES =
            DataMapType.builder(
                            ResourceLocation.fromNamespaceAndPath(ShulesPotions.MODID, "name_suffixes"),
                            Registries.MOB_EFFECT,
                            Codec.STRING.listOf())
                    .build();

    public static void registerDataMaps(RegisterDataMapTypesEvent event) {
        event.register(ITEM_ALCHEMICAL_PROPERTIES);
        event.register(FLUID_ALCHEMICAL_PROPERTIES);
        event.register(STAT_NAME_PREFIXES);
        event.register(STAT_NAME_NOUNS);
        event.register(EFFECT_NAME_SUFFIXES);
    }
}