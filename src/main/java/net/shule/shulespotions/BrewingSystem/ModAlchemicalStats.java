package net.shule.shulespotions.BrewingSystem;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.shule.shulespotions.Registries.Custom.AlchemicalStat;
import net.shule.shulespotions.Registries.ModRegistries;
import net.shule.shulespotions.ShulesPotions;

public class ModAlchemicalStats {
    public static final DeferredRegister<AlchemicalStat> ALCHEMICAL_STATS =
            DeferredRegister.create(ModRegistries.ALCHEMICAL_STAT_REGISTRY, ShulesPotions.MODID);

    public static final DeferredHolder<AlchemicalStat, AlchemicalStat> DURATION =
            ALCHEMICAL_STATS.register("duration", () -> new AlchemicalStat(0, 36000, 0));
    public static final DeferredHolder<AlchemicalStat, AlchemicalStat> PURITY =
            ALCHEMICAL_STATS.register("purity", () -> new AlchemicalStat(0, 100, 0));
    public static final DeferredHolder<AlchemicalStat, AlchemicalStat> VITALITY =
            ALCHEMICAL_STATS.register("vitality", () -> new AlchemicalStat(-100, 100, 0));
    public static final DeferredHolder<AlchemicalStat, AlchemicalStat> FLAVOR =
            ALCHEMICAL_STATS.register("flavor", () -> new AlchemicalStat(-100, 100, 0));
    public static final DeferredHolder<AlchemicalStat, AlchemicalStat> STABILITY =
            ALCHEMICAL_STATS.register("stability", () -> new AlchemicalStat(0, 100, 0));

    public static void register(IEventBus eventBus) {
        ALCHEMICAL_STATS.register(eventBus);
    }
}
