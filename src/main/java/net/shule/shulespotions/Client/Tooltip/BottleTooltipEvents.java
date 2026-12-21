package net.shule.shulespotions.Client.Tooltip;

import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.shule.shulespotions.Items.Custom.Bottles.AbstractBottleItem;
import net.shule.shulespotions.ShulesPotions;
import net.shule.shulespotions.Util.ColorUtils;

/**
 * Tints the tooltip border with the potion's liquid color when hovering filled bottles.
 */
@EventBusSubscriber(modid = ShulesPotions.MODID, value = Dist.CLIENT)
public final class BottleTooltipEvents {

    private static final int DARK_ANCHOR = 0xFF100818;

    private BottleTooltipEvents() {}

    @SubscribeEvent
    public static void onTooltipColor(RenderTooltipEvent.Color event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof AbstractBottleItem bottle)) {
            return;
        }
        if (bottle.getFluidAmount(stack) <= 0) {
            return;
        }

        int potionRgb = ColorUtils.ensureMinBrightness(bottle.getPotionColor(stack), 0.50F);
        int borderStart = 0xCC000000 | potionRgb;
        int borderEnd = ColorUtils.lerpColor(0xFF000000 | potionRgb, DARK_ANCHOR, 0.60F);
        borderEnd = (0xCC << 24) | (borderEnd & 0xFFFFFF);

        event.setBorderStart(borderStart);
        event.setBorderEnd(borderEnd);
    }
}
