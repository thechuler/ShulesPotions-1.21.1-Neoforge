package net.shule.shulespotions.BrewingSystem;

import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.shule.shulespotions.DataComponents.ModDataComponents;
import net.shule.shulespotions.DataMaps.ModDataMaps;
import net.shule.shulespotions.Fluids.ModFluids;

import java.util.Optional;

/**
 * Reusable {@link FluidTank} for cauldrons and alchemical machines.
 * Accepts brewing mixtures, finalized potions, and any base fluid registered in
 * {@link ModDataMaps#FLUID_ALCHEMICAL_PROPERTIES}.
 */
public class AlchemicalFluidTank extends FluidTank {

    private final Runnable onChanged;

    public AlchemicalFluidTank(int capacity, Runnable onChanged) {
        super(capacity, AlchemicalFluidTank::isAlchemicalFluid);
        this.onChanged = onChanged;
    }

    public static boolean isAlchemicalFluid(FluidStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.has(ModDataComponents.BREWING_LIQUID.get())
                || stack.has(ModDataComponents.POTION_LIQUID.get())) {
            return true;
        }
        return BuiltInRegistries.FLUID.wrapAsHolder(stack.getFluid())
                .getData(ModDataMaps.FLUID_ALCHEMICAL_PROPERTIES) != null;
    }

    public Optional<BrewingLiquid> getBrewingLiquid() {
        return BrewingLiquid.from(this.fluid);
    }

    public Optional<PotionLiquid> getPotionLiquid() {
        return PotionLiquid.from(this.fluid);
    }

    public Optional<AlchemicalProperties> getAlchemicalProperties() {
        if (isEmpty()) {
            return Optional.empty();
        }
        return getBrewingLiquid()
                .map(BrewingLiquid::properties)
                .or(() -> getPotionLiquid().map(PotionLiquid::properties))
                .or(() -> Optional.ofNullable(
                        BuiltInRegistries.FLUID.wrapAsHolder(this.fluid.getFluid())
                                .getData(ModDataMaps.FLUID_ALCHEMICAL_PROPERTIES)
                ));
    }

    public boolean isBaseFluid() {
        return !isEmpty() && getBrewingLiquid().isEmpty() && getPotionLiquid().isEmpty();
    }

    public void setBrewingLiquid(BrewingLiquid liquid) {
        if (isEmpty()) {
            return;
        }
        FluidStack updated = new FluidStack(ModFluids.BREWING_LIQUID_SOURCE.get(), this.fluid.getAmount());
        updated.set(ModDataComponents.BREWING_LIQUID.get(), liquid);
        setFluid(updated);
        onContentsChanged();
    }

    public void setPotionLiquid(PotionLiquid liquid) {
        if (isEmpty()) {
            return;
        }
        FluidStack updated = new FluidStack(ModFluids.POTION_LIQUID_SOURCE.get(), this.fluid.getAmount());
        updated.set(ModDataComponents.POTION_LIQUID.get(), liquid);
        setFluid(updated);
        onContentsChanged();
    }

    @Override
    protected void onContentsChanged() {
        if (this.onChanged != null) {
            this.onChanged.run();
        }
    }
}
