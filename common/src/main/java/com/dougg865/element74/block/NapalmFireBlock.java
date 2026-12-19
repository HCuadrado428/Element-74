package com.dougg865.element74.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Fuego pegado a una cara. Quema a quien lo toca, pero ni se propaga ni consume bloques, y se apaga solo. */
public class NapalmFireBlock extends BaseFireBlock {
    public static final MapCodec<NapalmFireBlock> CODEC = simpleCodec(NapalmFireBlock::new);
    /** Hacia dónde está el bloque al que se pega. */
    public static final DirectionProperty SIDE = BlockStateProperties.FACING;
    private static final int MIN_TICKS = 160;
    private static final int EXTRA_TICKS = 100;
    private static final VoxelShape[] SHAPES = {
            Block.box(0, 0, 0, 16, 1, 16), Block.box(0, 15, 0, 16, 16, 16), Block.box(0, 0, 0, 16, 16, 1),
            Block.box(0, 0, 15, 16, 16, 16), Block.box(0, 0, 0, 1, 16, 16), Block.box(15, 0, 0, 16, 16, 16)};

    public NapalmFireBlock(Properties properties) {
        super(properties, 1);
        registerDefaultState(stateDefinition.any().setValue(SIDE, Direction.DOWN));
    }

    /** Prende esa cara si hay sitio. */
    public static boolean place(ServerLevel level, BlockPos pos, Direction side, Block napalm) {
        BlockState there = level.getBlockState(pos);
        if (!there.canBeReplaced() || !there.getFluidState().isEmpty() || there.is(napalm)) return false;
        BlockState fire = napalm.defaultBlockState().setValue(SIDE, side);
        return fire.canSurvive(level, pos) && level.setBlockAndUpdate(pos, fire);
    }

    @Override
    protected MapCodec<? extends BaseFireBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SIDE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(SIDE).get3DDataValue()];
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction side = state.getValue(SIDE);
        BlockPos support = pos.relative(side);
        return level.getBlockState(support).isFaceSturdy(level, support, side.getOpposite());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return direction == state.getValue(SIDE) && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }

    /** Sin el del fuego normal, que enciende portales. */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        level.scheduleTick(pos, this, MIN_TICKS + level.random.nextInt(EXTRA_TICKS));
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.removeBlock(pos, false);
    }

    /** Los objetos del suelo se salvan. */
    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(entity instanceof ItemEntity)) super.entityInside(state, level, pos, entity);
    }

    @Override
    protected boolean canBurn(BlockState state) {
        return false;
    }
}
