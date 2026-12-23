package net.shule.shulespotions.BrewingSystem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.shule.shulespotions.DataMaps.ModDataMaps;
import net.shule.shulespotions.Registries.Custom.AlchemicalStat;
import net.shule.shulespotions.Registries.ModRegistries;
import net.shule.shulespotions.Util.ColorUtils;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Generates procedural, translatable names for finalized {@link PotionLiquid}s.
 * DataMap-driven and compatible with custom {@link AlchemicalStat}s and {@link MobEffect}s:
 * <ul>
 *     <li>Prefixes: {@link ModDataMaps#STAT_NAME_PREFIXES} ({@code data/<ns>/data_maps/shulespotions/alchemical_stat/name_prefixes.json})</li>
 *     <li>Nouns: {@link ModDataMaps#STAT_NAME_NOUNS} ({@code data/<ns>/data_maps/shulespotions/alchemical_stat/name_nouns.json})</li>
 *     <li>Suffixes: {@link ModDataMaps#EFFECT_NAME_SUFFIXES} ({@code data/<ns>/data_maps/mob_effect/name_suffixes.json})</li>
 * </ul>
 */
public final class PotionNameGenerator {

    private static final float MIN_NAME_BRIGHTNESS = 0.45F;

    private static final String FORMAT_FULL = "potion_name.shulespotions.format_full";
    private static final String FORMAT_NO_SUFFIX = "potion_name.shulespotions.format_no_suffix";
    private static final String FORMAT_NO_PREFIX = "potion_name.shulespotions.format_no_prefix";
    private static final String SUFFIX_EFFECT_FORMAT = "potion_name.shulespotions.suffix.of_effect";

    private static final String PREFIX_KEY_BASE = "potion_name.shulespotions.prefix.";
    private static final String NOUN_KEY_BASE = "potion_name.shulespotions.noun.";
    private static final String SUFFIX_KEY_BASE = "potion_name.shulespotions.suffix.";
    private static final String FALLBACK_NOUN_KEY = NOUN_KEY_BASE + "brew";

    private PotionNameGenerator() {}

    public static @Nullable Component generate(PotionLiquid potion, RandomSource random) {
        AlchemicalProperties props = potion.properties();
        List<Holder<MobEffect>> effects = potion.resolvedEffects();

        Optional<Component> prefix = pickFromStatDataMap(props, ModDataMaps.STAT_NAME_PREFIXES, PREFIX_KEY_BASE, random);
        Component noun = pickFromStatDataMap(props, ModDataMaps.STAT_NAME_NOUNS, NOUN_KEY_BASE, random)
                .orElseGet(() -> Component.translatable(FALLBACK_NOUN_KEY));
        Optional<Component> suffix = pickSuffix(effects, random);

        MutableComponent combined;
        if (prefix.isPresent() && suffix.isPresent()) {
            combined = Component.translatable(FORMAT_FULL, prefix.get(), noun, suffix.get());
        } else if (prefix.isPresent()) {
            combined = Component.translatable(FORMAT_NO_SUFFIX, prefix.get(), noun);
        } else if (suffix.isPresent()) {
            combined = Component.translatable(FORMAT_NO_PREFIX, noun, suffix.get());
        } else {
            combined = noun.copy();
        }
        pickAmplifier(props).ifPresent(amp -> combined.append(" ").append(amp));

        return applyStyle(combined, props);
    }

    private static Optional<Component> pickFromStatDataMap(
            AlchemicalProperties props,
            DataMapType<AlchemicalStat, List<StatNameRule>> dataMap,
            String keyPrefix,
            RandomSource random
    ) {
        List<List<String>> matchingPools = new ArrayList<>();

        ModRegistries.ALCHEMICAL_STAT_REGISTRY.holders().forEach(statHolder -> {
            List<StatNameRule> rules = statHolder.getData(dataMap);
            if (rules == null || rules.isEmpty()) {
                return;
            }
            int value = props.getStat(statHolder);
            for (StatNameRule rule : rules) {
                if (rule.matches(value)) {
                    matchingPools.add(rule.entries());
                }
            }
        });

        if (matchingPools.isEmpty()) {
            return Optional.empty();
        }

        List<String> chosenPool = matchingPools.get(random.nextInt(matchingPools.size()));
        return Optional.of(pickTranslatable(keyPrefix, chosenPool, random));
    }

    private static Optional<Component> pickSuffix(List<Holder<MobEffect>> effects, RandomSource random) {
        if (effects.isEmpty()) {
            return Optional.empty();
        }

        Holder<MobEffect> primary = effects.getFirst();
        List<String> poeticIds = primary.getData(ModDataMaps.EFFECT_NAME_SUFFIXES);
        if (poeticIds != null && !poeticIds.isEmpty()) {
            String effectPath = primary.unwrapKey()
                    .map(key -> key.location().getPath())
                    .orElse(null);
            if (effectPath != null) {
                return Optional.of(pickTranslatable(SUFFIX_KEY_BASE + effectPath + ".", poeticIds, random));
            }
        }

        return Optional.of(Component.translatable(SUFFIX_EFFECT_FORMAT, primary.value().getDisplayName()));
    }

    private static MutableComponent applyStyle(MutableComponent name, AlchemicalProperties props) {
        int rawColor = props.color();
        if (rawColor == -1) {
            return name.withStyle(ChatFormatting.WHITE);
        }
        int readableColor = ColorUtils.ensureMinBrightness(rawColor, MIN_NAME_BRIGHTNESS);
        return name.withStyle(style -> style.withColor(readableColor));
    }

    private static Component pickTranslatable(String keyPrefix, List<String> ids, RandomSource random) {
        return Component.translatable(keyPrefix + ids.get(random.nextInt(ids.size())));
    }

    private static Optional<Component> pickAmplifier(AlchemicalProperties properties){
        int amplifier = properties.getStat(ModAlchemicalStats.PURITY);
        if(amplifier <= 1) {
            return Optional.empty();
        }
        if (amplifier <= 10){
            return Optional.of(Component.translatable("enchantment.level." + amplifier));
        }
        return Optional.of(Component.literal(String.valueOf(amplifier)));
    }
}
