package net.shule.shulespotions.Items.Custom.Bottles;

import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.shule.shulespotions.BrewingSystem.ModAlchemicalStats;
import net.shule.shulespotions.BrewingSystem.PotionLiquid;

import java.util.List;

public record BottleTooltipComponent(
        int amountMb,
        int capacityMb,
        int color,
        int totalDurationTicks,
        int flavor,
        List<Holder<MobEffect>> effects
) implements TooltipComponent {

    public BottleTooltipComponent {
        effects = effects != null ? List.copyOf(effects) : List.of();
    }

    public static BottleTooltipComponent of(int amountMb, int capacityMb, int color, PotionLiquid potion) {
        int baseDurationTicks = potion.properties().durationTicks();
        int scaledDurationTicks = 0;
        if (baseDurationTicks > 0 && amountMb > 0) {
            double doseRatio = (double) amountMb / PotionLiquid.STANDARD_DOSE_MB;
            scaledDurationTicks = Math.max(1, (int) Math.round(baseDurationTicks * doseRatio));
        }

        return new BottleTooltipComponent(
                amountMb,
                capacityMb,
                color & 0xFFFFFF,
                scaledDurationTicks,
                potion.properties().getStat(ModAlchemicalStats.FLAVOR),
                potion.resolvedEffects()
        );
    }

    public int remainingSips() {
        if (amountMb <= 0) {
            return 0;
        }
        return Mth.ceil((double) amountMb / DrinkableBottleItem.SIP_AMOUNT_MB);
    }

    public double remainingDoses() {
        return (double) amountMb / PotionLiquid.STANDARD_DOSE_MB;
    }

    public double maxDoses() {
        return (double) capacityMb / PotionLiquid.STANDARD_DOSE_MB;
    }

    public boolean hasInstantEffect() {
        for (Holder<MobEffect> holder : effects) {
            if (holder.value().isInstantenous()) {
                return true;
            }
        }
        return false;
    }
}
