package io.github.eat_ram.cntrafficsymbols.v0d0.block;

import net.minecraft.util.shape.VoxelShape;

public class RetractedFull1CylindricalRodBlock
extends AbstractFaceCylindricalRodBlock {
    private static final VoxelShape[] COLLISION =
    buildShapes(true, 0.125, 0.0, 0.875);
    private static final VoxelShape[] OUTLINE =
    buildShapes(false, 0.125, 0.0, 0.875);

    public RetractedFull1CylindricalRodBlock(Settings settings) {
        super(settings, COLLISION, OUTLINE, false);
    }
}
