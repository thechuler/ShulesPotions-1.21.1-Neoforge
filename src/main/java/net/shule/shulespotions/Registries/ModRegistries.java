package net.shule.shulespotions.Registries;


import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;
import net.shule.shulespotions.Registries.Custom.AlchemicalStat;
import net.shule.shulespotions.Registries.Custom.CauldronAction;
import net.shule.shulespotions.ShulesPotions;

public class ModRegistries {

    public static final ResourceKey<Registry<AlchemicalStat>> ALCHEMICAL_STAT_KEY =
            ResourceKey.createRegistryKey(
                    ResourceLocation.fromNamespaceAndPath(ShulesPotions.MODID, "alchemical_stat")
            );

    public static final Registry<AlchemicalStat> ALCHEMICAL_STAT_REGISTRY =
            new RegistryBuilder<>(ALCHEMICAL_STAT_KEY)
                    .sync(true)
                    .create();


    public static final ResourceKey<Registry<MapCodec<? extends CauldronAction>>> CAULDRON_ACTION_KEY =
            ResourceKey.createRegistryKey(
                    ResourceLocation.fromNamespaceAndPath(ShulesPotions.MODID, "cauldron_action")
            );

    public static final Registry<MapCodec<? extends CauldronAction>> CAULDRON_ACTION_REGISTRY =
            new RegistryBuilder<>(CAULDRON_ACTION_KEY)
                    .sync(true)
                    .create();



    public static void registerRegistries(NewRegistryEvent event) {
        event.register(ALCHEMICAL_STAT_REGISTRY);
        event.register(CAULDRON_ACTION_REGISTRY);
    }
}