package io.github.eat_ram.cntrafficsymbols.v0d0.block;

import io.github.eat_ram.cntrafficsymbols.core.block.WideBoardBlock;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .HighwayExitNumberBlockEntity;
import io.github.eat_ram.cntrafficsymbols.v0d0.network
       .OpenEditTrafficSignPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class HighwayExitNumberSideBlock extends WideBoardBlock {
    public HighwayExitNumberSideBlock(Settings settings) {
        super(settings);
    }

    public HighwayExitNumberSideBlock(WideBoardBlock cb, Settings settings) {
        super(cb, settings);
    }

    @Override
    public ActionResult onUse(
        BlockState state, World world, BlockPos pos, PlayerEntity player,
        BlockHitResult hit
    ) {
        if (player instanceof ServerPlayerEntity spe) {
            for (Direction dir : Direction.Type.HORIZONTAL) {
                BlockPos np = pos.offset(dir);
                if (world.getBlockEntity(np) instanceof
                    HighwayExitNumberBlockEntity) {
                    ServerPlayNetworking
                    .send(spe, new OpenEditTrafficSignPayload(
                        np,
                        OpenEditTrafficSignPayload.TYPE_HIGHWAY_EXIT_NUMBER,
                        hit.getSide()
                    ));
                    return ActionResult.SUCCESS_SERVER;
                }
            }
        }
        return ActionResult.PASS;
    }
}
