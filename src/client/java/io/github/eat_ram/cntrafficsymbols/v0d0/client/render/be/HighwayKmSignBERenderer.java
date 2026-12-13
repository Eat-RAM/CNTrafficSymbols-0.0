package io.github.eat_ram.cntrafficsymbols.v0d0.client.render.be;

import io.github.eat_ram.cntrafficsymbols.v0d0.client.render.ShadeColorHelper;
import net.minecraft.block.BlockState;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .HighwayKmSignBlockEntity;

import static io.github.eat_ram.cntrafficsymbols.core.struct.Attachment3
              .ATTACHMENT;
import static io.github.eat_ram.cntrafficsymbols.core.struct.DoubleFaceFacing
              .FACING;
import static net.minecraft.world.LightUtil.getBlockBrightness;

public class HighwayKmSignBERenderer
implements CustomBERenderer<HighwayKmSignBlockEntity> {
    private static final Vec3d TEXT_OFFSET = new Vec3d(0, 0.25, 0.0375);
    private static final Vec3d INT_OFFSET = new Vec3d(0, 0.625, 0.0375);
    public static final float UP_OFFSET = 0.259375f;
    public static final float DOWN_OFFSET = -0.259375f;
    private final TextRenderer tr;

    public HighwayKmSignBERenderer(BlockEntityRendererFactory.Context ctx) {
        this.tr = ctx.textRenderer();
    }

    @Override
    public void render(
        CustomBERenderState<HighwayKmSignBlockEntity> state,
        MatrixStack matrices, OrderedRenderCommandQueue queue,
        net.minecraft.client.render.state.CameraRenderState cameraState
    ) {
        HighwayKmSignBlockEntity ett = state.blockEntity;
        net.minecraft.world.World wrld = ett.getWorld();
        int light =
        wrld != null ? getBlockBrightness(wrld, ett.getPos()) : 15728880;
        Text tx = ett.getCustomName();
        int km = ett.getKm();
        if (km < 0) {
            km = ~km;
        }
        boolean pf = ett.isPointFive();
        BlockState st = ett.getCachedState();
        matrices.push();
        this.setAngles(matrices, st.get(FACING).isWall() ? (
            26 - st.get(FACING).id
        ) * 90f : (((32 - st.get(FACING).id) % 16) * 22.5f), st);
        if (tx != null) {
            this.renderText(matrices, light, queue, tx, true);
        }
        this.renderKm(matrices, light, queue, km, pf, true);
        if (!st.get(FACING).isSingle()) {
            if (tx != null) {
                this.renderText(matrices, light, queue, tx, false);
            }
            this.renderKm(matrices, light, queue, km, pf, false);
        }
        matrices.pop();
    }

    void
    setAngles(MatrixStack matrices, float rotationDegrees, BlockState st) {
        matrices.translate(.5f, .375f, .5f);
        matrices.multiply(
            RotationAxis.POSITIVE_Y.rotationDegrees(rotationDegrees)
        );
        if (st.get(FACING).isWall()) {
            matrices.translate(0f, 0f, -.5f);
        }
        switch (st.get(ATTACHMENT).id) {
            case 1: matrices.translate(0f, DOWN_OFFSET, 0f); break;
            case 2: matrices.translate(0f, UP_OFFSET, 0f); break;
        }
    }

    private void renderText(
        MatrixStack matrices, int light, OrderedRenderCommandQueue queue,
        Text tx, boolean front
    ) {
        matrices.push();
        setTextAngles(matrices, front, TEXT_OFFSET);
        int i = ShadeColorHelper.shadeColor(matrices, -1);
        int j = 16;
        OrderedText odt = tx.asOrderedText();
        queue.submitText(
            matrices, (float)(-this.tr.getWidth(odt) / 2), (float)j, odt,
            false, TextRenderer.TextLayerType.POLYGON_OFFSET, light, i, 0, 0
        );
        matrices.pop();
    }

    private static void
    setTextAngles(MatrixStack matrices, boolean front, Vec3d translation) {
        if (!front) {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180f));
        }
        float f = .01171875f;
        matrices.translate(translation.x, translation.y, translation.z);
        matrices.scale(f, -f, f);
    }

    private void renderKm(
        MatrixStack matrices, int light, OrderedRenderCommandQueue queue,
        int v, boolean pointFive, boolean front
    ) {
        matrices.push();
        setIntAngles(matrices, front, INT_OFFSET);
        int i = ShadeColorHelper.shadeColor(matrices, -1);
        int j = 16;
        String s = v + (pointFive ? ".\u2085" : "");
        OrderedText odt = Text.literal(s).asOrderedText();
        queue.submitText(
            matrices, (float)(-this.tr.getWidth(odt) / 2), (float)j, odt,
            false, TextRenderer.TextLayerType.POLYGON_OFFSET, light, i, 0, 0
        );
        matrices.pop();
    }

    private static void
    setIntAngles(MatrixStack matrices, boolean front, Vec3d translation) {
        if (!front) {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180f));
        }
        float f = .01953125f;
        matrices.translate(translation.x, translation.y, translation.z);
        matrices.scale(f, -f, f);
    }
}
