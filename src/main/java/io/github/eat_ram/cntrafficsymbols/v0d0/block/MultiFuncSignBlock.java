package io.github.eat_ram.cntrafficsymbols.v0d0.block;

import io.github.eat_ram.cntrafficsymbols.core.block.WideBoardBlock;
import io.github.eat_ram.cntrafficsymbols.core.struct.DoubleFaceFacing90;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .MultiFuncSignBlockEntity;
import io.github.eat_ram.cntrafficsymbols.v0d0.network
       .OpenEditTrafficSignPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.jetbrains.annotations.Contract;

import static net.minecraft.util.shape.VoxelShapes.cuboid;
import static net.minecraft.util.shape.VoxelShapes.union;

public class MultiFuncSignBlock extends WideBoardBlock {
    @Contract("_, _, _ -> new")
    public static VoxelShape[]
    buildShapes(double xMin, double xMax, double yMax) {
        VoxelShape s0 = cuboid(xMin, 0, .5, xMax, yMax, .5625);
        VoxelShape s1 = cuboid(.4375, 0, xMin, .5, yMax, xMax);
        VoxelShape s2 = cuboid(1 - xMax, 0, .4375, 1 - xMin, yMax, .5);
        VoxelShape s3 = cuboid(.5, 0, 1 - xMax, .5625, yMax, 1 - xMin);
        return new VoxelShape[]{
            s0, s1, s2, s3, union(s0, s2), union(s1, s3),
            cuboid(1 - xMax, 0, .9375, 1 - xMin, yMax, 1),
            cuboid(0, 0, 1 - xMax, .0625, yMax, 1 - xMin),
            cuboid(xMin, 0, 0, xMax, yMax, .0625),
            cuboid(.9375, 0, xMin, 1, yMax, xMax)
        };
    }

    private final VoxelShape[] shapes;
    public final float boardWidth;
    public final float boardHeight;
    public final boolean leftEdge;
    public final boolean rightEdge;

    public MultiFuncSignBlock(
        double xMin, double xMax, double yMax,
        boolean leftEdge, boolean rightEdge, Settings settings
    ) {
        super(settings);
        this.boardWidth = (float)(xMax - xMin);
        this.boardHeight = (float)yMax;
        this.leftEdge = leftEdge;
        this.rightEdge = rightEdge;
        this.shapes = buildShapes(xMin, xMax, yMax);
    }

    public MultiFuncSignBlock(
        double xMin, double xMax, double yMax, boolean leftEdge,
        boolean rightEdge, WideBoardBlock cb, Settings settings
    ) {
        super(cb, settings);
        this.boardWidth = (float)(xMax - xMin);
        this.boardHeight = (float)yMax;
        this.leftEdge = leftEdge;
        this.rightEdge = rightEdge;
        this.shapes = buildShapes(xMin, xMax, yMax);
    }

    @Override
    public VoxelShape getOutlineShape(
        BlockState state, BlockView view, BlockPos pos, ShapeContext context
    ) {
        return this.shapes[state.get(DoubleFaceFacing90.FACING).id];
    }

    @Override
    public ActionResult onUse(
        BlockState state, World world, BlockPos pos, PlayerEntity player,
        BlockHitResult hit
    ) {
        if (!world.isClient() && player instanceof ServerPlayerEntity spe) {
            if (world.getBlockEntity(pos)
                instanceof MultiFuncSignBlockEntity) {
                ServerPlayNetworking.send(spe, new OpenEditTrafficSignPayload(
                    pos, OpenEditTrafficSignPayload.TYPE_MULTIFUNC_SIGN,
                    hit.getSide()
                ));
                return ActionResult.SUCCESS_SERVER;
            }
            BlockPos target = null;
            for (Direction dir : Direction.Type.HORIZONTAL) {
                for (int k = 1; k <= 12; k++) {
                    BlockPos np = pos.offset(dir, k);
                    if (!(world.getBlockState(np).getBlock()
                          instanceof MultiFuncSignBlock)) {
                        break;
                    }
                    if (world.getBlockEntity(np)
                        instanceof MultiFuncSignBlockEntity) {
                        if (target != null) {
                            return ActionResult.PASS;
                        }
                        target = np;
                        break;
                    }
                }
            }
            if (target != null) {
                ServerPlayNetworking.send(spe, new OpenEditTrafficSignPayload(
                    target, OpenEditTrafficSignPayload.TYPE_MULTIFUNC_SIGN,
                    hit.getSide()
                ));
                return ActionResult.SUCCESS_SERVER;
            }
        }
        return ActionResult.PASS;
    }
}
