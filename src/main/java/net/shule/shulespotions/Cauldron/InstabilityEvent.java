package net.shule.shulespotions.Cauldron;

import net.shule.shulespotions.Blocks.Entities.BasicCauldronBE;
import net.shule.shulespotions.BrewingSystem.BrewingLiquid;

@FunctionalInterface
public interface InstabilityEvent {
    InstabilityEvent NONE = (cauldronBE, liquid, ctx) -> true;
    boolean trigger(BasicCauldronBE cauldronBE, BrewingLiquid liquid, CauldronContext ctx);
}
