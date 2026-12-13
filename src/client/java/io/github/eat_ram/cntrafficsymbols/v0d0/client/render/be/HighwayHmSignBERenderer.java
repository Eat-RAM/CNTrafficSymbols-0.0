package io.github.eat_ram.cntrafficsymbols.v0d0.client.render.be;

import io.github.eat_ram.cntrafficsymbols.v0d0.client.render.ShadeColorHelper;
import net.minecraft.block.BlockState;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import io.github.eat_ram.cntrafficsymbols.core.struct.HorPosition9;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.PrismDelineatorBlock;
import io.github.eat_ram.cntrafficsymbols.v0d0.block
       .PrismDelineatorWithHmBlock;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .HighwayHmSignBlockEntity;
import org.joml.Vector2dc;

import static io.github.eat_ram.cntrafficsymbols.core.struct.Attachment3
              .ATTACHMENT;
import static io.github.eat_ram.cntrafficsymbols.core.struct.DoubleFaceFacing
              .FACING;
import static net.minecraft.world.LightUtil.getBlockBrightness;

public class HighwayHmSignBERenderer
implements CustomBERenderer<HighwayHmSignBlockEntity> {
    private static final Vec3d TEXT_OFFSET =
    new Vec3d(0, 0.1640625, 0.0234375);
    private static final Vec3d POST_TEXT_OFFSET =
    new Vec3d(0, 0.0390625, 0.048875);
    public static final float UP_OFFSET = 0.4375f;
    public static final float DOWN_OFFSET = -0.4375f;
    private final TextRenderer tr;

    public HighwayHmSignBERenderer(BlockEntityRendererFactory.Context ctx) {
        this.tr = ctx.textRenderer();
    }

    @Override
    public void render(
        CustomBERenderState<HighwayHmSignBlockEntity> state,
        MatrixStack matrices, OrderedRenderCommandQueue queue,
        net.minecraft.client.render.state.CameraRenderState cameraState
    ) {
        HighwayHmSignBlockEntity ett = state.blockEntity;
        Text tx = ett.getCustomName();
        if (tx == null) {
            return;
        }
        net.minecraft.world.World wrld = ett.getWorld();
        int light =
        wrld != null ? getBlockBrightness(wrld, ett.getPos()) : 15728880;
        BlockState st = ett.getCachedState();
        matrices.push();
        if (st.getBlock() instanceof PrismDelineatorWithHmBlock) {
            Vector2dc c = PrismDelineatorBlock.SUB_CENTERS.get(
                st.get(HorPosition9.POSITION).id
            );
            matrices.translate(c.x(), 0.9124756, c.y());
            float deg = switch (st.get(PrismDelineatorBlock.FACING)) {
                case SOUTH -> 90f;
                case EAST -> 180f;
                case NORTH -> 270f;
                default -> 0f;
            };
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(deg));
            this
            .renderText(matrices, light, queue, tx, true, POST_TEXT_OFFSET);
        } else {
            this.setAngles(matrices, st.get(FACING).isWall() ? (
                26 - st.get(FACING).id
            ) * 90f : (((32 - st.get(FACING).id) % 16) * 22.5f), st);
            this.renderText(matrices, light, queue, tx, true, TEXT_OFFSET);
            if (!st.get(FACING).isSingle()) {
                this
                .renderText(matrices, light, queue, tx, false, TEXT_OFFSET);
            }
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

    void renderText(
        MatrixStack matrices, int light, OrderedRenderCommandQueue queue,
        Text tx, boolean front, Vec3d offset
    ) {
        matrices.push();
        setTextAngles(matrices, front, offset);
        int i = ShadeColorHelper.shadeColor(matrices, 0xff009030);
        int j = 16;
        net.minecraft.text.OrderedText odt = tx.asOrderedText();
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
        float f = 0.0029296875f;
        matrices.translate(translation.x, translation.y, translation.z);
        matrices.scale(f, -f, f);
    }
}
