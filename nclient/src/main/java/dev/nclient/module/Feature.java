package dev.nclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.util.ArrayList;
import java.util.List;

public abstract class Feature {
    protected static final MinecraftClient mc = MinecraftClient.getInstance();
    public final String name, description; public final Category category;
    public boolean enabled; public int key = -1; public boolean expanded;
    public final List<Setting> settings = new ArrayList<>();

    protected Feature(String name, Category category, String description) { this.name = name; this.category = category; this.description = description; }

    public Setting add(Setting s) { settings.add(s); return s; }
    public void toggle() { setEnabled(!enabled); }
    public void setEnabled(boolean on) {
        if (on == enabled) return;
        enabled = on;
        try { if (on) onEnable(); else onDisable(); } catch (Throwable t) { t.printStackTrace(); }
    }
    protected boolean ready() { return mc.player != null && mc.world != null; }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}
    /** HUD hook, called every frame while enabled. */
    public void onHud(DrawContext ctx, int w, int h) {}
    public boolean isHud() { return false; }
}
