package io.github.eat_ram.cntrafficsymbols.v0d0.client.render.be;

import io.github.eat_ram.cntrafficsymbols.core.struct.DoubleFaceFacing90;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.MultiFuncSignBlock;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .MultiFuncSignBlockEntity;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .MultiFuncSignBlockEntity.DestData;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .MultiFuncSignBlockEntity.DistData;
import io.github.eat_ram.cntrafficsymbols.v0d0.block.be
       .MultiFuncSignBlockEntity.HeaderData;
import io.github.eat_ram.cntrafficsymbols.v0d0.client.render.ShadeColorHelper;
import io.github.eat_ram.cntrafficsymbols.v0d0.helper.RegisterHelper;
import net.minecraft.block.BlockState;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.world.World;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import static io.github.eat_ram.cntrafficsymbols.core.struct.DoubleFaceFacing90
              .FACING;
import static io.github.eat_ram.cntrafficsymbols.v0d0.block.be
              .MultiFuncSignBlockEntity.MODE_DEST;
import static io.github.eat_ram.cntrafficsymbols.v0d0.block.be
              .MultiFuncSignBlockEntity.MODE_DIST;
import static io.github.eat_ram.cntrafficsymbols.v0d0.block.be
              .MultiFuncSignBlockEntity.MODE_EMPTY;
import static io.github.eat_ram.cntrafficsymbols.v0d0.block.be
              .MultiFuncSignBlockEntity.MODE_HEADER;
import static io.github.eat_ram.cntrafficsymbols.v0d0.block.be
              .MultiFuncSignBlockEntity.MODE_ROUTE;
import static net.minecraft.client.render.OverlayTexture.DEFAULT_UV;
import static net.minecraft.world.LightUtil.getBlockBrightness;

