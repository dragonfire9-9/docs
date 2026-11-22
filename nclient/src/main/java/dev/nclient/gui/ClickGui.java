package dev.nclient.gui;

import dev.nclient.Config;
import dev.nclient.NClient;
import dev.nclient.module.*;
import dev.nclient.util.*;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;

public class ClickGui extends Screen {
    private static Category tab = Category.COMBAT;
    private static double scroll;
    private static final int W = 560, H = 340, SIDE = 120, ROW = 26, SROW = 18;

    private Feature binding;
    private Setting dragging; private int dragX, dragW;
    private int ox, oy; private float sc = 1f;
    private double mapX(double x) { return (x - width / 2.0) / sc + width / 2.0; }
    private double mapY(double y) { return (y - height / 2.0) / sc + height / 2.0; }
    private int sx(double x) { return (int) Math.round(width / 2.0 + (x - width / 2.0) * sc); }
    private int sy(double y) { return (int) Math.round(height / 2.0 + (y - height / 2.0) * sc); }
    private long opened = System.currentTimeMillis();

    private record Row(Feature m, Setting s, int y, int h) {}
    private final List<Row> rows = new ArrayList<>();

    public ClickGui() { super(Text.literal("N Client")); }
    @Override public boolean shouldPause() { return false; }
    @Override public void close() { Config.save(); super.close(); }

    private void layout() {
        rows.clear();
        int y = 0;
        for (Feature m : NClient.modules().in(tab)) {
            rows.add(new Row(m, null, y, ROW)); y += ROW + 3;
            if (m.expanded) for (Setting s : m.settings) { rows.add(new Row(m, s, y, SROW)); y += SROW; }
            if (m.expanded) y += 4;
        }
    }
    private int contentH() { return H - 50; }
    private int totalH() { layout(); if (rows.isEmpty()) return 0; Row r = rows.get(rows.size() - 1); return r.y + r.h; }

    @Override public void render(DrawContext c, int rawMx, int rawMy, float dt) {
        sc = Math.min(1f, Math.min((width - 12f) / W, (height - 12f) / H));
        int mx = (int) mapX(rawMx), my = (int) mapY(rawMy);
        var mat = c.getMatrices(); mat.pushMatrix(); mat.translate(width / 2f, height / 2f); mat.scale(sc, sc); mat.translate(-width / 2f, -height / 2f);
        renderInner(c, mx, my);
        mat.popMatrix();
    }

