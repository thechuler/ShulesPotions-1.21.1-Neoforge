package net.shule.shulespotions.Client.Tooltip;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.shule.shulespotions.Items.Custom.Bottles.BottleTooltipComponent;
import net.shule.shulespotions.ShulesPotions;
import net.shule.shulespotions.Util.ColorUtils;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

import java.util.List;
import java.util.Locale;


public class ClientBottleTooltip implements ClientTooltipComponent {

    private static final ResourceLocation TEX_SIP =
            ResourceLocation.fromNamespaceAndPath(ShulesPotions.MODID, "textures/gui/sip.png");
    private static final int SIP_TEX_SIZE = 16;

    private static final int MIN_WIDTH = 120;

    private static final int TOP_PADDING = 2;
    private static final int LINE_HEIGHT = 10;
    private static final int SECTION_GAP = 3;
    private static final int DIVIDER_HEIGHT = 9;
    private static final int DIVIDER_TEXT_GAP = 4;

    private static final int SIP_ICON_SIZE = 9;
    private static final int SIP_ICON_GAP = 3;

    private static final int EFFECT_ICON_SIZE = 10;
    private static final int EFFECT_ICON_GAP = 4;
    private static final int EFFECT_ROW_HEIGHT = 12;
    private static final int BOTTOM_PADDING = 1;

    private static final int COLOR_LABEL = 0xFFA8A8B8;
    private static final int COLOR_VALUE = 0xFFE6E6E6;
    private static final int COLOR_NO_EFFECTS = 0xFF7A7A7A;
    private static final int COLOR_DIVIDER_TEXT = 0xFF9A9AAA;

    private final BottleTooltipComponent data;
    private final boolean showDetails;

    private final Component durationLine;
    private final Component effectsHeader;
    private final Component detailsHeader;
    private final Component noEffectsText;

    private final Component shiftHintLine;
    private final Component sipsDetailLine;
    private final Component dosesDetailLine;
    private final Component flavorDetailLine;

    public ClientBottleTooltip(BottleTooltipComponent data) {
        this.data = data;
        this.showDetails = Screen.hasShiftDown();

        int accentColor = ColorUtils.ensureMinBrightness(data.color(), 0.55F);

        Component durationValue = formatDuration(data.totalDurationTicks(), data.hasInstantEffect());
        this.durationLine = Component.translatable("tooltip.shulespotions.bottle.duration")
                .withStyle(style -> style.withColor(COLOR_LABEL))
                .append(Component.literal(": ").withStyle(style -> style.withColor(COLOR_LABEL)))
                .append(durationValue.copy().withStyle(style -> style.withColor(COLOR_VALUE)));

        this.effectsHeader = Component.translatable("tooltip.shulespotions.bottle.section.effects");
        this.detailsHeader = Component.translatable("tooltip.shulespotions.bottle.section.details");
        this.noEffectsText = Component.translatable("tooltip.shulespotions.bottle.no_effects");

        this.shiftHintLine = Component.translatable(
                "tooltip.shulespotions.bottle.shift_hint",
                Component.literal("Shift").withStyle(ChatFormatting.GRAY)
        ).withStyle(ChatFormatting.DARK_GRAY);

        this.sipsDetailLine = Component.translatable("tooltip.shulespotions.bottle.sips")
                .withStyle(style -> style.withColor(COLOR_LABEL))
                .append(Component.literal(": ").withStyle(style -> style.withColor(COLOR_LABEL)))
                .append(Component.literal("x" + data.remainingSips()).withStyle(style -> style.withColor(accentColor)));

        String dosesFormatted = formatDoses(data.remainingDoses()) + " / " + formatDoses(data.maxDoses());
        this.dosesDetailLine = Component.translatable("tooltip.shulespotions.bottle.doses")
                .withStyle(style -> style.withColor(COLOR_LABEL))
                .append(Component.literal(": ").withStyle(style -> style.withColor(COLOR_LABEL)))
                .append(Component.literal(dosesFormatted).withStyle(style -> style.withColor(COLOR_VALUE)));

        int flavorColor = resolveFlavorColor(data.flavor());
        String flavorNum = data.flavor() > 0 ? "+" + data.flavor() : Integer.toString(data.flavor());
        this.flavorDetailLine = Component.translatable("tooltip.shulespotions.bottle.flavor")
                .withStyle(style -> style.withColor(COLOR_LABEL))
                .append(Component.literal(": ").withStyle(style -> style.withColor(COLOR_LABEL)))
                .append(Component.literal(flavorNum).withStyle(style -> style.withColor(flavorColor)));
    }

