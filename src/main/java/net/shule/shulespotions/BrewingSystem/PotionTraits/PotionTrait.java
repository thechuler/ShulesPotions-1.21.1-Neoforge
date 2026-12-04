package net.shule.shulespotions.BrewingSystem.PotionTraits;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.shule.shulespotions.BrewingSystem.BrewingLiquid;
import net.shule.shulespotions.BrewingSystem.PotionLiquid;
import net.shule.shulespotions.Cauldron.CauldronContext;

import javax.annotation.Nullable;
import java.util.List;

public interface PotionTrait {
    enum Category { BLESSING, CURSE }

    Category category();

    default int maxLevel() { return 1; }
    default int harmonyCost() { return 30; }

    
    default boolean canApplyTo(BrewingLiquid liquid, CauldronContext ctx) { return true; }

    default boolean isCompatibleWith(Holder<PotionTrait> other) { return true; }

    default int modifySipCost(int baseSipMb, int level) { return baseSipMb; }

    default int modifySipInterval(int baseTicks, int level) { return baseTicks; }

    default void onApplyToEntity(PotionLiquid potion, int level, LivingEntity target,
                                 @Nullable Entity source, @Nullable Entity indirect, double doseRatio) {}

    default void onDoseCompleted(PotionLiquid potion, int level, LivingEntity target) {}

    default void onSplashImpact(PotionLiquid potion, int level, Level world, Vec3 pos, List<LivingEntity> targets) {}
}