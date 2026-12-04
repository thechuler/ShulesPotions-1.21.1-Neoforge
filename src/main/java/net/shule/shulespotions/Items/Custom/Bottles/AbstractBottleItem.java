package net.shule.shulespotions.Items.Custom.Bottles;


import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;
import net.shule.shulespotions.BrewingSystem.PotionLiquid;
import net.shule.shulespotions.DataComponents.ModDataComponents;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

public abstract class AbstractBottleItem extends Item {

    private final int capacity;

    public AbstractBottleItem(Properties properties, int capacity) {
        super(properties.stacksTo(1));
        this.capacity = capacity;
    }

    public int getCapacity() {
        return this.capacity;
    }


    public FluidHandlerItemStack createFluidHandler(ItemStack stack) {
        return new FluidHandlerItemStack(ModDataComponents.FLUID_CONTENT, stack, this.capacity) {
            @Override
            public boolean canFillFluidType(@NotNull FluidStack fluid) {
                return fluid.has(ModDataComponents.POTION_LIQUID);
            }
        };
    }

    public FluidStack getFluid(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.FLUID_CONTENT.get(), SimpleFluidContent.EMPTY).copy();
    }

    public int getFluidAmount(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.FLUID_CONTENT.get(), SimpleFluidContent.EMPTY).getAmount();
    }

    public Optional<PotionLiquid> getPotionLiquid(ItemStack stack) {
        return PotionLiquid.from(getFluid(stack));
    }

    public int getPotionColor(ItemStack stack) {
        return getPotionLiquid(stack)
                .map(p -> p.properties().color())
                .filter(c -> c != -1)
                .map(c -> c & 0xFFFFFF)
                .orElse(0x3F76E4);
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return getPotionLiquid(stack)
                .flatMap(PotionLiquid::name)
                .orElseGet(() -> super.getName(stack));
    }

    @Override
    public boolean isBarVisible(@NotNull ItemStack stack) {
        return getFluidAmount(stack) > 0;
    }

    @Override
    public int getBarWidth(@NotNull ItemStack stack) {
        return Mth.clamp(Math.round(13.0F * getFluidAmount(stack) / this.capacity), 0, 13);
    }

    @Override
    public int getBarColor(@NotNull ItemStack stack) {
        return getPotionColor(stack);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        FluidStack fluid = getFluid(stack);
        if (fluid.isEmpty()) {
            tooltip.add(Component.literal("Vacía (0 / " + this.capacity + " mB)").withStyle(ChatFormatting.GRAY));
            return;
        }

        tooltip.add(Component.literal("Líquido: " + fluid.getAmount() + " / " + this.capacity + " mB")
                .withStyle(ChatFormatting.AQUA));

        PotionLiquid.from(fluid).ifPresent(potion -> {
            int durationSec = potion.properties().durationTicks() / 20;
            int level = potion.getAmplifier() + 1;
            if (potion.resolvedEffects().isEmpty()) {
                tooltip.add(Component.literal("Sin efectos").withStyle(ChatFormatting.DARK_GRAY));
            } else {
                for (Holder<MobEffect> effectHolder : potion.resolvedEffects()) {
                    MobEffect effect = effectHolder.value();
                    tooltip.add(Component.literal("- ")
                            .append(effect.getDisplayName())
                            .append(" " + level + " (" + durationSec + "s)")
                            .withStyle(style -> style.withColor(effect.getColor())));
                }
            }
        });
    }
}
