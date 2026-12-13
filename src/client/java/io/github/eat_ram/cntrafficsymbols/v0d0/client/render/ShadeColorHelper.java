package io.github.eat_ram.cntrafficsymbols.v0d0.client.render;

import net.minecraft.client.util.math.MatrixStack;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

public abstract class ShadeColorHelper {
    public static int shadeColor(@NotNull MatrixStack matrices, int argb) {
        Vector3f n =
        matrices.peek().transformNormal(0f, 0f, 1f, new Vector3f());
        float d0 =
        Math.max(0f, n.x * 0.16169f + n.y * 0.80845f - n.z * 0.56592f);
        float d1 =
        Math.max(0f, -n.x * 0.16169f + n.y * 0.80845f + n.z * 0.56592f);
        float k = Math.min(1f, (d0 + d1) * .6f + .4f);
        int r = Math.round(((argb >>> 16) & 0xFF) * k);
        int g = Math.round(((argb >>> 8) & 0xFF) * k);
        int b = Math.round((argb & 0xFF) * k);
        return (argb & 0xFF000000) | (r << 16) | (g << 8) | b;
    }

    @Contract(value = "-> fail", pure = true)
    private ShadeColorHelper() {
        throw new UnsupportedOperationException("Utility class");
    }
}