    @Override
    public int getWidth(@NotNull Font font) {
        int width = MIN_WIDTH;

        width = Math.max(width, + font.width(durationLine));

        List<Holder<MobEffect>> effects = data.effects();
        if (effects.isEmpty()) {
            width = Math.max(width, font.width(noEffectsText));
        } else {
            for (Holder<MobEffect> holder : effects) {
                int rowWidth = EFFECT_ICON_SIZE + EFFECT_ICON_GAP + font.width(holder.value().getDisplayName());
                width = Math.max(width, rowWidth);
            }
        }

        if (showDetails) {
            width = Math.max(width, SIP_ICON_SIZE + SIP_ICON_GAP + font.width(sipsDetailLine));
            width = Math.max(width, font.width(dosesDetailLine));
            width = Math.max(width, font.width(flavorDetailLine));
        } else {
            width = Math.max(width, font.width(shiftHintLine));
        }

        return width;
    }

    @Override
    public int getHeight() {
        int height = TOP_PADDING;
        height += LINE_HEIGHT + SECTION_GAP;
        height += DIVIDER_HEIGHT + SECTION_GAP;
        int effectCount = data.effects().size();
        height += effectCount == 0 ? LINE_HEIGHT : effectCount * EFFECT_ROW_HEIGHT;
        height += SECTION_GAP;
        if (showDetails) {
            height += DIVIDER_HEIGHT + SECTION_GAP;
            height += LINE_HEIGHT * 3;
        } else {
            height += LINE_HEIGHT;
        }
        height += BOTTOM_PADDING;
        return height;
    }