    private void renderInner(DrawContext c, int mx, int my) {
        float open = Math.min(1f, (System.currentTimeMillis() - opened) / 180f);
        c.fill((int) mapX(0) - 4, (int) mapY(0) - 4, (int) mapX(width) + 4, (int) mapY(height) + 4, Colors.alpha(0x05050C, (int) (150 * open)));
        ox = (width - W) / 2; oy = (height - H) / 2 + (int) ((1 - open) * 12);
        // window
        c.fill(ox - 1, oy - 1, ox + W + 1, oy + H + 1, Colors.alpha(Colors.accent(), 120));
        c.fill(ox, oy, ox + W, oy + H, Colors.BG);
        c.fill(ox, oy, ox + SIDE, oy + H, Colors.PANEL);
        c.fillGradient(ox, oy, ox + W, oy + 2, Colors.accent(), Colors.accent2());
        // sidebar: logo + tabs
        LogoRenderer.draw(c, ox + 18, oy + 14, 26, 1f);
        Fonts.drawScaled(c, "CLIENT", ox + 56, oy + 20, Colors.TEXT, 1.2f);
        Fonts.draw(c, "v" + NClient.VERSION, ox + 56, oy + 34, Colors.DIM);
        int ty = oy + 56;
        for (Category cat : Category.values()) {
            boolean sel = cat == tab; boolean hov = mx >= ox + 8 && mx < ox + SIDE - 8 && my >= ty && my < ty + 28;
            if (sel) { c.fill(ox + 8, ty, ox + SIDE - 8, ty + 28, Colors.PANEL2); c.fill(ox + 8, ty, ox + 11, ty + 28, Colors.accent()); }
            else if (hov) c.fill(ox + 8, ty, ox + SIDE - 8, ty + 28, 0x30FFFFFF);
            long on = NClient.modules().in(cat).stream().filter(m -> m.enabled).count();
            Fonts.draw(c, cat.label, ox + 20, ty + 10, sel ? Colors.TEXT : Colors.DIM);
            if (on > 0) Fonts.draw(c, String.valueOf(on), ox + SIDE - 24, ty + 10, Colors.accent());
            ty += 32;
        }
        Fonts.draw(c, "RSHIFT: close", ox + 14, oy + H - 16, Colors.DIM);
        // header
        int cx = ox + SIDE + 14, cw = W - SIDE - 28;
        Fonts.drawScaled(c, tab.label, cx, oy + 12, Colors.TEXT, 1.5f);
        Fonts.draw(c, binding != null ? "Press a key to bind " + binding.name + " (ESC = clear)" : "L-click: toggle  R-click: settings  M-click: bind", cx, oy + 32, binding != null ? Colors.accent() : Colors.DIM);
        // content
        layout();
        double max = Math.max(0, totalH() - contentH());
        scroll = Math.max(0, Math.min(max, scroll));
        int top = oy + 48;
        c.enableScissor(cx - 2, top, cx + cw + 2, top + contentH());
        for (Row r : rows) {
            int y = top + r.y - (int) scroll;
            if (y + r.h < top || y > top + contentH()) continue;
            if (r.s == null) drawModule(c, r.m, cx, y, cw, mx, my);
            else drawSetting(c, r.s, cx + 10, y, cw - 10);
        }
        c.disableScissor();
        if (max > 0) {
            int sh = (int) (contentH() * contentH() / (double) totalH());
            int sy = top + (int) ((contentH() - sh) * (scroll / max));
            c.fill(ox + W - 6, sy, ox + W - 3, sy + sh, Colors.alpha(Colors.accent(), 180));
        }
    }

    private void drawModule(DrawContext c, Feature m, int x, int y, int w, int mx, int my) {
        boolean hov = mx >= x && mx < x + w && my >= y && my < y + ROW && my >= oy + 48;
        c.fill(x, y, x + w, y + ROW, hov ? Colors.PANEL2 : Colors.PANEL);
        if (m.enabled) c.fillGradient(x, y, x + 3, y + ROW, Colors.accent(), Colors.accent2());
        Fonts.draw(c, m.name, x + 10, y + 5, m.enabled ? Colors.TEXT : 0xFFB8B8D0);
        Fonts.draw(c, m.description, x + 10, y + 15, Colors.DIM);
        String bind = binding == m ? "..." : (m.key > 0 ? "[" + keyName(m.key) + "]" : "");
        Fonts.draw(c, bind, x + w - 70 - Fonts.width(bind), y + 9, Colors.DIM);
        if (!m.settings.isEmpty()) Fonts.draw(c, m.expanded ? "-" : "+", x + w - 56, y + 9, Colors.DIM);
        // switch
        int sx = x + w - 38, sy = y + 7;
        c.fill(sx, sy, sx + 28, sy + 12, m.enabled ? Colors.alpha(Colors.accent(), 200) : 0xFF2A2A40);
        int kx = m.enabled ? sx + 16 : sx + 2;
        c.fill(kx, sy + 2, kx + 10, sy + 10, 0xFFFFFFFF);
    }

