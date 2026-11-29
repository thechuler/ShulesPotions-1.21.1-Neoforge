package net.shule.shulespotions.Registries.Custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.shule.shulespotions.BrewingSystem.BrewingLiquid;
import net.shule.shulespotions.Cauldron.CauldronContext;
import net.shule.shulespotions.Registries.ModRegistries;

import java.util.Optional;
import java.util.function.Function;

/**
 * Serializable step applied to a {@link BrewingLiquid} inside a cauldron.
 * Register custom action codecs in {@link ModRegistries#CAULDRON_ACTION_KEY}.
 */
public interface CauldronAction {
    Codec<CauldronAction> CODEC = ModRegistries.CAULDRON_ACTION_REGISTRY
            .byNameCodec()
            .dispatch(CauldronAction::type, Function.identity());

    MapCodec<? extends CauldronAction> type();

    /**
     * Transforms {@code current} or returns {@link Optional#empty()} if the action cannot be applied.
     */
    Optional<BrewingLiquid> apply(BrewingLiquid current, CauldronContext ctx);

    default boolean countsAsAction() {
        return false;
    }

    default boolean isFinisherAction() {
        return false;
    }




}