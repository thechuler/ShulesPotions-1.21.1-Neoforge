package net.shule.shulespotions.Registries.Custom;

/**
 * Registry-backed definition of a numeric alchemical stat (bounds, default value, and combination rule).
 * Subclass and register in {@link net.shule.shulespotions.Registries.ModRegistries#ALCHEMICAL_STAT_KEY}
 * to add custom stats or override {@link #combine}.
 */
public class AlchemicalStat {
    private final int min;
    private final int max;
    private final int defaultValue;

    public AlchemicalStat(int min, int max, int defaultValue) {
        this.min = min;
        this.max = max;
        this.defaultValue = defaultValue;
    }

    public int min() {
        return min;
    }

    public int max() {
        return max;
    }

    public int defaultValue() {
        return defaultValue;
    }

    public int clamp(int value) {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Combines an existing stat value with an incoming delta (e.g. from an ingredient).
     */
    public int combine(int currentValue, int addedValue) {
        return clamp(currentValue + addedValue);
    }
}
