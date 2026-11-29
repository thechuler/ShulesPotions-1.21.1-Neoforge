package net.shule.shulespotions.Cauldron.CauldronActions.Custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.shule.shulespotions.BrewingSystem.AlchemicalProperties;
import net.shule.shulespotions.BrewingSystem.BrewingLiquid;
import net.shule.shulespotions.Cauldron.CauldronContext;
import net.shule.shulespotions.DataMaps.ModDataMaps;
import net.shule.shulespotions.Registries.Custom.CauldronAction;

import java.util.Optional;

public record DropItemAction(Holder<Item> item) implements CauldronAction {

    public static final MapCodec<DropItemAction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    BuiltInRegistries.ITEM.holderByNameCodec()
                            .fieldOf("item")
                            .forGetter(DropItemAction::item)
            ).apply(instance, DropItemAction::new)
    );


    @Override
    public MapCodec<? extends CauldronAction> type() {
        return CODEC;
    }




    @Override
    public Optional<BrewingLiquid> apply(BrewingLiquid current, CauldronContext ctx) {
        AlchemicalProperties itemProps = this.item.getData(ModDataMaps.ITEM_ALCHEMICAL_PROPERTIES);
        if (itemProps == null) {
            return Optional.empty();
        }
        return Optional.of(current.add(itemProps));
    }


    @Override
    public boolean countsAsAction() {
        return true;
    }
}
