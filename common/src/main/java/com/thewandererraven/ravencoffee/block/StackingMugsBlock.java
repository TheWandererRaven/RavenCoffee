package com.thewandererraven.ravencoffee.block;

import com.mojang.serialization.MapCodec;
import com.thewandererraven.ravencoffee.block.blockentity.StackingMugsBlockEntity;
import com.thewandererraven.ravencoffee.item.GeneralItemsRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class StackingMugsBlock extends BaseEntityBlock {
    public static final VoxelShape SHAPE_0 = Block.box(0, 0, 0, 16, 16, 16);
    public static final VoxelShape SHAPE_1 = Block.box(6, 0, 6, 10, 5, 10);
    public static final VoxelShape SHAPE_2 = Block.box(3, 0, 3, 13, 5, 13);
    public static final VoxelShape SHAPE_3 = Block.box(2, 0, 3, 13, 5, 13);
    public static final VoxelShape SHAPE_4 = Block.box(1, 0, 3, 13, 5, 13);
    public static final VoxelShape SHAPE_5 = Block.box(1, 0, 5, 13, 10, 14);
    public static final VoxelShape SHAPE_6 = Block.box(1, 0, 3, 14, 10, 15);
    public static final VoxelShape SHAPE_7 = Block.box(1, 0, 2, 15, 10, 16);
    public static final VoxelShape SHAPE_8 = Block.box(1, 0, 2, 16, 10, 16);
    public static final VoxelShape SHAPE_9 = Block.box(1, 0, 2, 16, 10, 16);

    public static final IntegerProperty MUGS_COUNT = IntegerProperty.create("mugs_count", 0, 9);
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

    public static final MapCodec<StackingMugsBlock> CODEC = simpleCodec(StackingMugsBlock::new);

    public StackingMugsBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any()
                .setValue(MUGS_COUNT, 1)
                .setValue(FACING, Direction.NORTH)
        );
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new StackingMugsBlockEntity(blockPos, blockState);
    }

    // ================================================= BLOSCKSTATE =================================================

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(MUGS_COUNT);
        builder.add(FACING);
    }

    // ============================================== GENERAL INTERACTION ==============================================

    @Override
    public void destroy(LevelAccessor level, BlockPos pos, BlockState state) {
        super.destroy(level, pos, state);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof StackingMugsBlockEntity entity) {
            if (stack.is(GeneralItemsRegistry.COFFEE_MUG.get()) && entity.canPlaceItem(stack)) {
                entity.placeItem(stack, player);
                playPlaceSound(state, pos, level, player);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    public static void playPlaceSound(BlockState state, BlockPos blockPos, Level level, Player player) {
        SoundType soundtype = state.getSoundType();
        level.playSound(player, blockPos, state.getSoundType().getPlaceSound(), SoundSource.BLOCKS, (soundtype.getVolume() + 1.0F) / 2.0F, soundtype.getPitch() * 0.8F);
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(((StackingMugsBlockEntity) level.getBlockEntity(pos)).getItem());
    }

    // =============================================== RENDER & SHAPES ================================================

    @Override
    public RenderShape getRenderShape(BlockState p_49232_) {
        return RenderShape.MODEL;
    }

    @SuppressWarnings("deprecation")
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter worldIn, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(MUGS_COUNT)) {
            case (1) -> rotateShape(SHAPE_1, state.getValue(FACING));
            case (2) -> rotateShape(SHAPE_2, state.getValue(FACING));
            case (3) -> rotateShape(SHAPE_3, state.getValue(FACING));
            case (4) -> rotateShape(SHAPE_4, state.getValue(FACING));
            case (5) -> rotateShape(SHAPE_5, state.getValue(FACING));
            case (6) -> rotateShape(SHAPE_6, state.getValue(FACING));
            case (7) -> rotateShape(SHAPE_7, state.getValue(FACING));
            case (8) -> rotateShape(SHAPE_8, state.getValue(FACING));
            case (9) -> rotateShape(SHAPE_9, state.getValue(FACING));
            default -> rotateShape(SHAPE_0, state.getValue(FACING));
        };
    }

    protected static VoxelShape rotateShape(VoxelShape shape, Direction to) {
        VoxelShape[] buffer = new VoxelShape[] { shape, Shapes.empty() };

        int times = (to.get2DDataValue() - Direction.NORTH.get2DDataValue() + 4) % 4;
        for (int i = 0; i < times; i++) {
            buffer[0].forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> buffer[1] = Shapes.or(buffer[1], Shapes.create(1 - maxZ, minY, minX, 1 - minZ, maxY, maxX)));
            buffer[0] = buffer[1];
            buffer[1] = Shapes.empty();
        }
        return buffer[0];
    }
}
