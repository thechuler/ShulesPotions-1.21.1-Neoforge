package net.shule.shulespotions.BrewingSystem;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.shule.shulespotions.Registries.Custom.AlchemicalStat;
import net.shule.shulespotions.Registries.ModRegistries;
import net.shule.shulespotions.Util.ColorUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Immutable alchemical profile shared by ingredients, base fluids, and brews.
 * <p>
 * Numeric stats are backed by {@link ModRegistries#ALCHEMICAL_STAT_REGISTRY} so addons can register
 * custom stats. The canonical constructor does not clamp stat values so ingredient definitions
 * can carry negative deltas; bounds are enforced by {@link #combineWith} and the {@code with*} methods.
 */
public record AlchemicalProperties(
        int color,
        Map<Holder<AlchemicalStat>, Integer> stats,
        Map<ResourceLocation, Integer> effectWeights
) {
    public static final AlchemicalProperties EMPTY = new AlchemicalProperties();

    /**
     * Accepts either a hex string (e.g. "#3F76E4") or an integer (including -1 for unset color).
     */
    public static final Codec<Integer> COLOR_CODEC = Codec.either(Codec.INT, Codec.STRING).flatXmap(
            either -> either.map(
                    DataResult::success,
                    hex -> {
                        String trimmed = hex.trim();
                        if (trimmed.equals("-1") || trimmed.equalsIgnoreCase("none")) {
                            return DataResult.success(-1);
                        }
                        try {
                            return DataResult.success(ColorUtils.fromHex(trimmed));
                        } catch (NumberFormatException e) {
                            return DataResult.error(() -> "Invalid hex color: " + hex);
                        }
                    }
            ),
            color -> DataResult.success(color == -1 ? Either.left(-1) : Either.right(ColorUtils.toHex(color)))
    );

    public AlchemicalProperties {
        stats = stats != null ? Map.copyOf(stats) : Map.of();
        effectWeights = effectWeights != null ? Map.copyOf(effectWeights) : Map.of();
    }

    public AlchemicalProperties() {
        this(-1, Map.of(), Map.of());
    }

    public int getStat(Holder<AlchemicalStat> stat) {
        return this.stats.getOrDefault(stat, stat.value().defaultValue());
    }

    public int durationTicks() {
        return getStat(ModAlchemicalStats.DURATION) * 20;
    }

    public List<ResourceLocation> getPossibleEffects() {
        return List.copyOf(this.effectWeights.keySet());
    }

    public int getEffectChance(ResourceLocation effect) {
        return this.effectWeights.getOrDefault(effect, 0);
    }

    public AlchemicalProperties withColor(int color) {
        return new AlchemicalProperties(color, this.stats, this.effectWeights);
    }

    public AlchemicalProperties withStats(Map<Holder<AlchemicalStat>, Integer> stats) {
        return new AlchemicalProperties(this.color, stats, this.effectWeights);
    }

    public AlchemicalProperties withStat(Holder<AlchemicalStat> statHolder, int value) {
        AlchemicalStat stat = statHolder.value();
        int clamped = stat.clamp(value);
        Map<Holder<AlchemicalStat>, Integer> updated = new HashMap<>(this.stats);
        if (clamped == stat.defaultValue()) {
            updated.remove(statHolder);
        } else {
            updated.put(statHolder, clamped);
        }
        return new AlchemicalProperties(this.color, updated, this.effectWeights);
    }

    public AlchemicalProperties addStat(Holder<AlchemicalStat> statHolder, int delta) {
        AlchemicalStat stat = statHolder.value();
        int combined = stat.combine(getStat(statHolder), delta);
        return withStat(statHolder, combined);
    }

    public AlchemicalProperties withEffectWeights(Map<ResourceLocation, Integer> effectWeights) {
        return new AlchemicalProperties(this.color, this.stats, effectWeights);
    }

    public AlchemicalProperties withEffectWeight(ResourceLocation effect, int weight) {
        Map<ResourceLocation, Integer> updated = new HashMap<>(this.effectWeights);
        if (weight == 0) {
            updated.remove(effect);
        } else {
            updated.put(effect, Mth.clamp(weight, -100, 100));
        }
        return new AlchemicalProperties(this.color, this.stats, updated);
    }

    public AlchemicalProperties addEffectWeight(ResourceLocation effect, int delta) {
        return withEffectWeight(effect, getEffectChance(effect) + delta);
    }



    /**
     * Merges another profile (e.g. an ingredient) into this one, combining each stat via
     * {@link AlchemicalStat#combine}, mixing colors, and clamping effect weights.
     */
    public AlchemicalProperties combineWith(AlchemicalProperties ingredient) {
        Map<Holder<AlchemicalStat>, Integer> combinedStats = new HashMap<>(this.stats);
        ingredient.stats().forEach((statHolder, added) -> {
            AlchemicalStat stat = statHolder.value();
            int current = combinedStats.getOrDefault(statHolder, stat.defaultValue());
            int result = stat.combine(current, added);
            if (result == stat.defaultValue()) {
                combinedStats.remove(statHolder);
            } else {
                combinedStats.put(statHolder, result);
            }
        });

        Map<ResourceLocation, Integer> combinedEffects = new HashMap<>(this.effectWeights);
        ingredient.effectWeights().forEach((effect, weight) -> {
            int newWeight = combinedEffects.getOrDefault(effect, 0) + weight;
            if (newWeight == 0) {
                combinedEffects.remove(effect);
            } else {
                combinedEffects.put(effect, Mth.clamp(newWeight, -100, 100));
            }
        });

        int mixedColor;
        if (this.color == -1) {
            mixedColor = ingredient.color();
        } else if (ingredient.color() == -1) {
            mixedColor = this.color;
        } else {
            mixedColor = ColorUtils.mixColors(this.color, ingredient.color());
        }

        return new AlchemicalProperties(mixedColor, combinedStats, combinedEffects);
    }

    public static final Codec<AlchemicalProperties> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    COLOR_CODEC.optionalFieldOf("color", -1).forGetter(AlchemicalProperties::color),
                    Codec.unboundedMap(ModRegistries.ALCHEMICAL_STAT_REGISTRY.holderByNameCodec(), Codec.INT)
                            .optionalFieldOf("stats", Map.of())
                            .forGetter(AlchemicalProperties::stats),
                    Codec.unboundedMap(ResourceLocation.CODEC, Codec.INT)
                            .optionalFieldOf("effects", Map.of())
                            .forGetter(AlchemicalProperties::effectWeights)
            ).apply(instance, AlchemicalProperties::new)
    );
}
