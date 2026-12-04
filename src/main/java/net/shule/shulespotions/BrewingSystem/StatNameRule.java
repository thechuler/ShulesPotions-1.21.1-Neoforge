package net.shule.shulespotions.BrewingSystem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;
import java.util.Optional;

/**
 * Data-driven rule mapping an {@link net.shule.shulespotions.Registries.Custom.AlchemicalStat} value range
 * to a list of short translation entry IDs (e.g. {@code "sweet"}, {@code "elixir"}).
 */
public record StatNameRule(
        Optional<Integer> min,
        Optional<Integer> max,
        List<String> entries
) {
    public StatNameRule {
        min = min != null ? min : Optional.empty();
        max = max != null ? max : Optional.empty();
        entries = entries != null ? List.copyOf(entries) : List.of();
    }

    public boolean matches(int value) {
        if (min.isPresent() && value < min.get()) return false;
        if (max.isPresent() && value > max.get()) return false;
        return !entries.isEmpty();
    }

    public static final Codec<StatNameRule> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.optionalFieldOf("min").forGetter(StatNameRule::min),
                    Codec.INT.optionalFieldOf("max").forGetter(StatNameRule::max),
                    Codec.STRING.listOf().fieldOf("entries").forGetter(StatNameRule::entries)
            ).apply(instance, StatNameRule::new)
    );
}
