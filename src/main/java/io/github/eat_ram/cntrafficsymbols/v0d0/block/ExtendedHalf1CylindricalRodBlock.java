package io.github.eat_ram.cntrafficsymbols.v0d0.block;

import net.minecraft.util.shape.VoxelShape;

public class ExtendedHalf1CylindricalRodBlock
extends AbstractFaceCylindricalRodBlock {
    private static final VoxelShape[] COLLISION =
    buildShapes(true, -0.125, 0.5, 0.625);
    private static final VoxelShape[] OUTLINE =
    buildShapes(false, -0.125, 0.5, 0.625);

    public ExtendedHalf1CylindricalRodBlock(Settings settings) {
        super(settings, COLLISION, OUTLINE, true);
    }
}
