package net.shule.shulespotions.DataGen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.shule.shulespotions.Items.ModItems;
import net.shule.shulespotions.ShulesPotions;



public class ProviderItemModel extends ItemModelProvider {
    public ProviderItemModel(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, ShulesPotions.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
      //  basicItem(ModItems.EFFECT_CODEX);
        basicItem(ModItems.ROTTEN_FISH.get());
        basicItem(ModItems.ROTTEN_MELON_SLICE.get());
        basicItem(ModItems.ROTTEN_CARROT.get());
        basicItem(ModItems.ONYX.get());
        basicItem(ModItems.IRON_DUST.get());
        basicItem(ModItems.EMERALD_DUST.get());
        basicItem(ModItems.DIAMOND_DUST.get());
        basicItem(ModItems.COPPER_DUST.get());
        basicItem(ModItems.AMETHYST_DUST.get());
        basicItem(ModItems.CRUSHED_EYE.get());
        basicItem(ModItems.GOLD_DUST.get());
        basicItem(ModItems.NETHERITE_DUST.get());
      //  basicItem(ModItems.PESTLE);
        basicItem(ModItems.GHAST_HEART.get());
        basicItem(ModItems.ROTTEN_APPLE.get());
        basicItem(ModItems.MANDRAKE_SEED.get());
        basicItem(ModItems.BASTION_FRAGMENT.get());
        basicItem(ModItems.BAT_EAR.get());
        basicItem(ModItems.ALLAY_ESSENCE.get());
        basicItem(ModItems.FRAGMENTED_ENDER_PEARL.get());
      //  basicItem(ModItems.BUTTER);
        basicItem(ModItems.NITRO_SPORES.get());
        basicItem(ModItems.CRUSHED_TOTEM.get());
        basicItem(ModItems.DOLPHIN_FIN.get());
        basicItem(ModItems.FERMENTED_CARROT.get());
        basicItem(ModItems.SMALL_POTION_BOTTLE.get());

    }





/*

    private ItemModelBuilder handheldItem(RegistryObject<Item> item) {
        return withExistingParent(item.getId().getPath(),
                 ResourceLocation.parse("item/handheld")).texture("layer0",
                 ResourceLocation.fromNamespaceAndPath(ShulesPotions.MODID,"item/" + item.getId().getPath()));
    }
    */



}
