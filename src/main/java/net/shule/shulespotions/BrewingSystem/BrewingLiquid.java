package net.shule.shulespotions.BrewingSystem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.shule.shulespotions.DataComponents.ModDataComponents;
import net.shule.shulespotions.Registries.Custom.CauldronAction;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * Unfinished brewing mixture stored in cauldrons or intermediate containers.
 * Transitions into an immutable {@link PotionLiquid} via {@link #resolve}.
 */
public record BrewingLiquid(
        AlchemicalProperties properties,
        List<CauldronAction> actions
) {

    public static final BrewingLiquid EMPTY = new BrewingLiquid(AlchemicalProperties.EMPTY, List.of());

    public BrewingLiquid {
        properties = properties != null ? properties : AlchemicalProperties.EMPTY;
        actions = actions != null ? List.copyOf(actions) : List.of();
    }

    public BrewingLiquid(AlchemicalProperties properties) {
        this(properties, List.of());
    }

    public BrewingLiquid add(AlchemicalProperties ingredient) {
        return new BrewingLiquid(this.properties.combineWith(ingredient), this.actions);
    }

    public BrewingLiquid modify(UnaryOperator<AlchemicalProperties> modifier) {
        return new BrewingLiquid(modifier.apply(this.properties), this.actions);
    }

    public BrewingLiquid withAction(CauldronAction action) {
        List<CauldronAction> updated = new ArrayList<>(this.actions.size() + 1);
        updated.addAll(this.actions);
        updated.add(action);
        return new BrewingLiquid(this.properties, updated);
    }

    public int actionCount() {
        int count = 0;
        for (CauldronAction action : this.actions) {
            if (action.countsAsAction()) {
                count++;
            }
        }
        return count;
    }

    public PotionLiquid resolve(int maxEffectCount, RandomSource random) {
        return resolve(maxEffectCount, random, holder -> true);
    }

    /**
     * Resolves effect weights by descending priority up to {@code maxEffectCount},
     * rolling each effect's percentage chance and filtering with {@code canResolveEffect}.
     */
    public PotionLiquid resolve(int maxEffectCount, RandomSource random, Predicate<Holder<MobEffect>> canResolveEffect) {
        Map<ResourceLocation, Integer> weights = this.properties.effectWeights();
        List<Holder<MobEffect>> result = new ArrayList<>();

        List<Map.Entry<ResourceLocation, Integer>> sortedEntries = new ArrayList<>(weights.entrySet());
        sortedEntries.sort((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()));

        int limit = Math.min(sortedEntries.size(), maxEffectCount);

        for (int i = 0; i < limit; i++) {
            Map.Entry<ResourceLocation, Integer> entry = sortedEntries.get(i);
            int chance = entry.getValue();

            if (chance > 0 && random.nextInt(100) < chance) {
                BuiltInRegistries.MOB_EFFECT.getHolder(entry.getKey()).ifPresent(holder -> {
                    if (canResolveEffect.test(holder)) {
                        result.add(holder);
                    }
                });
            }
        }

        PotionLiquid potion = new PotionLiquid(this.properties, result, this.actions);
        return potion.withName(PotionNameGenerator.generate(potion, random));
    }

    public static Optional<BrewingLiquid> from(ItemStack stack) {
        return Optional.ofNullable(stack.get(ModDataComponents.BREWING_LIQUID.get()));
    }

    public static Optional<BrewingLiquid> from(FluidStack stack) {
        return Optional.ofNullable(stack.get(ModDataComponents.BREWING_LIQUID.get()));
    }

    public static final Codec<BrewingLiquid> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    AlchemicalProperties.CODEC.optionalFieldOf("properties", AlchemicalProperties.EMPTY)
                            .forGetter(BrewingLiquid::properties),
                    CauldronAction.CODEC.listOf().optionalFieldOf("actions", List.of())
                            .forGetter(BrewingLiquid::actions)
            ).apply(instance, BrewingLiquid::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, BrewingLiquid> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);
}
