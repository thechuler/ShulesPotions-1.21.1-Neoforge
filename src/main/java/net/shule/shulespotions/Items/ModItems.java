package net.shule.shulespotions.Items;


import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.shule.shulespotions.BrewingSystem.PotionLiquid;
import net.shule.shulespotions.Items.Custom.Bottles.DrinkableBottleItem;
import net.shule.shulespotions.Items.Custom.Spoons.SpoonItem;
import net.shule.shulespotions.Items.Custom.Spoons.StirEffects;
import net.shule.shulespotions.ShulesPotions;


public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ShulesPotions.MODID);

/*
    public static final RegistryObject<Item> POTION_BARREL = ITEMS.register(
            "potion_barrel", () -> new BucketItem(ModFluids.SOURCE_POTION_FLUID
                    ,new Item.Properties()));

    public static final DeferredItem<Item> SMALL_POTION_BOTTLE = ITEMS.register("small_potion_bottle", () -> new PotionLiquidBottleItem(new Item.Properties().stacksTo(1), 5, 250));

    public static final DeferredItem<Item> LARGE_POTION_BOTTLE = ITEMS.register("large_potion_bottle", () -> new PotionLiquidBottleItem(new Item.Properties().stacksTo(1), 10, 250 * 2));

    public static final DeferredItem<Item> BIG_POTION_BOTTLE = ITEMS.register("big_potion_bottle", () -> new PotionLiquidBottleItem(new Item.Properties().stacksTo(1), 15, 250 * 3));

    public static final DeferredItem<Item> THROWABLE_POTION_BOTTLE = ITEMS.register("throwable_potion_bottle",
            () -> new ThrowablePotionBottleItem(new Item.Properties().stacksTo(1), 0, 250));


    public static final DeferredItem<Item> EFFECT_CODEX = ITEMS.register("effect_codex", () -> new EffectCodex(new Item.Properties()));



    public static final DeferredItem<Item> GOLDEN_SPOON = ITEMS.register("golden_spoon", () -> new GoldenSpoon(new Item.Properties().stacksTo(1), "golden"));

    public static final DeferredItem<Item> DIAMOND_SPOON = ITEMS.register("diamond_spoon", () -> new DiamondSpoon(new Item.Properties().stacksTo(1), "diamond"));

    public static final DeferredItem<Item> STONE_SPOON = ITEMS.register("stone_spoon", () -> new StoneSpoon(new Item.Properties().stacksTo(1), "stone"));

    public static final DeferredItem<Item> IRON_SPOON = ITEMS.register("iron_spoon", () -> new IronSpoon(new Item.Properties().stacksTo(1), "iron"));

    public static final DeferredItem<Item> BASTION_SPOON = ITEMS.register("bastion_spoon", () -> new BastionSpoon(new Item.Properties().stacksTo(1), "bastion"));

    public static final DeferredItem<Item> SPONGE_SPOON = ITEMS.register("sponge_spoon", () -> new SpongeSpoon(new Item.Properties().stacksTo(1), "sponge"));

    public static final DeferredItem<Item> ENDER_SPOON = ITEMS.register("ender_spoon", () -> new EnderSpoon(new Item.Properties().stacksTo(1), "ender"));


    public static final DeferredItem<Item> PESTLE = ITEMS.register("pestle", () -> new Pestle(new Item.Properties()));


    public static final DeferredItem<Item> RECIPE_SCROLL = ITEMS.register("recipe_scroll", () -> new RecipeScroll(new Item.Properties()));

*/

    public static final DeferredItem<Item> SMALL_BOTTLE = ITEMS.register("small_bottle", () -> new DrinkableBottleItem(new Item.Properties().stacksTo(1), PotionLiquid.STANDARD_DOSE_MB));
    public static final DeferredItem<Item> WOODEN_SPOON = ITEMS.register("wooden_spoon", () -> new SpoonItem(
            new Item.Properties().stacksTo(1),
            "wooden", StirEffects::none));




    public static final DeferredItem<Item> MANDRAKE_SEED = ITEMS.register("mandrake_seed", () -> new Item(new Item.Properties().rarity(Rarity.COMMON)));
    public static final DeferredItem<Item> ALLAY_ESSENCE = ITEMS.register("allay_essence", () -> new Item(new Item.Properties().rarity(Rarity.COMMON)));
    public static final DeferredItem<Item> BAT_EAR = ITEMS.register("bat_ear", () -> new Item(new Item.Properties().rarity(Rarity.COMMON)));


    public static final DeferredItem<Item> ROTTEN_APPLE = ITEMS.register("rotten_apple", () ->
            new Item(new Item.Properties().rarity(Rarity.COMMON)
                    .food(new FoodProperties.Builder()
                            .saturationModifier(3)
                            .nutrition(4)
                            .effect(new MobEffectInstance(
                                            MobEffects.INFESTED, 200),
                                    0.2f)
                            .build())));

    public static final DeferredItem<Item> ROTTEN_CARROT = ITEMS.register("rotten_carrot", () ->
            new Item(new Item.Properties().rarity(Rarity.COMMON)
                    .food(new FoodProperties.Builder()
                            .saturationModifier(2)
                            .nutrition(2)
                            .effect(new MobEffectInstance(
                                            MobEffects.BAD_OMEN, 200),
                                    0.2f)
                            .build())));

    public static final DeferredItem<Item> ROTTEN_MELON_SLICE = ITEMS.register("rotten_melon_slice", () ->
            new Item(new Item.Properties().rarity(Rarity.COMMON)
                    .food(new FoodProperties.Builder()
                            .saturationModifier(3)
                            .nutrition(4)
                            .effect(new MobEffectInstance(
                                            MobEffects.OOZING, 200),
                                    0.2f)
                            .build())));

    public static final DeferredItem<Item> ROTTEN_FISH = ITEMS.register("rotten_fish", () ->
            new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .saturationModifier(4)
                            .nutrition(4)
                            .effect(new MobEffectInstance(MobEffects.POISON, 200), 0.2f)
                            .effect(new MobEffectInstance(MobEffects.CONFUSION, 200), 0.2f)
                            .build())));