public class MultiFuncSignBERenderer
implements CustomBERenderer<MultiFuncSignBlockEntity> {
    private static final int WHITE = 0xFFFFFFFF;
    private static final Identifier WHITE_TEX =
    RegisterHelper.nsId("textures/block/white_floor_line_eighths.png");
    private static final Identifier ARROW_TEX =
    RegisterHelper.nsId("textures/block/interchange_arrow_right.png");

    @Contract(pure = true)
    private static Direction rightDirForRot(float rotDeg) {
        return switch ((Math.round(rotDeg / 90f) % 4 + 4) & 3) {
            case 0 -> Direction.EAST;
            case 1 -> Direction.NORTH;
            case 2 -> Direction.WEST;
            default -> Direction.SOUTH;
        };
    }

    @Contract("_, _, _, _ -> new")
    private static float[]
    measureRow(World w, BlockPos pos, MultiFuncSignBlock b, float rotDeg) {
        if (w == null) {
            return new float[]{1f, 0f};
        }
        Direction scan = b.leftEdge ? rightDirForRot(rotDeg) :
                         rightDirForRot(rotDeg).getOpposite();
        float totalW = b.boardWidth;
        for (int k = 1; k <= 12; k++) {
            if (!(w.getBlockState(pos.offset(scan, k)).getBlock() instanceof
                  MultiFuncSignBlock nb)) {
                break;
            }
            totalW += nb.boardWidth;
            if ((b.leftEdge && nb.rightEdge) || (b.rightEdge && nb.leftEdge)) {
                break;
            }
        }
        return new float[]{
            totalW, (b.leftEdge ? 1f : -1f) * (totalW - 1f) / 2f
        };
    }

    @Contract("_ -> new")
    private static String[] splitSubscript(@NotNull String raw) {
        int under = raw.indexOf('_');
        if (under >= 0) {
            return new String[]{
                raw.substring(0, under), raw.substring(under + 1)
            };
        }
        StringBuilder main = new StringBuilder();
        StringBuilder sub = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c >= '\u2080' && c <= '\u2089') {
                sub.append((char)('0' + (c - '\u2080')));
            } else {
                main.append(c);
            }
        }
        if (!sub.isEmpty()) {
            return new String[]{main.toString(), sub.toString()};
        }
        if (raw.length() == 5 && Character.isLetter(raw.charAt(0)) &&
            raw.substring(1).chars().allMatch(Character::isDigit)) {
            return new String[]{raw.substring(0, 3), raw.substring(3)};
        }
        return new String[]{raw, ""};
    }

    @Contract("_ -> new")
    private static String[] formatParts(short m) {
        return (m < 1000) ? (m > 0 ? new String[]{Integer.toString(m), "m"} :
                             new String[]{"", ""}) :
               new String[]{m % 1000 == 0 ? Integer.toString(m / 1000) :
                            Float.toString(m / 1000f), "km"};
    }

    private static void drawRect(
        MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
        float x1, float y1, float x2, float y2, float z, int argb
    ) {
        drawTexRect(
            matrices, queue, WHITE_TEX, light, x1, y1, x2, y2, z,
            0f, 0f, 1f, 1f, argb
        );
    }

    private static void drawTexRect(
        MatrixStack matrices, OrderedRenderCommandQueue queue, Identifier tex,
        int light, float x1, float y1, float x2, float y2, float z,
        float u1, float v1, float u2, float v2, int argb
    ) {
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        queue.submitCustom(matrices, RenderLayers.entityCutoutNoCull(tex),
                           (entry, vc) -> {
            vc.vertex(entry, x1, y1, z).color(r, g, b, a)
            .texture(u1, v2).overlay(DEFAULT_UV).light(light)
            .normal(entry, 0f, 0f, 1f);
            vc.vertex(entry, x2, y1, z).color(r, g, b, a)
            .texture(u2, v2).overlay(DEFAULT_UV).light(light)
            .normal(entry, 0f, 0f, 1f);
            vc.vertex(entry, x2, y2, z).color(r, g, b, a)
            .texture(u2, v1).overlay(DEFAULT_UV).light(light)
            .normal(entry, 0f, 0f, 1f);
            vc.vertex(entry, x1, y2, z).color(r, g, b, a)
            .texture(u1, v1).overlay(DEFAULT_UV).light(light)
            .normal(entry, 0f, 0f, 1f);
        });
    }

    private final TextRenderer tr;

    public MultiFuncSignBERenderer(BlockEntityRendererFactory.Context ctx) {
        this.tr = ctx.textRenderer();
    }

    @Override
    public void render(
        CustomBERenderState<MultiFuncSignBlockEntity> state,
        MatrixStack matrices, OrderedRenderCommandQueue queue,
        net.minecraft.client.render.state.CameraRenderState cameraState
    ) {
        MultiFuncSignBlockEntity be = state.blockEntity;
        byte mode = be.getRowMode();
        if (mode == MODE_EMPTY) {
            return;
        }
        BlockState st = be.getCachedState();
        if (!(st.getBlock() instanceof MultiFuncSignBlock blk)) {
            return;
        }
        World w = be.getWorld();
        int light = w != null ? getBlockBrightness(w, be.getPos()) : 15728880;
        DoubleFaceFacing90 facing = st.get(FACING);
        float rotDeg =
        (facing.isWall() ? 8 - facing.id : ((8 - facing.id) % 4)) * 90f;
        float[] dims = measureRow(w, be.getPos(), blk, rotDeg);
        float totalW = dims[0];
        float dx = dims[1];
        float yTopOff = blk.boardHeight < 0.75f ? 0f : 0.5f;

        matrices.push();
        matrices.translate(0.5f, 0.5f, 0.5f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(rotDeg));
        if (facing.isWall()) {
            matrices.translate(0f, 0f, -0.5f);
        }
        this.renderSide(matrices, queue, light, be, dx, totalW, yTopOff);
        if (!facing.isSingle()) {
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180f));
            float[] backDims = measureRow(w, be.getPos(), blk, rotDeg + 180f);
            this.renderSide(
                matrices, queue, light, be, backDims[1], backDims[0], yTopOff
            );
        }
        matrices.pop();
    }

    private void renderSide(
        MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
        MultiFuncSignBlockEntity be, float dx, float totalW, float yTopOff
    ) {
        switch (be.getRowMode()) {
            case MODE_HEADER:
                this.renderHeader(matrices, queue, light, be, dx, yTopOff);
                break;
            case MODE_ROUTE:
                this.renderRoute(matrices, queue, light, be, dx);
                break;
            case MODE_DEST:
                this.renderDest(matrices, queue, light, be, dx, totalW);
                break;
            case MODE_DIST:
                this.renderDist(matrices, queue, light, be, dx, totalW);
                break;
        }
    }

    private void renderHeader(
        MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
        MultiFuncSignBlockEntity be, float dx, float yTopOff
    ) {
        if (!(be.getData() instanceof HeaderData h) || h.text().isEmpty()) {
            return;
        }
        String text = h.text();
        float hw = 0.85f;
        float bt = 0.025f;
        drawRect(
            matrices, queue, light, dx - hw - bt, -0.644f + yTopOff,
            dx + hw + bt, -0.339f + yTopOff, 0.0635f, WHITE
        );
        drawRect(
            matrices, queue, light, dx - hw, -0.644f + yTopOff,
            dx + hw, -0.364f + yTopOff, 0.0645f, h.bgColor()
        );
        float tw = this.tr.getWidth(text);
        float scale = tw > 0 ? Math.min(0.026f, 1.56f / tw) : 0.026f;
        this.drawText(
            matrices, queue, light, text, dx, -0.504f + yTopOff + 4f * scale,
            0.066f, scale, h.textColor(), true
        );
    }

    private void renderRoute(
        MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
        MultiFuncSignBlockEntity be, float dx
    ) {
        if (!(be.getData() instanceof String raw)) {
            return;
        }
        String route = raw.trim();
        if (route.isEmpty()) {
            return;
        }
        float hw = 0.85f;
        float bt = 0.025f;
        drawRect(matrices, queue, light,
                 dx - hw - bt, -0.364f, dx - hw, 0.636f, 0.0638f, WHITE);
        drawRect(matrices, queue, light,
                 dx + hw, -0.364f, dx + hw + bt, 0.636f, 0.0638f, WHITE);
        drawRect(matrices, queue, light,
                 dx - hw - bt, -0.389f, dx + hw + bt, -0.364f, 0.0638f, WHITE);

        String[] parts = splitSubscript(route);
        float sMain = 0.068f;
        float sSub = 0.044f;
        float wMain = this.tr.getWidth(parts[0]) * sMain;
        float wSub =
        parts[1].isEmpty() ? 0f : this.tr.getWidth(parts[1]) * sSub;
        float total = wMain + wSub;
        if (total > 1.56f) {
            float k = 1.56f / total;
            sMain *= k;
            sSub *= k;
            wMain *= k;
            total = 1.56f;
        }
        float sx = dx - total / 2f;
        this.drawText(
            matrices, queue, light, parts[0], sx,
            -0.004f + 4f * sMain, 0.066f, sMain, WHITE, false
        );
        if (!parts[1].isEmpty()) {
            this.drawText(
                matrices, queue, light, parts[1], sx + wMain,
                -0.11f + 4f * sSub, 0.066f, sSub, WHITE, false
            );
        }
    }

    private void renderDest(
        MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
        MultiFuncSignBlockEntity be, float dx, float totalW
    ) {
        if (!(be.getData() instanceof DestData d)) {
            return;
        }
        String text = d.text();
        String sub = d.subText();
        if (text.isEmpty() && sub.isEmpty()) {
            return;
        }
        float maxW = Math.max(1f, totalW - 0.5f);
        if (sub.isEmpty()) {
            float tw = this.tr.getWidth(text);
            float scale = tw > 0 ? Math.min(0.072f, maxW / tw) : 0.072f;
            this.drawText(
                matrices, queue, light, text, dx, 0.089f + 4f * scale,
                0.065f, scale, WHITE, true
            );
            return;
        }
        if (!text.isEmpty()) {
            float tw = this.tr.getWidth(text);
            float scale = tw > 0 ? Math.min(0.062f, maxW / tw) : 0.062f;
            this.drawText(
                matrices, queue, light, text, dx, 0.20f + 4f * scale,
                0.065f, scale, WHITE, true
            );
        }
        float sw = this.tr.getWidth(sub);
        float sScale = sw > 0 ? Math.min(0.028f, maxW / sw) : 0.028f;
        this.drawText(
            matrices, queue, light, sub, dx, -0.22f + 4f * sScale,
            0.065f, sScale, WHITE, true
        );
    }

    private void renderDist(
        MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
        MultiFuncSignBlockEntity be, float dx, float totalW
    ) {
        if (!(be.getData() instanceof DistData d)) {
            return;
        }
        short m = d.meters();
        boolean right = d.arrowRight();
        float hs = 0.304f;
        float ay = 0.179f;
        float u1 = right ? 0f : 1f;
        float u2 = right ? 1f : 0f;

        if (m <= 0) {
            drawTexRect(
                matrices, queue, ARROW_TEX, light, dx - hs, ay - hs,
                dx + hs, ay + hs, 0.065f, u1, 0f, u2, 1f, WHITE
            );
            return;
        }

        float off = Math.min(0.911f, totalW * 0.243f);
        float ax = right ? dx + off : dx - off;
        float tx = right ? dx - off * 0.666f : dx + off * 0.666f;
        drawTexRect(
            matrices, queue, ARROW_TEX, light, ax - hs, ay - hs,
            ax + hs, ay + hs, 0.065f, u1, 0f, u2, 1f, WHITE
        );

        String[] parts = formatParts(m);
        float sNum = 0.072f;
        float sUnit = sNum * 0.5f;
        float gap = 0.08f;
        float wNum = this.tr.getWidth(parts[0]) * sNum;
        float wUnit = this.tr.getWidth(parts[1]) * sUnit;
        float tot = wNum + gap + wUnit;
        float maxW = Math.max(0.8f, totalW * 0.49f);
        if (tot > maxW) {
            float k = maxW / tot;
            sNum *= k;
            sUnit *= k;
            gap *= k;
            wNum *= k;
            tot = maxW;
        }
        float sx = tx - tot / 2f;
        this.drawText(
            matrices, queue, light, parts[0], sx, ay + 4f * sNum,
            0.065f, sNum, WHITE, false
        );
        this.drawText(
            matrices, queue, light, parts[1], sx + wNum + gap,
            ay - 3f * sNum + 7f * sUnit, 0.065f, sUnit, WHITE, false
        );
    }

    private void drawText(
        MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
        String s, float x, float yTop, float z, float scale, int color,
        boolean centered
    ) {
        if (s.isEmpty()) {
            return;
        }
        OrderedText odt = Text.literal(s).asOrderedText();
        float xOff = centered ? -this.tr.getWidth(odt) / 2f : 0f;
        matrices.push();
        matrices.translate(x, yTop, z);
        matrices.scale(scale, -scale, scale);
        queue.submitText(
            matrices, xOff, 0f, odt, false,
            TextRenderer.TextLayerType.POLYGON_OFFSET, light,
            ShadeColorHelper.shadeColor(matrices, color), 0, 0
        );
        matrices.pop();
    }
}
