package io.github.eat_ram.cntrafficsymbols.v0d0.block;

import io.github.eat_ram.cntrafficsymbols.core.block.FluidloggedConfigurable;
import io.github.eat_ram.cntrafficsymbols.core.struct.CoordCorner;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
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

import static net.minecraft.util.shape.VoxelShapes.union;

public class GridLineCornerBlock extends Block
implements FluidloggedConfigurable {
    public static final VoxelShape NORTHWEST_COLLISION =
    union(GridLineEdgeBlock.NORTH_COLLISION, GridLineEdgeBlock.WEST_COLLISION);
    public static final VoxelShape NORTHEAST_COLLISION =
    union(GridLineEdgeBlock.NORTH_COLLISION, GridLineEdgeBlock.EAST_COLLISION);
    public static final VoxelShape SOUTHWEST_COLLISION =
    union(GridLineEdgeBlock.SOUTH_COLLISION, GridLineEdgeBlock.WEST_COLLISION);
    public static final VoxelShape SOUTHEAST_COLLISION =
    union(GridLineEdgeBlock.SOUTH_COLLISION, GridLineEdgeBlock.EAST_COLLISION);

    public GridLineCornerBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getDefaultState().with(
            CoordCorner.CORNER, CoordCorner.NORTHWEST
        ));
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
        switch (state.get(CoordCorner.CORNER)) {
            case NORTHEAST: return NORTHEAST_COLLISION;
            case SOUTHWEST: return SOUTHWEST_COLLISION;
            case SOUTHEAST: return SOUTHEAST_COLLISION;
            default: return NORTHWEST_COLLISION;
        }
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        int angle = Math.floorMod((int)Math.floor(ctx.getPlayerYaw()), 360);
        CoordCorner corner;
        if (angle < 90) {
            corner = CoordCorner.SOUTHWEST;
        } else if (angle < 180) {
            corner = CoordCorner.NORTHWEST;
        } else if (angle < 270) {
            corner = CoordCorner.NORTHEAST;
        } else {
            corner = CoordCorner.SOUTHEAST;
        }
        return this.configurePlacedFluid(
            this.getDefaultState().with(CoordCorner.CORNER, corner), ctx
        );
    }

    @Override
    protected void
    appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(CoordCorner.CORNER);
    }

    @Override
    protected BlockState rotate(BlockState state, BlockRotation rotation) {
        int id = state.get(CoordCorner.CORNER).id;
        return switch (rotation) {
            case CLOCKWISE_90 ->
                state.with(CoordCorner.CORNER, CoordCorner.byID((id + 1) & 3));
            case CLOCKWISE_180 ->
                state.with(CoordCorner.CORNER, CoordCorner.byID((id + 2) & 3));
            case COUNTERCLOCKWISE_90 ->
                state.with(CoordCorner.CORNER, CoordCorner.byID((id + 3) & 3));
            default -> state;
        };
    }

    @Override
    protected BlockState mirror(BlockState state, BlockMirror mirror) {
        int id = state.get(CoordCorner.CORNER).id;
        return switch (mirror) {
            case FRONT_BACK ->
                state.with(CoordCorner.CORNER, CoordCorner.byID(id ^ 1));
            case LEFT_RIGHT ->
                state.with(CoordCorner.CORNER, CoordCorner.byID(id ^ 3));
            default -> state;
        };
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
