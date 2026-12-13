package io.github.eat_ram.cntrafficsymbols.v0d0.client.render.be;

import io.github.eat_ram.cntrafficsymbols.core.struct.DoubleFaceFacing90;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.AllBlocks;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .HighwayExitNumberBlockEntity;
import io.github.eat_ram.cntrafficsymbols.v0d0.client.render.ShadeColorHelper;
import net.minecraft.block.BlockState;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.world.World;

import static io.github.eat_ram.cntrafficsymbols.core.struct.DoubleFaceFacing90
              .FACING;
import static net.minecraft.world.LightUtil.getBlockBrightness;

public class HighwayExitNumberBERenderer
implements CustomBERenderer<HighwayExitNumberBlockEntity> {
    private static final int GREEN = 0xFF009030;
    private static final int WHITE = 0xFFFFFFFF;

    private final TextRenderer tr;

    public
    HighwayExitNumberBERenderer(BlockEntityRendererFactory.Context ctx) {
        this.tr = ctx.textRenderer();
    }

    @Override
    public void render(
        CustomBERenderState<HighwayExitNumberBlockEntity> state,
        MatrixStack matrices, OrderedRenderCommandQueue queue,
        net.minecraft.client.render.state.CameraRenderState cameraState
    ) {
        HighwayExitNumberBlockEntity be = state.blockEntity;
        String l1 = be.getLine1();
        String l2 = be.getLine2();
        String num = be.getExitNumber();
        if (l1.isEmpty() && l2.isEmpty() && num.isEmpty()) {
            return;
        }
        World w = be.getWorld();
        int light = w != null ? getBlockBrightness(w, be.getPos()) : 15728880;
        BlockState st = be.getCachedState();
        boolean isShort =
        st.getBlock() == AllBlocks.HIGHWAY_EXIT_NUMBER_SHORT_MIDDLE;
        float boxDx = isShort ? -0.3725f : -1.01f;
        float numDx = isShort ? 0.7175f : 0.405f;
        matrices.push();
        matrices.translate(0.5f, 0.5f, 0.5f);
        DoubleFaceFacing90 facing = st.get(FACING);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(
            (facing.isWall() ? 8 - facing.id : ((8 - facing.id) % 4)) * 90f
        ));
        if (facing.isWall()) {
            matrices.translate(0f, 0f, -0.5f);
        }
        this.renderSide(matrices, light, queue, l1, l2, num, boxDx, numDx);
        if (!facing.isSingle()) {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180f));
            this.renderSide(matrices, light, queue, l1, l2, num, boxDx, numDx);
        }
        matrices.pop();
    }

    private void renderSide(
        MatrixStack matrices, int light, OrderedRenderCommandQueue queue,
        String l1, String l2, String num, float boxDx, float numDx
    ) {
        if (l2.isEmpty()) {
            if (!l1.isEmpty()) {
                this.drawStr(
                    matrices, light, queue, l1, boxDx, 0.0375f, 3.5f, WHITE
                );
            }
        } else if (l1.isEmpty()) {
            this
            .drawStr(matrices, light, queue, l2, boxDx, 0.0375f, 3.5f, WHITE);
        } else {
            this
            .drawStr(matrices, light, queue, l1, boxDx, 0.028f, 8.5f, WHITE);
            this
            .drawStr(matrices, light, queue, l2, boxDx, 0.028f, -1.5f, WHITE);
        }
        if (!num.isEmpty()) {
            this
            .drawStr(matrices, light, queue, num, numDx, 0.052f, 3.5f, GREEN);
        }
    }

    private void drawStr(
        MatrixStack matrices, int light, OrderedRenderCommandQueue queue,
        String s, float dx, float scale, float yShiftPx, int color
    ) {
        matrices.push();
        matrices.translate(dx, yShiftPx * scale, 0.065f);
        matrices.scale(scale, -scale, scale);
        OrderedText odt = Text.literal(s).asOrderedText();
        queue.submitText(
            matrices, (float)(-this.tr.getWidth(odt) / 2), 0f, odt, false,
            TextRenderer.TextLayerType.POLYGON_OFFSET, light,
            ShadeColorHelper.shadeColor(matrices, color), 0, 0
        );
        matrices.pop();
    }
}
