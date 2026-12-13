package io.github.eat_ram.cntrafficsymbols.v0d0.block;

import io.github.eat_ram.cntrafficsymbols.core.block.WideBoardBlock;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .MultiFuncSignBlockEntity;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;

public class MultiFuncSignBeBlock extends MultiFuncSignBlock
implements BlockEntityProvider {
    public MultiFuncSignBeBlock(
        double xMin, double xMax, double yMax,
        boolean leftEdge, boolean rightEdge, Settings settings
    ) {
        super(xMin, xMax, yMax, leftEdge, rightEdge, settings);
    }

    public MultiFuncSignBeBlock(
        double xMin, double xMax, double yMax,
        boolean leftEdge, boolean rightEdge,
        WideBoardBlock cb, Settings settings
    ) {
        super(xMin, xMax, yMax, leftEdge, rightEdge, cb, settings);
    }

    @Override
    @Contract("_, _ -> new")
    public @Nullable BlockEntity createBlockEntity(BlockPos p, BlockState st) {
        return new MultiFuncSignBlockEntity(p, st);
    }
}
