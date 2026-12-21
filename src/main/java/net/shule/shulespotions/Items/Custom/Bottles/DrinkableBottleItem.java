package net.shule.shulespotions.Items.Custom.Bottles;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.shule.shulespotions.BrewingSystem.ModAlchemicalStats;
import net.shule.shulespotions.BrewingSystem.PotionLiquid;
import org.jetbrains.annotations.NotNull;

public class DrinkableBottleItem extends AbstractBottleItem {

    public static final int SIP_AMOUNT_MB = 25;
    private static final int MIN_SIP_INTERVAL_TICKS = 1;
    private static final int NEUTRAL_SIP_INTERVAL_TICKS = 4;
    private static final int MAX_SIP_INTERVAL_TICKS = 14;

    public DrinkableBottleItem(Properties properties, int capacity) {
        super(properties, capacity);
    }

    public int getSipIntervalTicks(ItemStack stack) {
        int flavor = getPotionLiquid(stack)
                .map(p -> p.properties().getStat(ModAlchemicalStats.FLAVOR))
                .orElse(0);
        int clamped = Mth.clamp(flavor, -100, 100);
        float interval = clamped >= 0
                ? Mth.lerp(clamped / 100.0f, NEUTRAL_SIP_INTERVAL_TICKS, MIN_SIP_INTERVAL_TICKS)
                : Mth.lerp(-clamped / 100.0f, NEUTRAL_SIP_INTERVAL_TICKS, MAX_SIP_INTERVAL_TICKS);
        return Math.max(1, Math.round(interval));
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (getFluidAmount(stack) > 0) {
            return ItemUtils.startUsingInstantly(level, player, hand);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public void onUseTick(@NotNull Level level, @NotNull LivingEntity entity, @NotNull ItemStack stack, int remainingUseDuration) {
        if (level.isClientSide) return;

        int sipInterval = getSipIntervalTicks(stack);
        int usedTicks = getUseDuration(stack, entity) - remainingUseDuration;
        if ((usedTicks + 1) % sipInterval != 0) {
            return;
        }

        IFluidHandlerItem tank = stack.getCapability(Capabilities.FluidHandler.ITEM);
        if (tank == null) return;


        int beforeAmount = getFluidAmount(stack);
        FluidStack drained = tank.drain(SIP_AMOUNT_MB, IFluidHandler.FluidAction.EXECUTE);
        if (drained.isEmpty()) {
            entity.stopUsingItem();
            return;
        }

        int remaining = getFluidAmount(stack);
        boolean completedDose = Math.ceilDiv(beforeAmount, PotionLiquid.STANDARD_DOSE_MB)
                != Math.ceilDiv(remaining, PotionLiquid.STANDARD_DOSE_MB);

        PotionLiquid.from(drained).ifPresent(liquid -> {
            liquid.applySipTo(entity, drained.getAmount(), PotionLiquid.STANDARD_DOSE_MB);
            if (completedDose) {
                onDoseCompleted(level, entity, stack, liquid);
            }
        });

        int sipIndex = (usedTicks + 1) / sipInterval;

        if (remaining <= 0) {
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.GENERIC_DRINK, entity.getSoundSource(), 0.5F, 1.35F);
            entity.stopUsingItem();
        } else if (sipInterval >= 4 || sipIndex % 2 == 1) {
            float fillRatio = (float) remaining / getCapacity();
            float pitch = Mth.lerp(1.0F - fillRatio, 0.85F, 1.30F) + (level.random.nextFloat() - 0.5F) * 0.08F;
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.GENERIC_DRINK, entity.getSoundSource(), 0.45F, pitch);
        }
    }

    @Override
    public @NotNull SoundEvent getDrinkingSound() {
        return SoundEvents.EMPTY;
    }

    @Override
    public boolean canContinueUsing(@NotNull ItemStack oldStack, @NotNull ItemStack newStack) {
        return ItemStack.isSameItem(oldStack, newStack);
    }

    @Override
    public boolean shouldCauseReequipAnimation(@NotNull ItemStack oldStack, @NotNull ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    @Override
    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity entity) {
        int maxSips = (int) Math.ceil((double) getCapacity() / SIP_AMOUNT_MB);
        return Math.max(1, maxSips * getSipIntervalTicks(stack));
    }


    protected void onDoseCompleted(Level level, LivingEntity entity, ItemStack stack, PotionLiquid potion) {
        potion.applyInstantEffectsTo(entity);
    }
}
