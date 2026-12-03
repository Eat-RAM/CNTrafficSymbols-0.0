package io.github.eat_ram.cntrafficsymbols.v0d0.block;

import net.minecraft.util.shape.VoxelShape;

public class ExtendedFull1CylindricalRodBlock
extends AbstractFaceCylindricalRodBlock {
    private static final VoxelShape[] COLLISION =
    buildShapes(true, -0.125, 0.0, 1.125);
    private static final VoxelShape[] OUTLINE =
    buildShapes(false, 0.0, 0.0, 1.0);

    public ExtendedFull1CylindricalRodBlock(Settings settings) {
        super(settings, COLLISION, OUTLINE, true);
    }
}
