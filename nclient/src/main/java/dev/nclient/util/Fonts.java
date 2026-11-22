package dev.nclient.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Custom font (Exo 2) helpers. */
public final class Fonts {
    public static final Style STYLE = Style.EMPTY.withFont(new StyleSpriteSource.Font(Identifier.of("nclient", "exo2")));
    private Fonts() {}

    public static Text t(String s) { return Text.literal(s).setStyle(STYLE); }
    public static int width(String s) { return MinecraftClient.getInstance().textRenderer.getWidth(t(s)); }
    public static int height() { return MinecraftClient.getInstance().textRenderer.fontHeight; }

    public static void draw(DrawContext c, String s, int x, int y, int color) {
        c.drawText(MinecraftClient.getInstance().textRenderer, t(s), x, y, color, false);
    }
    public static void drawShadow(DrawContext c, String s, int x, int y, int color) {
        c.drawText(MinecraftClient.getInstance().textRenderer, t(s), x, y, color, true);
    }
    public static void drawCentered(DrawContext c, String s, int cx, int y, int color) {
        draw(c, s, cx - width(s) / 2, y, color);
    }
    /** Draw text scaled by f with top-left at x,y. */
    public static void drawScaled(DrawContext c, String s, int x, int y, int color, float f) {
        var m = c.getMatrices();
        m.pushMatrix(); m.translate(x, y); m.scale(f, f);
        draw(c, s, 0, 0, color);
        m.popMatrix();
    }
}
