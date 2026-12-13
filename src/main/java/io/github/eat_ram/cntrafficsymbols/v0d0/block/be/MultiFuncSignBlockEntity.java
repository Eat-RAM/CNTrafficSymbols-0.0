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
import org.jetbrains.annotations.Nullable;

public class MultiFuncSignBlockEntity extends BlockEntity {
    public record
    HeaderData(@NotNull String text, int textColor, int bgColor) {}

    public record DestData(@NotNull String text, @NotNull String subText) {}

    public record DistData(short meters, boolean arrowRight) {}

    public static final byte MODE_EMPTY = 0;
    public static final byte MODE_HEADER = 1;
    public static final byte MODE_ROUTE = 2;
    public static final byte MODE_DEST = 3;
    public static final byte MODE_DIST = 4;

    public static final BlockEntityType<MultiFuncSignBlockEntity> TYPE =
    FabricBlockEntityTypeBuilder.create(
        MultiFuncSignBlockEntity::new,
        AllBlocks.GREEN_MULTIFUNC_SIGN_LS_TL,
        AllBlocks.GREEN_MULTIFUNC_SIGN_LS_TL_H50,
        AllBlocks.GREEN_MULTIFUNC_SIGN_LS_ML,
        AllBlocks.GREEN_MULTIFUNC_SIGN_LS_BL,
        AllBlocks.GREEN_MULTIFUNC_SIGN_RS_TR,
        AllBlocks.GREEN_MULTIFUNC_SIGN_RS_TR_H50,
        AllBlocks.GREEN_MULTIFUNC_SIGN_RS_MR,
        AllBlocks.GREEN_MULTIFUNC_SIGN_RS_BR
    ).build();

    private byte rowMode = MODE_EMPTY;
    private @Nullable Object data;

    public MultiFuncSignBlockEntity(BlockPos p, BlockState st) {
        super(TYPE, p, st);
    }

    public byte getRowMode() {
        return this.rowMode;
    }

    public @Nullable Object getData() {
        return this.data;
    }

    public void setEmpty() {
        this.rowMode = MODE_EMPTY;
        this.data = null;
    }

    public void setHeader(@NotNull String text, int textColor, int bgColor) {
        this.rowMode = MODE_HEADER;
        this.data =
        new HeaderData(text, textColor | 0xFF000000, bgColor | 0xFF000000);
    }

    public void setRoute(@NotNull String route) {
        this.rowMode = MODE_ROUTE;
        this.data = route;
    }

    public void setDest(@NotNull String text, @NotNull String subText) {
        this.rowMode = MODE_DEST;
        this.data = new DestData(text, subText);
    }

    public void setDist(short meters, boolean arrowRight) {
        this.rowMode = MODE_DIST;
        this.data = new DistData(meters < 0 ? (short)0 : meters, arrowRight);
    }

    public void readFromNbt(@NotNull NbtCompound nbt) {
        switch (nbt.getByte("RowMode", MODE_EMPTY)) {
            case MODE_HEADER:
                this.setHeader(
                    nbt.getString("Text", "\u56FD\u5BB6\u9AD8\u901F"),
                    nbt.getInt("TextColor", 0xFFFFFFFF),
                    nbt.getInt("BgColor", 0xFFE00000)
                );
                break;
            case MODE_ROUTE:
                this.setRoute(nbt.getString("Text", ""));
                break;
            case MODE_DEST:
                this.setDest(nbt.getString("Text", ""),
                             nbt.getString("SubText", ""));
                break;
            case MODE_DIST:
                this.setDist(nbt.getShort("Meters", (short)0),
                             nbt.getBoolean("ArrowRight", true));
                break;
            default:
                this.setEmpty();
        }
    }

    @Override
    protected void writeData(WriteView view) {
        super.writeData(view);
        view.putByte("RowMode", this.rowMode);
        switch (this.rowMode) {
            case MODE_HEADER:
                if (this.data instanceof HeaderData h) {
                    view.putString("Text", h.text());
                    view.putInt("TextColor", h.textColor());
                    view.putInt("BgColor", h.bgColor());
                }
                break;
            case MODE_ROUTE:
                if (this.data instanceof String r) {
                    view.putString("Text", r);
                }
                break;
            case MODE_DEST:
                if (this.data instanceof DestData d) {
                    view.putString("Text", d.text());
                    view.putString("SubText", d.subText());
                }
                break;
            case MODE_DIST:
                if (this.data instanceof DistData d) {
                    view.putShort("Meters", d.meters());
                    view.putBoolean("ArrowRight", d.arrowRight());
                }
                break;
        }
    }

    @Override
    protected void readData(ReadView view) {
        super.readData(view);
        switch (view.getByte("RowMode", MODE_EMPTY)) {
            case MODE_HEADER:
                this.setHeader(
                    view.getString("Text", "\u56FD\u5BB6\u9AD8\u901F"),
                    view.getInt("TextColor", 0xFFFFFFFF),
                    view.getInt("BgColor", 0xFFE00000)
                );
                break;
            case MODE_ROUTE:
                this.setRoute(view.getString("Text", ""));
                break;
            case MODE_DEST:
                this.setDest(
                    view.getString("Text", ""), view.getString("SubText", "")
                );
                break;
            case MODE_DIST:
                this.setDist(
                    (short)view.getShort("Meters", (short)0),
                    view.getBoolean("ArrowRight", true)
                );
                break;
            default:
                this.setEmpty();
        }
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
