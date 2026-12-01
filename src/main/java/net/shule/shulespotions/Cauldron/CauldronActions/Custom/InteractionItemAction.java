package net.shule.shulespotions.Cauldron.CauldronActions.Custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.shule.shulespotions.BrewingSystem.BrewingLiquid;
import net.shule.shulespotions.Cauldron.CauldronContext;
import net.shule.shulespotions.Cauldron.CauldronInteractionItem;
import net.shule.shulespotions.Registries.Custom.CauldronAction;

import java.util.Optional;

public record InteractionItemAction(Holder<Item> item) implements CauldronAction {

    public static final MapCodec<InteractionItemAction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    BuiltInRegistries.ITEM.holderByNameCodec()
                            .fieldOf("item")
                            .forGetter(InteractionItemAction::item)
            ).apply(instance, InteractionItemAction::new)
    );

    @Override
    public MapCodec<? extends CauldronAction> type() {
        return CODEC;
    }

    @Override
    public Optional<BrewingLiquid> apply(BrewingLiquid current, CauldronContext ctx) {
        if (this.item.value() instanceof CauldronInteractionItem interaction) {
            return interaction.applyToCauldron(current, ctx);
        }
        return Optional.empty();
    }

    @Override
    public boolean isFinisherAction() {
        return this.item.value() instanceof CauldronInteractionItem i && i.isFinisherAction();
    }

    @Override
    public boolean countsAsAction() {
        return this.item.value() instanceof CauldronInteractionItem i && i.countsAsAction();
    }
}
