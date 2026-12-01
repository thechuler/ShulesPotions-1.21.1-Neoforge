package net.shule.shulespotions.Items.Custom.Spoons;

import net.shule.shulespotions.BrewingSystem.BrewingLiquid;
import net.shule.shulespotions.Cauldron.CauldronContext;

import java.util.Optional;

public final class StirEffects {
    private StirEffects() {}


    public static Optional<BrewingLiquid> none(BrewingLiquid liquid, CauldronContext ctx) {
        return Optional.of(liquid);
    }



}
