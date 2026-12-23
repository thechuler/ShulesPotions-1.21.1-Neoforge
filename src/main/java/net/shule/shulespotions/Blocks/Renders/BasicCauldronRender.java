package net.shule.shulespotions.Blocks.Renders;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.shule.shulespotions.Blocks.Entities.BasicCauldronBE;
import net.shule.shulespotions.Cauldron.CauldronActions.Custom.DropItemAction;
import net.shule.shulespotions.Cauldron.CauldronVisualConfig;
import net.shule.shulespotions.Registries.Custom.CauldronAction;
import net.shule.shulespotions.Util.ColorUtils;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public class BasicCauldronRender implements BlockEntityRenderer<BasicCauldronBE> {

    private static final ResourceLocation BEACON_BEAM_TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/entity/beacon_beam.png");
    private static final float ITEM_SCALE = 0.65f;
    private static final float TWO_PI = (float) (Math.PI * 2.0);
    private static final int BEAM_BASE_ALPHA = 0x80 << 24;

    private final ItemRenderer itemRenderer;
    private final Map<Item, ItemStack> stackCache = new IdentityHashMap<>();
    private final List<ItemStack> itemsBuffer = new ArrayList<>();

    public BasicCauldronRender(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(@NotNull BasicCauldronBE be, float partialTick, @NotNull PoseStack poseStack,
                       @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (be.getFluidTank().isEmpty()) return;

        FluidStack stack = be.getFluidTank().getFluid();
        IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(stack.getFluid());
        float time = (be.getLevel() != null ? be.getLevel().getGameTime() : 0) + partialTick;
        float finishing = be.getFinishingProgress(partialTick);

        int color = resolveLiquidColor(be, stack, ext);
        if (finishing > 0f) {
            float pulse = ((float) Math.sin(time * (0.8f + finishing * 1.2f)) * 0.5f + 0.5f) * finishing * 0.65f;
            color = ColorUtils.lerpColor(color, 0xFFFFFFFF, pulse);
        }

        float liquidY = computeLiquidY(be);

        renderLiquid(be, stack, ext, color, liquidY, poseStack, buffer, packedLight);

        if (be.getState() == BasicCauldronBE.CauldronState.BREWING) {
            renderItems(be, liquidY, time, finishing, poseStack, buffer);
            renderBeams(be, color, liquidY, finishing, poseStack, buffer);
        }
    }

    @Override
    public @NotNull AABB getRenderBoundingBox(@NotNull BasicCauldronBE be) {
        BlockPos pos = be.getBlockPos();
        CauldronVisualConfig visual = be.getVisualConfig();
        return new AABB(
                pos.getX() + Math.min(0.0, visual.liquidWidthMin()),
                pos.getY(),
                pos.getZ() + Math.min(0.0, visual.liquidWidthMin()),
                pos.getX() + Math.max(1.0, visual.liquidWidthMax()),
                pos.getY() + visual.liquidMaxY() + visual.beamLength(),
                pos.getZ() + Math.max(1.0, visual.liquidWidthMax())
        );
    }

    private float computeLiquidY(BasicCauldronBE be) {
        CauldronVisualConfig visual = be.getVisualConfig();
        float fill = be.getFluidTank().getFluidAmount() / (float) be.getFluidTank().getCapacity();
        float maxLevelForFluid = visual.liquidMinY() + (visual.liquidMaxY() - visual.liquidMinY()) * fill;

        float itemFill;
        if (be.getState() == BasicCauldronBE.CauldronState.POTION) {
            itemFill = 1.0f;
        } else {
            int maxActions = be.getConfig().maxActions();
            itemFill = maxActions > 0 ? (float) be.getCurrentActionCount() / maxActions : 0f;
        }

        float offset = visual.liquidDropOffset() * (1.0f - itemFill);
        return Math.max(visual.liquidMinY(), maxLevelForFluid - offset);
    }

    private void renderLiquid(BasicCauldronBE be, FluidStack stack, IClientFluidTypeExtensions ext,
                              int color, float y, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        CauldronVisualConfig visual = be.getVisualConfig();
        ResourceLocation texture = ext.getStillTexture(stack);
        TextureAtlasSprite sprite = Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(texture);

        int light = be.getFluidTank().isBaseFluid() ? packedLight : LightTexture.FULL_BRIGHT;

        float min = visual.liquidWidthMin();
        float max = visual.liquidWidthMax();
        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();

        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS));
        Matrix4f matrix = poseStack.last().pose();

        vc.addVertex(matrix, min, y, min).setColor(color).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 1, 0);
        vc.addVertex(matrix, min, y, max).setColor(color).setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 1, 0);
        vc.addVertex(matrix, max, y, max).setColor(color).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 1, 0);
        vc.addVertex(matrix, max, y, min).setColor(color).setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 1, 0);
    }

    private int resolveLiquidColor(BasicCauldronBE be, FluidStack stack, IClientFluidTypeExtensions ext) {
        int color;
        if (be.getFluidTank().isBaseFluid() && be.getLevel() != null) {
            color = ext.getTintColor(stack.getFluid().defaultFluidState(), be.getLevel(), be.getBlockPos());
        } else {
            color = ext.getTintColor(stack);
        }
        return (color & 0xFF000000) == 0 ? (0xFF000000 | color) : color;
    }

    private void renderItems(BasicCauldronBE be, float liquidY, float time, float finishing, PoseStack poseStack, MultiBufferSource buffer) {
        this.itemsBuffer.clear();
        for (CauldronAction action : be.getActions()) {
            if (action instanceof DropItemAction(Holder<Item> item)) {
                this.itemsBuffer.add(this.stackCache.computeIfAbsent(item.value(), ItemStack::new));
            }
        }
        if (this.itemsBuffer.isEmpty()) return;

        float radius = be.getVisualConfig().itemRotationRadius();
        int count = this.itemsBuffer.size();
        float extraSpin = finishing * finishing * 10.0f;

        for (int i = 0; i < count; i++) {
            ItemStack stack = this.itemsBuffer.get(i);

            float angle = (i * TWO_PI / count) + (time * 0.03f) + extraSpin;
            float x = 0.5f + (float) Math.cos(angle) * radius;
            float z = 0.5f + (float) Math.sin(angle) * radius;
            float bobSpeed = 0.05f + finishing * 0.35f;
            float bobAmp = 0.015f + finishing * 0.02f;
            float y = liquidY - 0.01f + (float) Math.sin(time * bobSpeed + i) * bobAmp;

            poseStack.pushPose();
            poseStack.translate(x, y, z);
            poseStack.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
            poseStack.mulPose(Axis.YP.rotationDegrees(time * 3f + i * 45f));
            poseStack.mulPose(Axis.XP.rotationDegrees(75f));

            this.itemRenderer.renderStatic(
                    stack,
                    ItemDisplayContext.GROUND,
                    LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY,
                    poseStack,
                    buffer,
                    be.getLevel(),
                    i
            );

            poseStack.popPose();
        }
    }

    private void renderBeams(BasicCauldronBE be, int color, float liquidY, float finishing, PoseStack poseStack, MultiBufferSource buffer) {
        CauldronVisualConfig visual = be.getVisualConfig();
        float w = visual.beamWidth();
        float minX = 0.5f - w;
        float maxX = 0.5f + w;
        float minZ = 0.5f - w;
        float maxZ = 0.5f + w;
        float topY = liquidY + visual.beamLength();

        int rgb = color & 0x00FFFFFF;
        int colorBase = BEAM_BASE_ALPHA | rgb;

        VertexConsumer vc = buffer.getBuffer(RenderType.beaconBeam(BEACON_BEAM_TEXTURE, true));
        Matrix4f matrix = poseStack.last().pose();

        addBeamFace(vc, matrix, minX, minZ, maxX, minZ, liquidY, topY, colorBase, rgb);
        addBeamFace(vc, matrix, maxX, maxZ, minX, maxZ, liquidY, topY, colorBase, rgb);
        addBeamFace(vc, matrix, maxX, minZ, maxX, maxZ, liquidY, topY, colorBase, rgb);
        addBeamFace(vc, matrix, minX, maxZ, minX, minZ, liquidY, topY, colorBase, rgb);
    }

    private static void addBeamFace(VertexConsumer vc, Matrix4f matrix,
                                    float x1, float z1, float x2, float z2,
                                    float y0, float y1, int colorBase, int colorTip) {
        vc.addVertex(matrix, x1, y0, z1).setColor(colorBase).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(matrix, x2, y0, z2).setColor(colorBase).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(matrix, x2, y1, z2).setColor(colorTip).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
        vc.addVertex(matrix, x1, y1, z1).setColor(colorTip).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
    }
}
