package net.shule.shulespotions.Cauldron;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.shule.shulespotions.BrewingSystem.AlchemicalProperties;

public record CauldronConfig(
        int maxActions,
        int maxEffects,
        int maxComplexity,
        int tankCapacity,
        int stabilityThreshold,
        AlchemicalProperties baseStats
) {
    public static final Codec<CauldronConfig> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("max_actions").forGetter(CauldronConfig::maxActions),
            Codec.INT.fieldOf("max_effects").forGetter(CauldronConfig::maxEffects),
            Codec.INT.fieldOf("max_complexity").forGetter(CauldronConfig::maxComplexity),
            Codec.INT.optionalFieldOf("tank_capacity", 1000).forGetter(CauldronConfig::tankCapacity),
            Codec.INT.optionalFieldOf("stability_threshold", 10).forGetter(CauldronConfig::stabilityThreshold),
            AlchemicalProperties.CODEC.optionalFieldOf("base_stats", AlchemicalProperties.EMPTY).forGetter(CauldronConfig::baseStats)
    ).apply(instance, CauldronConfig::new));

    public CauldronConfig {
        if (maxActions <= 0) throw new IllegalArgumentException("maxActions must be > 0");
        if (maxEffects <= 0) throw new IllegalArgumentException("maxEffects must be > 0");
        if (maxComplexity < 1) throw new IllegalArgumentException("maxComplexity must be >= 1");
        if (tankCapacity <= 0) throw new IllegalArgumentException("tankCapacity must be > 0");
        if (stabilityThreshold <= 0) throw new IllegalArgumentException("stabilityThreshold must be > 0");
        baseStats = baseStats != null ? baseStats : AlchemicalProperties.EMPTY;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private int maxActions = 4;
        private int maxEffects = 4;
        private int maxComplexity = 1;
        private int tankCapacity = 1000;
        private int stabilityThreshold = 10;
        private AlchemicalProperties baseStats = AlchemicalProperties.EMPTY;

        public Builder maxActions(int maxActions) { this.maxActions = maxActions; return this; }

        public Builder maxEffects(int maxEffects) { this.maxEffects = maxEffects; return this; }

        public Builder maxComplexity(int maxComplexity) { this.maxComplexity = maxComplexity; return this; }

        public Builder tankCapacity(int tankCapacity) { this.tankCapacity = tankCapacity; return this; }

        public Builder stabilityThreshold(int stabilityThreshold) { this.stabilityThreshold = stabilityThreshold; return this; }

        public Builder baseStats(AlchemicalProperties baseStats) { this.baseStats = baseStats; return this; }

        public CauldronConfig build() {
            return new CauldronConfig(maxActions, maxEffects, maxComplexity, tankCapacity,stabilityThreshold,baseStats);
        }
    }

}
