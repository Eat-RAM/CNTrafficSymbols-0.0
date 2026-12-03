package io.github.eat_ram.cntrafficsymbols.v0d0.block;

import io.github.eat_ram.cntrafficsymbols.core.block
       .AbstractCylindricalRodBlock;
import io.github.eat_ram.cntrafficsymbols.core.block.FluidloggedConfigurable;
import io.github.eat_ram.cntrafficsymbols.core.helper.FacePosition9Mirrorer;
import io.github.eat_ram.cntrafficsymbols.core.helper.FacePosition9Rotator;
import io.github.eat_ram.cntrafficsymbols.core.struct.FacePosition9;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import org.jetbrains.annotations.Contract;

public abstract class AbstractFaceCylindricalRodBlock
extends AbstractCylindricalRodBlock implements FluidloggedConfigurable {
    private static final double[][] X_SUBS = {
        {0.5, 0.5}, {0.875, 0.5}, {0.875, 0.875}, {0.5, 0.875},
        {0.125, 0.875}, {0.125, 0.5}, {0.125, 0.125}, {0.5, 0.125},
        {0.875, 0.125}
    };
    private static final double[][] Y_SUBS = {
        {0.5, 0.5}, {0.5, 0.125}, {0.875, 0.125}, {0.875, 0.5},
        {0.875, 0.875}, {0.5, 0.875}, {0.125, 0.875}, {0.125, 0.5},
        {0.125, 0.125}
    };
    private static final double[][] Z_SUBS = {
        {0.5, 0.5}, {0.5, 0.875}, {0.875, 0.875}, {0.875, 0.5},
        {0.875, 0.125}, {0.5, 0.125}, {0.125, 0.125}, {0.125, 0.5},
        {0.125, 0.875}
    };

    @Contract("_, _, _, _ -> new")
    protected static VoxelShape[] buildShapes(
        boolean collision, double negStart, double posStart, double height
    ) {
        VoxelShape[] res = new VoxelShape[54];
        for (int i = 0; i < 9; i++) {
            double x1 = Y_SUBS[i][0];
            double z1 = Y_SUBS[i][1];
            double y2 = X_SUBS[i][0];
            double z2 = X_SUBS[i][1];
            double x3 = Z_SUBS[i][0];
            double y3 = Z_SUBS[i][1];
            if (collision) {
                res[i] = createCollisionShape(
                    Direction.Axis.X, negStart, y2, z2, height
                );
                res[9 + i] = createCollisionShape(
                    Direction.Axis.X, posStart, y2, z2, height
                );
                res[18 + i] = createCollisionShape(
                    Direction.Axis.Y, x1, negStart, z1, height
                );
                res[27 + i] = createCollisionShape(
                    Direction.Axis.Y, x1, posStart, z1, height
                );
                res[36 + i] = createCollisionShape(
                    Direction.Axis.Z, x3, y3, negStart, height
                );
                res[45 + i] = createCollisionShape(
                    Direction.Axis.Z, x3, y3, posStart, height
                );
            } else {
                res[i] = createOutlineShape(
                    Direction.Axis.X, negStart, y2, z2, height
                );
                res[9 + i] = createOutlineShape(
                    Direction.Axis.X, posStart, y2, z2, height
                );
                res[18 + i] = createOutlineShape(
                    Direction.Axis.Y, x1, negStart, z1, height
                );
                res[27 + i] = createOutlineShape(
                    Direction.Axis.Y, x1, posStart, z1, height
                );
                res[36 + i] = createOutlineShape(
                    Direction.Axis.Z, x3, y3, negStart, height
                );
                res[45 + i] = createOutlineShape(
                    Direction.Axis.Z, x3, y3, posStart, height
                );
            }
        }
        return res;
    }

    protected final VoxelShape[] collisionShapes;
    protected final VoxelShape[] outlineShapes;
    protected final boolean extendsOutward;

    public AbstractFaceCylindricalRodBlock(
        Settings settings, VoxelShape[] collisionShapes,
        VoxelShape[] outlineShapes, boolean extendsOutward
    ) {
        super(settings);
        this.collisionShapes = collisionShapes;
        this.outlineShapes = outlineShapes;
        this.extendsOutward = extendsOutward;
        this.setDefaultState(this.getDefaultState().with(
            FacePosition9.POSITION, FacePosition9.DOWN_CENTER
        ));
    }

    @Override
    protected void
    appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FacePosition9.POSITION);
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getOutlineShape(
        BlockState state, BlockView view, BlockPos pos, ShapeContext context
    ) {
        return this.outlineShapes[state.get(FacePosition9.POSITION).id];
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getCollisionShape(
        BlockState state, BlockView view, BlockPos pos, ShapeContext context
    ) {
        return this.collisionShapes[state.get(FacePosition9.POSITION).id];
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape
    getCullingShape(BlockState state, BlockView view, BlockPos pos) {
        return this.collisionShapes[state.get(FacePosition9.POSITION).id];
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        BlockState st = this.getDefaultState();
        Vec3d hp = ctx.getHitPos();
        BlockPos bp = ctx.getBlockPos();
        double rx = hp.x - bp.getX();
        double ry = hp.y - bp.getY();
        double rz = hp.z - bp.getZ();
        PlayerEntity pl = ctx.getPlayer();
        boolean sneaking = pl != null && pl.isSneaking();
        boolean outward = this.extendsOutward != sneaking;
        FacePosition9 rp = Half1CylindricalRodBlock.calcPosition(
            ctx.getSide().getId() ^ (outward ? 1 : 0), rx, ry, rz,
            st.get(FacePosition9.POSITION)
        );
        return this.configurePlacedFluid(
            st.with(FacePosition9.POSITION, rp), ctx
        );
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState rotate(BlockState st, BlockRotation rot) {
        return rot == BlockRotation.NONE ? st : st.with(
            FacePosition9.POSITION, FacePosition9Rotator.rotate(
                st.get(FacePosition9.POSITION),
                rot == BlockRotation.CLOCKWISE_90 ? 1 :
                (rot == BlockRotation.CLOCKWISE_180 ? 2 : 3)
            )
        );
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState mirror(BlockState st, BlockMirror mirror) {
        return mirror == BlockMirror.NONE ? st : st.with(
            FacePosition9.POSITION,
            mirror == BlockMirror.FRONT_BACK ?
            FacePosition9Mirrorer.mirrorX(st.get(FacePosition9.POSITION)) :
            FacePosition9Mirrorer.mirrorZ(st.get(FacePosition9.POSITION))
        );
    }
}
