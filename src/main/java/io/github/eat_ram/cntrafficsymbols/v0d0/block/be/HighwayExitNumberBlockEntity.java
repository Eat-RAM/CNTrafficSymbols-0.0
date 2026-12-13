package io.github.eat_ram.cntrafficsymbols.v0d0.block.be;

import io.github.eat_ram.cntrafficsymbols.v0d0.block.AllBlocks;
import net.fabricmc.fabric.api.object.builder.v1.block.entity
       .FabricBlockEntityTypeBuilder;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryView;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.NotNull;

public class HighwayExitNumberBlockEntity extends BlockEntity {
    public static final BlockEntityType<HighwayExitNumberBlockEntity> TYPE =
    FabricBlockEntityTypeBuilder.create(
        HighwayExitNumberBlockEntity::new,
        AllBlocks.HIGHWAY_EXIT_NUMBER_SHORT_MIDDLE,
        AllBlocks.HIGHWAY_EXIT_NUMBER_LONG_MIDDLE
    ).build();

    private @NotNull String line1 = "";
    private @NotNull String line2 = "";
    private @NotNull String exitNumber = "";

    public HighwayExitNumberBlockEntity(BlockPos p, BlockState st) {
        super(TYPE, p, st);
    }

    public @NotNull String getLine1() {
        return this.line1;
    }

    public void setLine1(@NotNull String s) {
        this.line1 = s;
    }

    public @NotNull String getLine2() {
        return this.line2;
    }

    public void setLine2(@NotNull String s) {
        this.line2 = s;
    }

    public @NotNull String getExitNumber() {
        return this.exitNumber;
    }

    public void setExitNumber(@NotNull String s) {
        this.exitNumber = s;
    }

    @Override
    protected void writeData(WriteView view) {
        super.writeData(view);
        view.putString("Line1", this.line1);
        view.putString("Line2", this.line2);
        view.putString("ExitNumber", this.exitNumber);
    }

    @Override
    protected void readData(ReadView view) {
        super.readData(view);
        this.line1 = view.getString("Line1", "");
        this.line2 = view.getString("Line2", "");
        this.exitNumber = view.getString("ExitNumber", "");
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public NbtCompound
    toInitialChunkDataNbt(RegistryView.WrapperLookup registries) {
        return this.createNbt(registries);
    }
}
