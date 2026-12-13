package io.github.eat_ram.cntrafficsymbols.v0d0.block;

import java.util.Arrays;
import java.util.List;

import io.github.eat_ram.cntrafficsymbols.core.block.FluidloggedConfigurable;
import io.github.eat_ram.cntrafficsymbols.core.helper.HorPosition9Mirrorer;
import io.github.eat_ram.cntrafficsymbols.core.helper.HorPosition9Rotator;
import io.github.eat_ram.cntrafficsymbols.core.struct.HorPosition9;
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
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldView;
import net.minecraft.world.tick.ScheduledTickView;
import org.joml.Vector2d;
import org.joml.Vector2dc;

import static io.github.eat_ram.cntrafficsymbols.core.helper.RangeUtil
              .closedRangeTo;
import static net.minecraft.util.shape.VoxelShapes.cuboid;

public class PrismDelineatorBlock extends HorizontalFacingBlock
implements FluidloggedConfigurable {
    public static final List<Vector2dc> SUB_CENTERS = Arrays.asList(
        new Vector2d(0.5, 0.5),
        new Vector2d(0.5, 0.125), new Vector2d(0.875, 0.125),
        new Vector2d(0.875, 0.5), new Vector2d(0.875, 0.875),
        new Vector2d(0.5, 0.875), new Vector2d(0.125, 0.875),
        new Vector2d(0.125, 0.5), new Vector2d(0.125, 0.125)
    );
    private static final int[] LOCAL_POS = {8, 7, 6, 1, 0, 5, 2, 3, 4};
    private static final VoxelShape[] SHAPES_NS = new VoxelShape[9];
    private static final VoxelShape[] SHAPES_EW = new VoxelShape[9];

    static {
        for (int i = 0; i < 9; i++) {
            double cx = SUB_CENTERS.get(i).x();
            double cz = SUB_CENTERS.get(i).y();
            SHAPES_NS[i] = cuboid(
                cx - 0.046875, 0, cz - 0.0625,
                cx + 0.046875, 1.0625, cz + 0.0625
            );
            SHAPES_EW[i] = cuboid(
                cx - 0.0625, 0, cz - 0.046875,
                cx + 0.0625, 1.0625, cz + 0.046875
            );
        }
    }

    public PrismDelineatorBlock(Settings settings) {
        super(settings);
        this.setDefaultState(
            this.getDefaultState().with(FACING, Direction.NORTH)
            .with(HorPosition9.POSITION, HorPosition9.CENTER)
        );
    }

    @Override
    protected VoxelShape getOutlineShape(
        BlockState state, BlockView view, BlockPos pos, ShapeContext context
    ) {
        int idx = state.get(HorPosition9.POSITION).id;
        return state.get(FACING).getAxis() == Direction.Axis.X ?
               SHAPES_EW[idx] : SHAPES_NS[idx];
    }

    @Override
    protected void
    appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING, HorPosition9.POSITION);
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        Vec3d hp = ctx.getHitPos();
        BlockPos bp = ctx.getBlockPos();
        int sub = closedRangeTo(0.25, 0.75, hp.x - bp.getX()) * 3 +
                  closedRangeTo(0.25, 0.75, hp.z - bp.getZ());
        HorPosition9 pos = HorPosition9.byID(LOCAL_POS[sub + 4]);
        Direction facing =
        ctx.getHorizontalPlayerFacing().rotateYCounterclockwise();
        return this.configurePlacedFluid(this.getDefaultState().with(
            FACING, facing
        ).with(HorPosition9.POSITION, pos), ctx);
    }

    @Override
    protected BlockState rotate(BlockState state, BlockRotation rotation) {
        return rotation == BlockRotation.NONE ? state :
               super.rotate(state, rotation).with(
            HorPosition9.POSITION, HorPosition9Rotator.rotate(
                state.get(HorPosition9.POSITION),
                rotation == BlockRotation.CLOCKWISE_90 ? 1 :
                (rotation == BlockRotation.CLOCKWISE_180 ? 2 : 3)
            )
        );
    }

    @Override
    protected BlockState mirror(BlockState state, BlockMirror mirror) {
        return mirror != BlockMirror.NONE ? super.mirror(state, mirror).with(
            HorPosition9.POSITION,
            mirror == BlockMirror.FRONT_BACK ?
            HorPosition9Mirrorer.mirrorX(state.get(HorPosition9.POSITION)) :
            HorPosition9Mirrorer.mirrorZ(state.get(HorPosition9.POSITION))
        ) : state;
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
