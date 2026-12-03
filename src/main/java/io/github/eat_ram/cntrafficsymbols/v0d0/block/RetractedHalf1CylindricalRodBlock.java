package io.github.eat_ram.cntrafficsymbols.v0d0.block;

import net.minecraft.util.shape.VoxelShape;

public class RetractedHalf1CylindricalRodBlock
extends AbstractFaceCylindricalRodBlock {
    private static final VoxelShape[] COLLISION =
    buildShapes(true, 0.125, 0.5, 0.375);
    private static final VoxelShape[] OUTLINE =
    buildShapes(false, 0.125, 0.5, 0.375);

    public RetractedHalf1CylindricalRodBlock(Settings settings) {
        super(settings, COLLISION, OUTLINE, false);
    }
}
