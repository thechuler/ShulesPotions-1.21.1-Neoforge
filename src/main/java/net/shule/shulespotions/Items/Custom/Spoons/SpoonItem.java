package net.shule.shulespotions.Items.Custom.Spoons;


import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.shule.shulespotions.Blocks.Entities.BasicCauldronBE;
import net.shule.shulespotions.BrewingSystem.BrewingLiquid;
import net.shule.shulespotions.Cauldron.CauldronActions.Custom.InteractionItemAction;
import net.shule.shulespotions.Cauldron.CauldronContext;
import net.shule.shulespotions.Cauldron.CauldronInteractionItem;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;


public class SpoonItem extends Item implements CauldronInteractionItem {

    @FunctionalInterface
    public interface StirEffect {
        Optional<BrewingLiquid> apply(BrewingLiquid current, CauldronContext ctx);
    }

    private final String tooltipId;
    private final StirEffect effect;

    public SpoonItem(Item.Properties properties, String tooltipId, StirEffect effect) {
        super(properties);
        this.tooltipId = tooltipId;
        this.effect = effect;
    }


    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level.getBlockEntity(context.getClickedPos()) instanceof BasicCauldronBE cauldron)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        boolean applied = cauldron.applyAction(
                new InteractionItemAction(context.getItemInHand().getItemHolder()),
                context.getPlayer()
        );
        if (!applied) {
            return InteractionResult.PASS;
        }

        level.playSound(null, context.getClickedPos(), SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.BLOCKS, 1f, 1f);
        return InteractionResult.CONSUME;
    }

    @Override
    public Optional<BrewingLiquid> applyToCauldron(BrewingLiquid current, CauldronContext ctx) {
        if (current.actions().isEmpty()) {
            return Optional.empty();
        }
        return this.effect.apply(current, ctx);
    }
}