    private void drawSetting(DrawContext c, Setting s, int x, int y, int w) {
        c.fill(x, y, x + w, y + SROW, 0xF0101020);
        Fonts.draw(c, s.name, x + 8, y + 5, Colors.DIM);
        if (s.bool) {
            c.fill(x + w - 30, y + 4, x + w - 12, y + 14, s.b() ? Colors.alpha(Colors.accent(), 220) : 0xFF2A2A40);
            int kx = s.b() ? x + w - 22 : x + w - 29; c.fill(kx, y + 5, kx + 8, y + 13, 0xFFFFFFFF);
        } else {
            int sw = 140, sx = x + w - sw - 50;
            c.fill(sx, y + 8, sx + sw, y + 10, 0xFF2A2A40);
            int fw = (int) (sw * (s.d() - s.min) / (s.max - s.min));
            c.fillGradient(sx, y + 8, sx + fw, y + 10, Colors.accent(), Colors.accent2());
            c.fill(sx + fw - 2, y + 5, sx + fw + 2, y + 13, 0xFFFFFFFF);
            String v = s.step >= 1 ? String.valueOf(s.i()) : String.format("%.2f", s.d());
            Fonts.draw(c, v, sx + sw + 8, y + 5, Colors.TEXT);
        }
    }

    private static String keyName(int k) {
        String n = GLFW.glfwGetKeyName(k, 0);
        if (n != null) return n.toUpperCase();
        return switch (k) { case GLFW.GLFW_KEY_RIGHT_SHIFT -> "RSHIFT"; case GLFW.GLFW_KEY_LEFT_SHIFT -> "LSHIFT"; case GLFW.GLFW_KEY_RIGHT_CONTROL -> "RCTRL";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "LCTRL"; case GLFW.GLFW_KEY_LEFT_ALT -> "LALT"; case GLFW.GLFW_KEY_SPACE -> "SPACE"; case GLFW.GLFW_KEY_TAB -> "TAB";
            default -> k >= GLFW.GLFW_KEY_F1 && k <= GLFW.GLFW_KEY_F12 ? "F" + (k - GLFW.GLFW_KEY_F1 + 1) : "K" + k; };
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        double mx = mapX(click.x()), my = mapY(click.y()); int b = click.button();
        // tabs
        int ty = oy + 56;
        for (Category cat : Category.values()) {
            if (mx >= ox + 8 && mx < ox + SIDE - 8 && my >= ty && my < ty + 28) { tab = cat; scroll = 0; return true; }
            ty += 32;
        }
        int cx = ox + SIDE + 14, cw = W - SIDE - 28, top = oy + 48;
        if (my < top || my > top + contentH()) return super.mouseClicked(click, doubled);
        layout();
        for (Row r : rows) {
            int y = top + r.y - (int) scroll;
            if (my < y || my >= y + r.h) continue;
            if (r.s == null) {
                if (mx < cx || mx > cx + cw) continue;
                if (b == 0) r.m.toggle(); else if (b == 1 && !r.m.settings.isEmpty()) r.m.expanded = !r.m.expanded; else if (b == 2) binding = r.m;
                return true;
            } else {
                int x = cx + 10, w = cw - 10;
                if (r.s.bool) { if (mx >= x + w - 34 && mx <= x + w - 8) { r.s.value = r.s.b() ? 0 : 1; return true; } }
                else { int sw = 140, sx = x + w - sw - 50; if (mx >= sx - 4 && mx <= sx + sw + 4) { dragging = r.s; dragX = sx; dragW = sw; setFromMouse(mx); return true; } }
            }
        }
        return super.mouseClicked(click, doubled);
    }
    private void setFromMouse(double mx) { if (dragging != null) dragging.set(dragging.min + (dragging.max - dragging.min) * Math.max(0, Math.min(1, (mx - dragX) / dragW))); }
    @Override public boolean mouseDragged(Click click, double dx, double dy) { if (dragging != null) { setFromMouse(mapX(click.x())); return true; } return super.mouseDragged(click, dx, dy); }
    @Override public boolean mouseReleased(Click click) { dragging = null; return super.mouseReleased(click); }
    @Override public boolean mouseScrolled(double mx, double my, double h, double v) { scroll -= v * 24; return true; }

    @Override public boolean keyPressed(KeyInput input) {
        int k = input.key();
        if (binding != null) { binding.key = k == GLFW.GLFW_KEY_ESCAPE ? -1 : k; binding = null; return true; }
        if (k == NClient.GUI_KEY) { close(); return true; }
        return super.keyPressed(input);
    }
}
