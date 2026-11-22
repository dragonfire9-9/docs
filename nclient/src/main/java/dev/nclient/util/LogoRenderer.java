package dev.nclient.util;

import net.minecraft.client.gui.DrawContext;

/** Procedural stylised, slanted "N" logo with animated gradient + glow. */
public final class LogoRenderer {
    private LogoRenderer() {}

    /** Draws the N with its top-left at x,y, height h. */
    public static void draw(DrawContext c, int x, int y, int h, float alpha) {
        int bar = Math.max(3, h / 6);            // stem width
        int w = (int) (h * 0.85f);               // body width
        float slant = 0.18f;                      // italic shear
        int a = (int) (alpha * 255);
        // glow layers
        for (int g = 6; g >= 1; g--) {
            int ga = (int) (a * 0.02f * (7 - g));
            drawShape(c, x, y, h, w, bar, slant, g, Colors.alpha(Colors.accent2(), Math.max(1, ga)), true);
        }
        drawShape(c, x, y, h, w, bar, slant, 0, 0, false);
    }

    private static void drawShape(DrawContext c, int x, int y, int h, int w, int bar, float slant, int grow, int flat, boolean glow) {
        for (int row = 0; row < h; row++) {
            float p = row / (float) h;
            int off = (int) ((1 - p) * h * slant);
            int col = glow ? flat : Colors.lerp(Colors.accent(), Colors.accent2(), p);
            int rx = x + off;
            // left stem, right stem
            c.fill(rx - grow, y + row - (glow ? 1 : 0), rx + bar + grow, y + row + 1 + (glow ? 1 : 0), col);
            c.fill(rx + w - bar - grow, y + row - (glow ? 1 : 0), rx + w + grow, y + row + 1 + (glow ? 1 : 0), col);
            // diagonal (top-left to bottom-right)
            int dx = rx + bar + (int) (p * (w - bar * 2));
            c.fill(dx - grow, y + row - (glow ? 1 : 0), dx + bar + grow, y + row + 1 + (glow ? 1 : 0), col);
        }
    }
}
