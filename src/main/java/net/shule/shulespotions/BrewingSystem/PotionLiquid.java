package net.shule.shulespotions.BrewingSystem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.shule.shulespotions.DataComponents.ModDataComponents;
import net.shule.shulespotions.Registries.Custom.CauldronAction;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Finalized, immutable potion with resolved {@link MobEffect}s ready for bottles, tanks, and machines.
 */
public record PotionLiquid(
        AlchemicalProperties properties,
        List<Holder<MobEffect>> resolvedEffects,
        List<CauldronAction> actions,
        Optional<Component> name
) {

    public static final int STANDARD_DOSE_MB = 250;
    public static final PotionLiquid EMPTY = new PotionLiquid(AlchemicalProperties.EMPTY, List.of(), List.of(), Optional.empty());

    public PotionLiquid {
        properties = properties != null ? properties : AlchemicalProperties.EMPTY;
        resolvedEffects = resolvedEffects != null ? List.copyOf(resolvedEffects) : List.of();
        actions = actions != null ? List.copyOf(actions) : List.of();
        name = name != null ? name : Optional.empty();
    }

    public PotionLiquid(AlchemicalProperties properties, List<Holder<MobEffect>> resolvedEffects) {
        this(properties, resolvedEffects, List.of(), Optional.empty());
    }

    public PotionLiquid(AlchemicalProperties properties, List<Holder<MobEffect>> resolvedEffects, List<CauldronAction> actions) {
        this(properties, resolvedEffects, actions, Optional.empty());
    }

    public PotionLiquid withName(@Nullable Component name) {
        return new PotionLiquid(this.properties, this.resolvedEffects, this.actions, Optional.ofNullable(name));
    }

    public int getAmplifier() {
        return Math.max(0, this.properties.getStat(ModAlchemicalStats.PURITY) - 1);
    }


    public void applyTo(LivingEntity target) {
        applyTo(target, target, target, false);
    }

    /**
     * Applies resolved effects to {@code target}.
     * When {@code onlyIfAbsent} is true, non-instant effects are skipped if the target already has them.
     */
    public void applyTo(LivingEntity target, @Nullable Entity source, @Nullable Entity indirectSource, boolean onlyIfAbsent) {
        int amplifier = getAmplifier();
        int durationTicks = this.properties.durationTicks();

        for (Holder<MobEffect> effectHolder : this.resolvedEffects) {
            MobEffect effect = effectHolder.value();
            if (effect.isInstantenous()) {
                effect.applyInstantenousEffect(source, indirectSource, target, amplifier, 1.0);
            } else if (durationTicks > 0) {
                if (!onlyIfAbsent || !target.hasEffect(effectHolder)) {
                    target.addEffect(new MobEffectInstance(effectHolder, durationTicks, amplifier));
                }
            }
        }
    }

    /**
     * Applies a fractional sip of this potion relative to {@code standardDoseMb} (e.g. 5 mB out of 250 mB).
     * Accumulates duration onto existing matching effects instead of overwriting them.
     */
    public void applySipTo(LivingEntity target, int sipAmountMb, int standardDoseMb) {
        if (sipAmountMb <= 0 || standardDoseMb <= 0) {
            return;
        }
        double ratio = (double) sipAmountMb / standardDoseMb;
        int amplifier = getAmplifier();
        int totalDurationTicks = this.properties.durationTicks();
        int sipDurationTicks = totalDurationTicks > 0
                ? Math.max(1, (int) Math.round(totalDurationTicks * ratio))
                : 0;

        for (Holder<MobEffect> effectHolder : this.resolvedEffects) {
            if (effectHolder.value().isInstantenous()) {
                continue;
            }
            if (sipDurationTicks > 0) {
                MobEffectInstance existing = target.getEffect(effectHolder);
                if (existing != null && existing.getAmplifier() > amplifier) {
                    continue;
                }
                int newDuration = (existing != null && existing.getAmplifier() == amplifier)
                        ? existing.getDuration() + sipDurationTicks
                        : sipDurationTicks;
                target.addEffect(new MobEffectInstance(effectHolder, newDuration, amplifier));
            }
        }
    }

    public void applyInstantEffectsTo(LivingEntity target) {
        applyInstantEffectsTo(target, target, target);
    }

    /**
     * Applies only instantaneous {@link MobEffect}s at full strength (1.0) to {@code target}.
     */
    public void applyInstantEffectsTo(LivingEntity target, @Nullable Entity source, @Nullable Entity indirectSource) {
        int amplifier = getAmplifier();
        for (Holder<MobEffect> effectHolder : this.resolvedEffects) {
            MobEffect effect = effectHolder.value();
            if (effect.isInstantenous()) {
                effect.applyInstantenousEffect(source, indirectSource, target, amplifier, 1.0);
            }
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PotionLiquid other)) return false;
        return Objects.equals(this.properties, other.properties)
                && Objects.equals(this.resolvedEffects, other.resolvedEffects);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.properties, this.resolvedEffects);
    }

    public static Optional<PotionLiquid> from(ItemStack stack) {
        return Optional.ofNullable(stack.get(ModDataComponents.POTION_LIQUID.get()));
    }

    public static Optional<PotionLiquid> from(FluidStack stack) {
        return Optional.ofNullable(stack.get(ModDataComponents.POTION_LIQUID.get()));
    }

    public static final Codec<PotionLiquid> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    AlchemicalProperties.CODEC.optionalFieldOf("properties", AlchemicalProperties.EMPTY)
                            .forGetter(PotionLiquid::properties),
                    BuiltInRegistries.MOB_EFFECT.holderByNameCodec().listOf()
                            .optionalFieldOf("resolved_effects", List.of())
                            .forGetter(PotionLiquid::resolvedEffects),
                    CauldronAction.CODEC.listOf()
                            .optionalFieldOf("actions", List.of())
                            .forGetter(PotionLiquid::actions),
                    ComponentSerialization.CODEC
                            .optionalFieldOf("name")
                            .forGetter(PotionLiquid::name)
            ).apply(instance, PotionLiquid::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, PotionLiquid> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);
}
