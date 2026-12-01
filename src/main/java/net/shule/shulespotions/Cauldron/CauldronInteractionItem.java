package net.shule.shulespotions.Cauldron;

import net.shule.shulespotions.BrewingSystem.BrewingLiquid;

import java.util.Optional;

public interface CauldronInteractionItem {
    Optional<BrewingLiquid> applyToCauldron(BrewingLiquid current, CauldronContext ctx);

    default boolean isFinisherAction() { return true; }
    default boolean countsAsAction() { return false; }
}