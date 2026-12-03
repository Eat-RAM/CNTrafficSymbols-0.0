package io.github.eat_ram.cntrafficsymbols.v0d0.block;

import io.github.eat_ram.cntrafficsymbols.core.block.FluidloggedConfigurable;
import io.github.eat_ram.cntrafficsymbols.core.struct.QuadrantsBisector;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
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

import static net.minecraft.util.shape.VoxelShapes.empty;

public class WideGridLineInnerBlock extends Block
implements FluidloggedConfigurable {
    public WideGridLineInnerBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.getDefaultState().with(
            QuadrantsBisector.ROTATION, QuadrantsBisector.Q13
        ));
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
        return empty();
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        int angle = Math.floorMod((int)Math.floor(ctx.getPlayerYaw()), 180);
        return this.configurePlacedFluid(this.getDefaultState().with(
            QuadrantsBisector.ROTATION,
            angle < 90 ? QuadrantsBisector.Q24 : QuadrantsBisector.Q13
        ), ctx);
    }

    @Override
    protected void
    appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(QuadrantsBisector.ROTATION);
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState rotate(BlockState state, BlockRotation rotation) {
        return (rotation == BlockRotation.CLOCKWISE_90 ||
                rotation == BlockRotation.COUNTERCLOCKWISE_90) ?
               state.cycle(QuadrantsBisector.ROTATION) : state;
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState mirror(BlockState state, BlockMirror mirror) {
        return (mirror == BlockMirror.LEFT_RIGHT ||
                mirror == BlockMirror.FRONT_BACK) ?
               state.cycle(QuadrantsBisector.ROTATION) : state;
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

    @Override
    @SuppressWarnings("deprecation")
    public boolean canBucketPlace(BlockState state, Fluid fluid) {
        return false;
    }
}
