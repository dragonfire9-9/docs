package dev.nclient.module.impl;

import dev.nclient.module.*;
import net.minecraft.client.gui.DrawContext;

/** Lambda-friendly module. */
public class Mod extends Feature {
    public interface Hud { void draw(DrawContext c, int w, int h); }
    private Runnable tick = () -> {}, on = () -> {}, off = () -> {};
    private Hud hud;

    public Mod(Category c, String name, String desc) { super(name, c, desc); }
    public Mod tick(Runnable r) { tick = r; return this; }
    public Mod on(Runnable r) { on = r; return this; }
    public Mod off(Runnable r) { off = r; return this; }
    public Mod hud(Hud h) { hud = h; return this; }
    public Mod with(Setting... s) { for (Setting x : s) add(x); return this; }
    public Mod key(int k) { key = k; return this; }
    @Override public void onTick() { if (ready()) tick.run(); }
    @Override public void onEnable() { on.run(); }
    @Override public void onDisable() { off.run(); }
    @Override public void onHud(DrawContext c, int w, int h) { if (hud != null) hud.draw(c, w, h); }
    @Override public boolean isHud() { return hud != null; }
}
