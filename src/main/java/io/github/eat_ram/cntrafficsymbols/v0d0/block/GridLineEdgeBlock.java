package io.github.eat_ram.cntrafficsymbols.v0d0.block;

import com.mojang.serialization.MapCodec;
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
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;

import static net.minecraft.util.shape.VoxelShapes.cuboid;

public class GridLineEdgeBlock extends HorizontalFacingBlock
implements FluidloggedConfigurable {
    public static final MapCodec<GridLineEdgeBlock> CODEC =
    createCodec(GridLineEdgeBlock::new);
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
