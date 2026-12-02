package io.github.eat_ram.cntrafficsymbols.v0d0.block;

import io.github.eat_ram.cntrafficsymbols.core.block.FluidloggedConfigurable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.ShapeContext;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldView;
import net.minecraft.world.tick.ScheduledTickView;

import static net.minecraft.util.shape.VoxelShapes.cuboid;

public class GridLineEdgeBlock extends HorizontalFacingBlock
implements FluidloggedConfigurable {
    public static final VoxelShape NORTH_COLLISION =
    cuboid(0, 0, 0, 1, 0.03125, 0.1875);
    public static final VoxelShape SOUTH_COLLISION =
    cuboid(0, 0, 0.8125, 1, 0.03125, 1);
    public static final VoxelShape WEST_COLLISION =
    cuboid(0, 0, 0, 0.1875, 0.03125, 1);
    public static final VoxelShape EAST_COLLISION =
    cuboid(0.8125, 0, 0, 1, 0.03125, 1);

    public GridLineEdgeBlock(Settings settings) {
        super(settings);
        this.setDefaultState(
            this.getDefaultState().with(FACING, Direction.NORTH)
        );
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
            case SOUTH: return SOUTH_COLLISION;
            case WEST: return WEST_COLLISION;
            case EAST: return EAST_COLLISION;
            default: return NORTH_COLLISION;
        }
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return this.configurePlacedFluid(this.getDefaultState().with(
            FACING, ctx.getHorizontalPlayerFacing()
        ), ctx);
    }

    @Override
    protected void
    appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING);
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
