package net.shule.shulespotions.Blocks.Entities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.shule.shulespotions.Blocks.Custom.BasicCauldronBlock;
import net.shule.shulespotions.Blocks.ModBlockEntities;
import net.shule.shulespotions.BrewingSystem.AlchemicalFluidTank;
import net.shule.shulespotions.BrewingSystem.AlchemicalProperties;
import net.shule.shulespotions.BrewingSystem.BrewingLiquid;
import net.shule.shulespotions.BrewingSystem.PotionLiquid;
import net.shule.shulespotions.Cauldron.CauldronConfig;
import net.shule.shulespotions.Cauldron.CauldronContext;
import net.shule.shulespotions.Cauldron.CauldronVisualConfig;
import net.shule.shulespotions.Registries.Custom.CauldronAction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class BasicCauldronBE extends BlockEntity {

    public enum CauldronState { EMPTY, BASE, BREWING, POTION }

    private final CauldronConfig config;
    private final CauldronVisualConfig visualConfig;
    private final AlchemicalFluidTank fluidTank;

    public BasicCauldronBE(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.BASIC_CAULDRON_BE.get(), pos, blockState);

        if (!(blockState.getBlock() instanceof BasicCauldronBlock cauldron)) {
            throw new IllegalStateException("BasicCauldronBE requires a BasicCauldronBlock, got: " + blockState.getBlock());
        }
        this.config = cauldron.cauldronConfigs;
        this.visualConfig = cauldron.cauldronVisualConfig;
        this.fluidTank = new AlchemicalFluidTank(this.config.tankCapacity(), this::onTankContentsChanged);
    }

    public boolean applyAction(CauldronAction action, @Nullable Player player) {
        if (this.level == null || this.level.isClientSide) return false;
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
            PotionLiquid potion = updated.resolve(this.config.maxEffects(), ctx.random());
            this.fluidTank.setPotionLiquid(potion);
        } else {
            this.fluidTank.setBrewingLiquid(updated);
        }

        return true;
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
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.fluidTank.readFromNBT(registries, tag.getCompound("Tank"));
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
}
