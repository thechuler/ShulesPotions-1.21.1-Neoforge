package net.shule.shulespotions.Client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.shule.shulespotions.Items.Custom.Bottles.DrinkableBottleItem;
import net.shule.shulespotions.ShulesPotions;
import net.shule.shulespotions.Util.ColorUtils;
import org.jetbrains.annotations.Nullable;

public final class DrinkHudOverlay {

    private static final ResourceLocation TEX_BOTTOM =
            ResourceLocation.fromNamespaceAndPath(ShulesPotions.MODID, "textures/gui/drink_ui_bottom.png");
    private static final ResourceLocation TEX_TILE =
            ResourceLocation.fromNamespaceAndPath(ShulesPotions.MODID, "textures/gui/drink_ui_tile.png");
    private static final ResourceLocation TEX_TOP =
            ResourceLocation.fromNamespaceAndPath(ShulesPotions.MODID, "textures/gui/drink_ui_top.png");
    private static final ResourceLocation TEX_LIQUID =
            ResourceLocation.fromNamespaceAndPath(ShulesPotions.MODID, "textures/gui/drink_ui_liquid.png");

    private static final int HEIGHT = 12;
    private static final int BOTTOM_WIDTH = 5;
    private static final int TILE_WIDTH = 5;
    private static final int TOP_WIDTH = 10;
    private static final int LIQUID_OFFSET_X = 2;
    private static final int LIQUID_FRAMES = 7;
    private static final int LIQUID_TEX_HEIGHT = HEIGHT * LIQUID_FRAMES;
    private static final int LIQUID_FRAME_TICKS = 3;
    private static final int Y_OFFSET_FROM_BOTTOM = 52;

    private static final float HOLD_TICKS = 15.0F;
    private static final float FADE_TICKS = 15.0F;

    private static float fadeTicksRemaining = 0.0F;
    private static int cachedTotalSips = 0;
    private static int cachedFilledSips = 0;
    private static int cachedColor = 0x3F76E4;

    private DrinkHudOverlay() {}

    public static void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) {
            fadeTicksRemaining = 0.0F;
            return;
        }
        if (mc.options.hideGui) {
            return;
        }

        ItemStack activeStack = findActiveBottle(player);
        int fluidAmount = activeStack != null
                ? ((DrinkableBottleItem) activeStack.getItem()).getFluidAmount(activeStack)
                : 0;

        if (fluidAmount > 0) {
            updateCachedState((DrinkableBottleItem) activeStack.getItem(), activeStack, fluidAmount);
            fadeTicksRemaining = HOLD_TICKS + FADE_TICKS;
        } else {
            if (activeStack != null && fadeTicksRemaining > 0.0F) {
                cachedFilledSips = 0;
            }
            if (!tickFade(deltaTracker)) {
                return;
            }
        }

        if (cachedTotalSips <= 0) {
            return;
        }

        float alpha = Mth.clamp(fadeTicksRemaining / FADE_TICKS, 0.0F, 1.0F);
        int middleTiles = cachedTotalSips - 1;
        int totalWidth = BOTTOM_WIDTH + middleTiles * TILE_WIDTH + TOP_WIDTH;

        int startX = (guiGraphics.guiWidth() - totalWidth) / 2;
        int startY = guiGraphics.guiHeight() - Y_OFFSET_FROM_BOTTOM;

        RenderSystem.enableBlend();

        if (cachedFilledSips > 0) {
            float[] rgb = ColorUtils.intToRGB(cachedColor);
            RenderSystem.setShaderColor(rgb[0], rgb[1], rgb[2], alpha);

            int baseFrame = (int) ((player.level().getGameTime() / LIQUID_FRAME_TICKS) % LIQUID_FRAMES);
            int liquidStartX = startX + LIQUID_OFFSET_X;
            for (int i = 0; i < cachedFilledSips; i++) {
                int frame = (baseFrame + i) % LIQUID_FRAMES;
                guiGraphics.blit(TEX_LIQUID, liquidStartX + i * TILE_WIDTH, startY,
                        0, frame * HEIGHT, TILE_WIDTH, HEIGHT, TILE_WIDTH, LIQUID_TEX_HEIGHT);
            }
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);

        int x = startX;
        guiGraphics.blit(TEX_BOTTOM, x, startY, 0, 0, BOTTOM_WIDTH, HEIGHT, BOTTOM_WIDTH, HEIGHT);
        x += BOTTOM_WIDTH;

        for (int i = 0; i < middleTiles; i++) {
            guiGraphics.blit(TEX_TILE, x, startY, 0, 0, TILE_WIDTH, HEIGHT, TILE_WIDTH, HEIGHT);
            x += TILE_WIDTH;
        }

        guiGraphics.blit(TEX_TOP, x, startY, 0, 0, TOP_WIDTH, HEIGHT, TOP_WIDTH, HEIGHT);

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }

    private static @Nullable ItemStack findActiveBottle(Player player) {
        if (player.isUsingItem() && player.getUseItem().getItem() instanceof DrinkableBottleItem) {
            return player.getUseItem();
        }

        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        boolean mainIsBottle = main.getItem() instanceof DrinkableBottleItem;
        boolean offIsBottle = off.getItem() instanceof DrinkableBottleItem;

        if (mainIsBottle && ((DrinkableBottleItem) main.getItem()).getFluidAmount(main) > 0) {
            return main;
        }
        if (offIsBottle && ((DrinkableBottleItem) off.getItem()).getFluidAmount(off) > 0) {
            return off;
        }
        if (mainIsBottle) {
            return main;
        }
        return offIsBottle ? off : null;
    }

    private static boolean tickFade(DeltaTracker deltaTracker) {
        if (fadeTicksRemaining <= 0.0F) {
            return false;
        }
        fadeTicksRemaining -= deltaTracker.getGameTimeDeltaTicks();
        if (fadeTicksRemaining <= 0.0F) {
            fadeTicksRemaining = 0.0F;
            return false;
        }
        return true;
    }

    private static void updateCachedState(DrinkableBottleItem bottle, ItemStack stack, int fluidAmount) {
        int capacity = bottle.getCapacity();
        if (capacity <= 0) {
            cachedTotalSips = 0;
            cachedFilledSips = 0;
            return;
        }
        int totalSips = Mth.ceil((float) capacity / DrinkableBottleItem.SIP_AMOUNT_MB);
        cachedTotalSips = totalSips;
        cachedFilledSips = Mth.clamp(Mth.ceil((float) fluidAmount / DrinkableBottleItem.SIP_AMOUNT_MB), 1, totalSips);
        cachedColor = bottle.getPotionColor(stack);
    }
}
