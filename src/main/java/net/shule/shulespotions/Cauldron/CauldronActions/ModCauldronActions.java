package net.shule.shulespotions.Cauldron.CauldronActions;

import com.mojang.serialization.MapCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.shule.shulespotions.Cauldron.CauldronActions.Custom.DropItemAction;
import net.shule.shulespotions.Cauldron.CauldronActions.Custom.InteractionItemAction;
import net.shule.shulespotions.Registries.Custom.CauldronAction;
import net.shule.shulespotions.Registries.ModRegistries;
import net.shule.shulespotions.ShulesPotions;

public class ModCauldronActions {

        public static final DeferredRegister<MapCodec<? extends CauldronAction>> CAULDRON_ACTIONS =
                DeferredRegister.create(ModRegistries.CAULDRON_ACTION_REGISTRY, ShulesPotions.MODID);


        public static final DeferredHolder<MapCodec<? extends CauldronAction>,
                MapCodec<? extends CauldronAction>> DROP_ITEM = CAULDRON_ACTIONS.register(
                        "drop_item",()-> DropItemAction.CODEC);


        public static final DeferredHolder<MapCodec<? extends CauldronAction>,
            MapCodec<? extends CauldronAction>> INTERACTION_ITEM = CAULDRON_ACTIONS.register(
            "interaction_item",()-> InteractionItemAction.CODEC);
        public static void register(IEventBus eventBus) {
            CAULDRON_ACTIONS.register(eventBus);
        }


}
