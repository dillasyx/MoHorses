package one.syx.mohorses.client.renderer;

import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

/// Colour helpers (packed ARGB) that newer versions of Minecraft have built in
public final class Colors {
    public static int alpha(float alpha) {
        return Mth.clamp(Math.round(alpha * 255.0F), 0, 255);
    }

    /// White with the given opacity
    public static int white(float alpha) {
        return color(alpha, 0xFFFFFF);
    }

    /// The colour (rgb) with the given opacity
    public static int color(float alpha, int rgb) {
        return alpha(alpha) << 24 | rgb & 0xFFFFFF;
    }

    public static int opaque(int color) {
        return FastColor.ARGB32.opaque(color);
    }

    public static int multiplyAlpha(int color, float factor) {
        return color(FastColor.ARGB32.alpha(color) / 255.0F * factor, color);
    }

    /// From the first colour (at 0) to the second (at 1)
    public static int lerp(float delta, int from, int to) {
        return FastColor.ARGB32.lerp(delta, from, to);
    }

    private Colors() {}
}
