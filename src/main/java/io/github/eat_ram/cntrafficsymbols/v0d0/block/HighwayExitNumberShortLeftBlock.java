package io.github.eat_ram.cntrafficsymbols.v0d0.block;

import io.github.eat_ram.cntrafficsymbols.core.struct.DoubleFaceFacing90;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;

public class HighwayExitNumberShortLeftBlock
extends HighwayExitNumberSideBlock {
    private static final VoxelShape[] SHAPES =
    MultiFuncSignBlock.buildShapes(0.625, 1, 1);

    public HighwayExitNumberShortLeftBlock(Settings settings) {
        super(settings);
    }

    @Override
    public VoxelShape getOutlineShape(
        BlockState state, BlockView view, BlockPos pos, ShapeContext context
    ) {
        return SHAPES[state.get(DoubleFaceFacing90.FACING).id];
    }
}
