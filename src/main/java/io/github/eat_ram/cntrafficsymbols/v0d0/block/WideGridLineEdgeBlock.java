package io.github.eat_ram.cntrafficsymbols.v0d0.block;

import com.mojang.serialization.MapCodec;
import io.github.eat_ram.cntrafficsymbols.core.block.FluidloggedConfigurable;
import io.github.eat_ram.cntrafficsymbols.core.struct.QuadrantsBisector;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;

public class WideGridLineEdgeBlock extends HorizontalFacingBlock
implements FluidloggedConfigurable {
    public static final MapCodec<WideGridLineEdgeBlock> CODEC =
    createCodec(WideGridLineEdgeBlock::new);

    public WideGridLineEdgeBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getDefaultState().with(
            FACING, Direction.NORTH
        ).with(QuadrantsBisector.ROTATION, QuadrantsBisector.Q13));
    }

    @Override
    protected MapCodec<? extends HorizontalFacingBlock> getCodec() {
        return CODEC;
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getOutlineShape(
        BlockState state, BlockView view, BlockPos pos, ShapeContext context
    ) {
        return GridLineInnerBlock.SHAPE;
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getCollisionShape(
        BlockState state, BlockView view, BlockPos pos, ShapeContext context
    ) {
        switch (state.get(FACING)) {
            case SOUTH: return GridLineEdgeBlock.SOUTH_COLLISION;
            case WEST: return GridLineEdgeBlock.WEST_COLLISION;
            case EAST: return GridLineEdgeBlock.EAST_COLLISION;
            default: return GridLineEdgeBlock.NORTH_COLLISION;
        }
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        int angle = Math.floorMod((int)Math.floor(ctx.getPlayerYaw()), 180);
        return this.configurePlacedFluid(this.getDefaultState().with(
            FACING, ctx.getHorizontalPlayerFacing()
        ).with(
            QuadrantsBisector.ROTATION,
            angle < 90 ? QuadrantsBisector.Q24 : QuadrantsBisector.Q13
        ), ctx);
    }

    @Override
    protected void
    appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, QuadrantsBisector.ROTATION);
    }

    @Override
    public BlockState rotate(BlockState state, BlockRotation rotation) {
        state = super.rotate(state, rotation);
        return (rotation != BlockRotation.CLOCKWISE_90 &&
                rotation != BlockRotation.COUNTERCLOCKWISE_90) ? state :
               state.cycle(QuadrantsBisector.ROTATION);
    }

    @Override
    public BlockState mirror(BlockState state, BlockMirror mirror) {
        return (mirror != BlockMirror.LEFT_RIGHT &&
                mirror != BlockMirror.FRONT_BACK) ? state :
               super.mirror(state, mirror).cycle(QuadrantsBisector.ROTATION);
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState getStateForNeighborUpdate(
        BlockState state, Direction direction, BlockState neighborState,
        WorldAccess world, BlockPos pos, BlockPos neighborPos
    ) {
        FluidState fs = state.getFluidState();
        if (!fs.isEmpty()) {
            Fluid fluid = fs.getFluid();
            world.scheduleFluidTick(pos, fluid, fluid.getTickRate(world));
        }
        return super.getStateForNeighborUpdate(
            state, direction, neighborState, world, pos, neighborPos
        );
    }
}
