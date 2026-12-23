package net.shule.shulespotions.Blocks.Custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.shule.shulespotions.Blocks.Entities.BasicCauldronBE;
import net.shule.shulespotions.Blocks.ModBlockEntities;
import net.shule.shulespotions.Cauldron.CauldronActions.Custom.DropItemAction;
import net.shule.shulespotions.Cauldron.CauldronConfig;
import net.shule.shulespotions.Cauldron.CauldronVisualConfig;
import net.shule.shulespotions.Cauldron.InstabilityEvent;
import net.shule.shulespotions.DataMaps.ModDataMaps;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BasicCauldronBlock extends BaseEntityBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public final CauldronConfig cauldronConfigs;

    public final CauldronVisualConfig cauldronVisualConfig;
    public final  InstabilityEvent instabilityEvent;

    private static final VoxelShape INSIDE = box(2.0D, 3.0D, 2.0D, 14.0D, 16.0D, 14.0D);

    protected static final VoxelShape SHAPE = Shapes.join(
            Shapes.block(),
            Shapes.or(
                    box(0.0D, 0.0D, 4.0D, 16.0D, 2.0D, 12.0D),
                    box(4.0D, 0.0D, 0.0D, 12.0D, 2.0D, 16.0D),
                    box(2.0D, 0.0D, 2.0D, 14.0D, 2.0D, 14.0D),
                    INSIDE
            ),
            BooleanOp.ONLY_FIRST
    );

    public static final MapCodec<BasicCauldronBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            propertiesCodec(),
            CauldronConfig.CODEC.fieldOf("config").forGetter(b -> b.cauldronConfigs)
    ).apply(instance, (properties, config) -> new BasicCauldronBlock(properties, config, CauldronVisualConfig.DEFAULT,InstabilityEvent.NONE)));


    public BasicCauldronBlock(Properties properties, CauldronConfig cauldronConfigs, CauldronVisualConfig cauldronVisualConfig, InstabilityEvent event) {
        super(properties);
        this.instabilityEvent = event != null ? event : InstabilityEvent.NONE;
        this.cauldronVisualConfig = cauldronVisualConfig;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
        this.cauldronConfigs = cauldronConfigs;
    }


    @Override
    protected void entityInside(@NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, @NotNull Entity entity) {
        if (level.isClientSide || !(entity instanceof ItemEntity itemEntity) || !itemEntity.isAlive()) {
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof BasicCauldronBE cauldron)) {
            return;
        }
        ItemStack stack = itemEntity.getItem();

        if(stack.getItemHolder().getData(ModDataMaps.ITEM_ALCHEMICAL_PROPERTIES) == null){
            return;
        }

        Player thrower = itemEntity.getOwner() instanceof Player p ? p : null;
        if (cauldron.applyAction(new DropItemAction(stack.getItemHolder()), thrower)) {
            level.playSound(null, pos, SoundEvents.AMBIENT_UNDERWATER_ENTER, SoundSource.BLOCKS, 0.6F, 2.0F + level.random.nextFloat() * 0.2F);
            stack.shrink(1);
            if (stack.isEmpty()) {
                itemEntity.discard();
            }
        }
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> blockEntityType) {
        return createTickerHelper(blockEntityType, ModBlockEntities.BASIC_CAULDRON_BE.get(),
                level.isClientSide ? BasicCauldronBE::clientTick : BasicCauldronBE::serverTick);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos blockPos, @NotNull BlockState blockState) {
        return new BasicCauldronBE(blockPos,blockState);
    }


    @Override
    protected @NotNull ItemInteractionResult useItemOn(@NotNull ItemStack stack, @NotNull BlockState state, @NotNull Level level, @NotNull BlockPos pos, Player player, @NotNull InteractionHand hand, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof BasicCauldronBE cauldron && cauldron.isFinishing()) {
            return ItemInteractionResult.CONSUME;
        }

        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hitResult.getDirection())) {
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }


        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public @NotNull BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public @NotNull BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public @NotNull VoxelShape getShape(@NotNull BlockState pState, @NotNull BlockGetter pLevel, @NotNull BlockPos pPos, @NotNull CollisionContext pContext) {
        return SHAPE;
    }

    @Override
    protected @NotNull VoxelShape getInteractionShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos) {
        return INSIDE;
    }

    @Override
    public @NotNull RenderShape getRenderShape(@NotNull BlockState pState) {
        return RenderShape.MODEL;
    }







}