    @Override
    public void renderImage(@NotNull Font font, int x, int y, @NotNull GuiGraphics guiGraphics) {
        int width = getWidth(font);
        int cursorY = y + TOP_PADDING;

        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        cursorY += LINE_HEIGHT + SECTION_GAP;


        drawLabeledDividerLines(guiGraphics, font, x, cursorY, width, effectsHeader, data.color());
        cursorY += DIVIDER_HEIGHT + SECTION_GAP;


        List<Holder<MobEffect>> effects = data.effects();
        if (effects.isEmpty()) {
            cursorY += LINE_HEIGHT;
        } else {
            var textureManager = Minecraft.getInstance().getMobEffectTextures();
            for (Holder<MobEffect> holder : effects) {
                TextureAtlasSprite sprite = textureManager.get(holder);
                int spriteY = cursorY + (EFFECT_ROW_HEIGHT - EFFECT_ICON_SIZE) / 2 - 1;
                guiGraphics.blit(x, spriteY, 0, EFFECT_ICON_SIZE, EFFECT_ICON_SIZE, sprite);
                cursorY += EFFECT_ROW_HEIGHT;
            }
        }
        cursorY += SECTION_GAP;


        if (showDetails) {
            drawLabeledDividerLines(guiGraphics, font, x, cursorY, width, detailsHeader, data.color());
            cursorY += DIVIDER_HEIGHT + SECTION_GAP;

            float[] rgb = ColorUtils.intToRGB(ColorUtils.ensureMinBrightness(data.color(), 0.35F));
            RenderSystem.setShaderColor(rgb[0], rgb[1], rgb[2], 1.0F);
            int sipIconY = cursorY + (LINE_HEIGHT - SIP_ICON_SIZE) / 2 - 1;
            guiGraphics.blit(TEX_SIP, x, sipIconY, SIP_ICON_SIZE, SIP_ICON_SIZE,
                    0, 0, SIP_TEX_SIZE, SIP_TEX_SIZE, SIP_TEX_SIZE, SIP_TEX_SIZE);
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }

    @Override
    public void renderText(@NotNull Font font, int mouseX, int mouseY, @NotNull Matrix4f matrix, @NotNull MultiBufferSource.BufferSource bufferSource) {
        int width = getWidth(font);
        int cursorY = mouseY + TOP_PADDING;

        drawText(font, durationLine, mouseX, cursorY, COLOR_VALUE, matrix, bufferSource);
        cursorY += LINE_HEIGHT + SECTION_GAP;


        drawCenteredText(font, effectsHeader, mouseX, cursorY, width, COLOR_DIVIDER_TEXT, matrix, bufferSource);
        cursorY += DIVIDER_HEIGHT + SECTION_GAP;


        List<Holder<MobEffect>> effects = data.effects();
        if (effects.isEmpty()) {
            drawText(font, noEffectsText, mouseX, cursorY, COLOR_NO_EFFECTS, matrix, bufferSource);
            cursorY += LINE_HEIGHT;
        } else {
            int textX = mouseX + EFFECT_ICON_SIZE + EFFECT_ICON_GAP;
            for (Holder<MobEffect> holder : effects) {
                MobEffect effect = holder.value();
                int readableColor = 0xFF000000 | ColorUtils.ensureMinBrightness(effect.getColor(), 0.55F);
                int textY = cursorY + (EFFECT_ROW_HEIGHT - font.lineHeight) / 2;
                drawText(font, effect.getDisplayName(), textX, textY, readableColor, matrix, bufferSource);
                cursorY += EFFECT_ROW_HEIGHT;
            }
        }
        cursorY += SECTION_GAP;


        if (showDetails) {
            drawCenteredText(font, detailsHeader, mouseX, cursorY, width, COLOR_DIVIDER_TEXT, matrix, bufferSource);
            cursorY += DIVIDER_HEIGHT + SECTION_GAP;

            drawText(font, sipsDetailLine, mouseX + SIP_ICON_SIZE + SIP_ICON_GAP, cursorY, COLOR_VALUE, matrix, bufferSource);
            cursorY += LINE_HEIGHT;
            drawText(font, dosesDetailLine, mouseX, cursorY, COLOR_VALUE, matrix, bufferSource);
            cursorY += LINE_HEIGHT;
            drawText(font, flavorDetailLine, mouseX, cursorY, COLOR_VALUE, matrix, bufferSource);
        } else {
            drawText(font, shiftHintLine, mouseX, cursorY, COLOR_NO_EFFECTS, matrix, bufferSource);
        }
    }



    private static void drawText(Font font, Component text, int x, int y, int color, Matrix4f matrix, MultiBufferSource.BufferSource bufferSource) {
        font.drawInBatch(text, x, y, color, true, matrix, bufferSource, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
    }

    private static void drawCenteredText(Font font, Component text, int x, int y, int totalWidth, int color, Matrix4f matrix, MultiBufferSource.BufferSource bufferSource) {
        int textX = x + (totalWidth - font.width(text)) / 2;
        drawText(font, text, textX, y, color, matrix, bufferSource);
    }

    private static void drawLabeledDividerLines(GuiGraphics guiGraphics, Font font, int x, int y, int width, Component label, int rgbColor) {
        int lineColor = 0x66000000 | ColorUtils.ensureMinBrightness(rgbColor, 0.45F);
        int lineY = y + DIVIDER_HEIGHT / 2;

        int textW = font.width(label);
        int textStart = x + (width - textW) / 2;
        int leftEnd = textStart - DIVIDER_TEXT_GAP;
        int rightStart = textStart + textW + DIVIDER_TEXT_GAP;

        if (leftEnd > x) {
            guiGraphics.fill(x, lineY, leftEnd, lineY + 1, lineColor);
        }
        if (rightStart < x + width) {
            guiGraphics.fill(rightStart, lineY, x + width, lineY + 1, lineColor);
        }
    }



    private static Component formatDuration(int durationTicks, boolean hasInstantEffect) {
        if (durationTicks > 0) {
            int totalSeconds = Math.max(1, Math.round(durationTicks / 20.0F));
            int minutes = totalSeconds / 60;
            int seconds = totalSeconds % 60;
            return Component.literal(String.format("%d:%02d", minutes, seconds));
        }
        if (hasInstantEffect) {
            return Component.translatable("tooltip.shulespotions.bottle.instant");
        }
        return Component.literal("--:--");
    }

    private static String formatDoses(double doses) {
        double rounded = Math.round(doses * 10.0) / 10.0;
        if (Math.abs(rounded - Math.rint(rounded)) < 0.001) {
            return Integer.toString((int) Math.rint(rounded));
        }
        return String.format(Locale.ROOT, "%.1f", rounded);
    }

    private static int resolveFlavorColor(int flavor) {
        if (flavor >= 70) return 0xFFFFD76E;
        if (flavor >= 35) return 0xFFA8E68A;
        if (flavor >= 10) return 0xFFB8E0A8;
        if (flavor <= -70) return 0xFFD96B6B;
        if (flavor <= -35) return 0xFFD99066;
        if (flavor <= -10) return 0xFFC4A878;
        return COLOR_VALUE;
    }
}
