package net.shule.shulespotions.Blocks.Entities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.shule.shulespotions.Blocks.Custom.BasicCauldronBlock;
import net.shule.shulespotions.Blocks.ModBlockEntities;
import net.shule.shulespotions.BrewingSystem.*;
import net.shule.shulespotions.Cauldron.CauldronConfig;
import net.shule.shulespotions.Cauldron.CauldronContext;
import net.shule.shulespotions.Cauldron.CauldronVisualConfig;
import net.shule.shulespotions.Cauldron.InstabilityEvent;
import net.shule.shulespotions.Registries.Custom.CauldronAction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class BasicCauldronBE extends BlockEntity {

    public enum CauldronState { EMPTY, BASE, BREWING, POTION }

    public static final int FINISHING_TICKS = 40;

    private final InstabilityEvent event;
    private final CauldronConfig config;
    private final CauldronVisualConfig visualConfig;
    private final AlchemicalFluidTank fluidTank;

    private int finishingTicks = 0;
    private @Nullable UUID finishingPlayerId = null;

    public BasicCauldronBE(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.BASIC_CAULDRON_BE.get(), pos, blockState);

        if (!(blockState.getBlock() instanceof BasicCauldronBlock cauldron)) {
            throw new IllegalStateException("BasicCauldronBE requires a BasicCauldronBlock, got: " + blockState.getBlock());
        }
        this.event = cauldron.instabilityEvent;
        this.config = cauldron.cauldronConfigs;
        this.visualConfig = cauldron.cauldronVisualConfig;
        this.fluidTank = new AlchemicalFluidTank(this.config.tankCapacity(), this::onTankContentsChanged);
    }

    public boolean applyAction(CauldronAction action, @Nullable Player player) {
        if (this.level == null || this.level.isClientSide) return false;
        if (this.finishingTicks > 0) return false;
        if (this.fluidTank.isEmpty() || this.fluidTank.getPotionLiquid().isPresent()) return false;

        BrewingLiquid current = this.fluidTank.getBrewingLiquid().orElseGet(() -> {
            AlchemicalProperties baseProps = this.fluidTank.getAlchemicalProperties()
                    .orElse(AlchemicalProperties.EMPTY)
                    .combineWith(this.config.baseStats());
            return new BrewingLiquid(baseProps);
        });

        if (action.countsAsAction() && current.actionCount() >= this.config.maxActions()) {
            return false;
        }

        CauldronContext ctx = new CauldronContext(
                this.level,
                this.worldPosition,
                this.config,
                player,
                this.level.random
        );

        Optional<BrewingLiquid> result = action.apply(current, ctx);
        if (result.isEmpty()) {
            return false;
        }

        BrewingLiquid updated = result.get().withAction(action);

        if (action.isFinisherAction()) {
            this.finishingTicks = FINISHING_TICKS;
            this.finishingPlayerId = player != null ? player.getUUID() : null;
        }
        this.fluidTank.setBrewingLiquid(updated);

        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BasicCauldronBE be) {
        if (be.finishingTicks <= 0) return;

        be.finishingTicks--;
        float progress = 1f - (be.finishingTicks / (float) FINISHING_TICKS);

        if (be.finishingTicks > 0 && be.finishingTicks % 5 == 0) {
            level.playSound(
                    null,
                    pos,
                    SoundEvents.LAVA_POP,
                    SoundSource.BLOCKS,
                    0.7f + progress * 0.4f,
                    0.8f + progress * 1.2f
            );
        }

        if (be.finishingTicks == 0) {
            be.fluidTank.getBrewingLiquid().ifPresent(liquid -> {
                Player player = be.finishingPlayerId != null ? level.getPlayerByUUID(be.finishingPlayerId) : null;
                CauldronContext ctx = new CauldronContext(level, pos, be.config, player, level.random);

                int stability = liquid.properties().getStat(ModAlchemicalStats.STABILITY);
                boolean shouldResolve = true;
                if (stability < be.config.stabilityThreshold()) {
                    shouldResolve = be.event.trigger(be, liquid, ctx);
                }

                if (shouldResolve && !be.fluidTank.isEmpty()) {
                    PotionLiquid potion = liquid.resolve(be.config.maxEffects(), ctx.random());
                    be.fluidTank.setPotionLiquid(potion);
                }
            });
            be.finishingPlayerId = null;
            be.markUpdated();
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, BasicCauldronBE be) {
        if (be.finishingTicks <= 0) return;

        be.finishingTicks--;
        float progress = 1f - (be.finishingTicks / (float) FINISHING_TICKS);
        RandomSource random = level.random;

        int count = 1 + (int) (progress * 3);
        for (int i = 0; i < count; i++) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * be.visualConfig.bubbleSpread();
            double y = pos.getY() + be.visualConfig.bubbleY();
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * be.visualConfig.bubbleSpread();
            level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 0.04 + progress * 0.08, 0.0);
        }
    }

    protected void onTankContentsChanged() {
        markUpdated();
    }

    public void markUpdated() {
        setChanged();
        sync();
    }

    public void sync() {
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Tank", this.fluidTank.writeToNBT(registries, new CompoundTag()));
        if (this.finishingTicks > 0) {
            tag.putInt("FinishingTicks", this.finishingTicks);
        }
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.fluidTank.readFromNBT(registries, tag.getCompound("Tank"));
        this.finishingTicks = tag.getInt("FinishingTicks");
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(@NotNull HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public CauldronState getState() {
        if (this.fluidTank.isEmpty()) return CauldronState.EMPTY;
        if (this.fluidTank.getPotionLiquid().isPresent()) return CauldronState.POTION;
        if (this.fluidTank.getBrewingLiquid().isPresent()) return CauldronState.BREWING;
        return CauldronState.BASE;
    }

    public CauldronConfig getConfig() {
        return this.config;
    }

    public CauldronVisualConfig getVisualConfig() {
        return visualConfig;
    }


    public AlchemicalFluidTank getFluidTank() {
        return this.fluidTank;
    }

    public List<CauldronAction> getActions() {
        return this.fluidTank.getBrewingLiquid()
                .map(BrewingLiquid::actions)
                .or(() -> this.fluidTank.getPotionLiquid().map(PotionLiquid::actions))
                .orElse(List.of());
    }

    public int getCurrentActionCount() {
        return this.fluidTank.getBrewingLiquid()
                .map(BrewingLiquid::actionCount)
                .orElse(0);
    }

    public boolean isFinishing() {
        return this.finishingTicks > 0;
    }

    public float getFinishingProgress(float partialTick) {
        if (this.finishingTicks <= 0) return 0f;
        float remaining = Math.max(0f, this.finishingTicks - partialTick);
        return 1f - (remaining / FINISHING_TICKS);
    }
}
