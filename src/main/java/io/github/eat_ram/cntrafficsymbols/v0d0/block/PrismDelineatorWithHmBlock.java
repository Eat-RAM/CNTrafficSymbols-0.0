package io.github.eat_ram.cntrafficsymbols.v0d0.block;

import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .HighwayHmSignBlockEntity;
import io.github.eat_ram.cntrafficsymbols.v0d0.network
       .OpenEditTrafficSignPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;

public class PrismDelineatorWithHmBlock extends PrismDelineatorBlock
implements BlockEntityProvider {
    public PrismDelineatorWithHmBlock(Settings settings) {
        super(settings);
    }

    @Override
    @Contract("_, _ -> new")
    public BlockEntity createBlockEntity(BlockPos p, BlockState st) {
        return new HighwayHmSignBlockEntity(p, st);
    }

    @Override
    public void onPlaced(
        World world, BlockPos pos, BlockState state,
        @Nullable LivingEntity placer, ItemStack itemStack
    ) {
        if (world.isClient()) {
            world.getBlockEntity(pos, HighwayHmSignBlockEntity.TYPE)
            .ifPresent(be -> be.setCustomName(itemStack.getCustomName()));
        } else if (itemStack.getCustomName() != null) {
            world.getBlockEntity(pos, HighwayHmSignBlockEntity.TYPE)
            .ifPresent(be -> be.setCustomName(itemStack.getName()));
        }
    }

    @Override
    public ItemStack getPickStack(
        WorldView world, BlockPos pos, BlockState state, boolean includeData
    ) {
        BlockEntity be = world.getBlockEntity(pos);
        if (!(be instanceof HighwayHmSignBlockEntity hm)) {
            return super.getPickStack(world, pos, state, includeData);
        }
        ItemStack stack = new ItemStack(this.asItem());
        if (includeData) {
            stack.set(DataComponentTypes.CUSTOM_NAME, hm.getCustomName());
        }
        return stack;
    }

    @Override
    public ActionResult onUse(
        BlockState state, World world, BlockPos pos, PlayerEntity player,
        BlockHitResult hit
    ) {
        if (player instanceof ServerPlayerEntity spe) {
            ServerPlayNetworking.send(spe, new OpenEditTrafficSignPayload(
                pos, OpenEditTrafficSignPayload.TYPE_HIGHWAY_HM, hit.getSide()
            ));
        }
        return ActionResult.SUCCESS_SERVER;
    }
}
