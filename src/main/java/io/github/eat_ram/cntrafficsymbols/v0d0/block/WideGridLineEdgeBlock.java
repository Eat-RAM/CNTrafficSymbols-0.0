package io.github.eat_ram.cntrafficsymbols.v0d0.block;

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
import net.minecraft.util.math.BlockMirror;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRotation;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldView;
import net.minecraft.world.tick.ScheduledTickView;

public class WideGridLineEdgeBlock extends HorizontalFacingBlock
implements FluidloggedConfigurable {
    public WideGridLineEdgeBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getDefaultState().with(
            FACING, Direction.NORTH
        ).with(QuadrantsBisector.ROTATION, QuadrantsBisector.Q13));
    }

    @Override
    protected VoxelShape getOutlineShape(
        BlockState state, BlockView view, BlockPos pos, ShapeContext context
    ) {
        return GridLineInnerBlock.SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(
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
    protected BlockState rotate(BlockState state, BlockRotation rotation) {
        state = super.rotate(state, rotation);
        return (rotation != BlockRotation.CLOCKWISE_90 &&
                rotation != BlockRotation.COUNTERCLOCKWISE_90) ? state :
               state.cycle(QuadrantsBisector.ROTATION);
    }

    @Override
    protected BlockState mirror(BlockState state, BlockMirror mirror) {
        return (mirror != BlockMirror.LEFT_RIGHT &&
                mirror != BlockMirror.FRONT_BACK) ? state :
               super.mirror(state, mirror).cycle(QuadrantsBisector.ROTATION);
    }

    @Override
    protected BlockState getStateForNeighborUpdate(
        BlockState state, WorldView world, ScheduledTickView tickView,
        BlockPos pos, Direction direction, BlockPos neighborPos,
        BlockState neighborState, Random random
    ) {
        FluidState fs = state.getFluidState();
        if (!fs.isEmpty()) {
            Fluid fluid = fs.getFluid();
            tickView.scheduleFluidTick(pos, fluid, fluid.getTickRate(world));
        }
        return super.getStateForNeighborUpdate(
            state, world, tickView, pos, direction, neighborPos, neighborState,
            random
        );
    }
}