/*
    public static final DeferredItem<Item> BUTTER = ITEMS.register("butter", () ->
            new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .saturationModifier(8)
                            .nutrition(10)
                            .effect(new MobEffectInstance(ModMobEffects.BUTTER_FINGERS.get(), 200), 0.4f)
                            .build())));*/

    public static final DeferredItem<Item> DOLPHIN_FIN = ITEMS.register("dolphin_fin", () ->
            new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .saturationModifier(8)
                            .nutrition(8)
                            .build())));

    public static final DeferredItem<Item> FERMENTED_CARROT = ITEMS.register("fermented_carrot", () ->
            new Item(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .saturationModifier(4)
                            .nutrition(4)
                            .build())));


    public static final DeferredItem<Item> GHAST_HEART = ITEMS.register("ghast_heart", () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));

    public static final DeferredItem<Item> RELIC_OF_INSTABILITY = ITEMS.register("relic_of_instability", () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));

    public static final DeferredItem<Item> EMERALD_DUST = ITEMS.register("emerald_dust", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> IRON_DUST = ITEMS.register("iron_dust", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> AMETHYST_DUST = ITEMS.register("amethyst_dust", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> GOLD_DUST = ITEMS.register("gold_dust", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> COPPER_DUST = ITEMS.register("copper_dust", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> DIAMOND_DUST = ITEMS.register("diamond_dust", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> CRUSHED_TOTEM = ITEMS.register("crushed_totem", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> CRUSHED_EYE = ITEMS.register("crushed_eye", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> NETHERITE_DUST = ITEMS.register("netherite_dust", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> FRAGMENTED_ENDER_PEARL = ITEMS.register("fragmented_ender_pearl", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> ONYX = ITEMS.register("onyx", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> BASTION_FRAGMENT = ITEMS.register("bastion_fragment", () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> NITRO_SPORES = ITEMS.register("nitro_spores", () -> new Item(new Item.Properties()));






    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
