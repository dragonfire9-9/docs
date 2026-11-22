package dev.nclient.util;

import java.awt.Color;

public final class Colors {
    private Colors() {}
    public static final int BG = 0xE60B0B14, PANEL = 0xF0131322, PANEL2 = 0xF01B1B2F, TEXT = 0xFFE8E8FF, DIM = 0xFF8888AA;
    public static int accent() { return rainbow(0.50f, 0.75f, 0f); }
    public static int accent2() { return rainbow(0.50f, 0.75f, 0.35f); }
    /** Animated cyan -> violet -> pink gradient. */
    public static int rainbow(float base, float range, float offset) {
        float t = ((System.currentTimeMillis() % 6000L) / 6000f + offset) % 1f;
        float h = base + (float) Math.sin(t * Math.PI * 2) * 0.12f + 0.12f; // cyan(0.5) .. violet(0.75)
        return 0xFF000000 | (Color.HSBtoRGB(h, 0.75f, 1f) & 0xFFFFFF);
    }
    public static int alpha(int c, int a) { return (c & 0xFFFFFF) | (a << 24); }
    public static int lerp(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | r << 16 | g << 8 | bl;
    }
}
