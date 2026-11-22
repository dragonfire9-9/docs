package dev.nclient.module.impl;

import dev.nclient.NClient;
import dev.nclient.module.*;
import dev.nclient.util.Colors;
import dev.nclient.util.Fonts;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import java.util.Comparator;
import java.util.List;
import static dev.nclient.module.impl.U.mc;

public final class RenderModules {
    private RenderModules() {}
    private static final long START = System.currentTimeMillis();
    private static Integer oldFov;

    public static class Esp extends Mod {
        public final Setting players = Setting.bool("Players", true), hostiles = Setting.bool("Hostiles", true), passives = Setting.bool("Passives", false), others = Setting.bool("Others", false);
        public Esp() { super(Category.RENDER, "ESP", "Outlines entities through walls (glow)"); with(players, hostiles, passives, others); }
    }

    public static void register(ModuleManager mm) {
        Category C = Category.RENDER;

        mm.add(new Esp());

        mm.add(new Mod(C, "Fullbright", "See perfectly in the dark")
            .tick(() -> mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false)))
            .off(() -> { if (mc.player != null) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION); }));

        Setting zmFov = Setting.num("FOV", 30, 5, 70, 1);
        mm.add(new Mod(C, "Zoom", "Optical zoom").with(zmFov)
            .on(() -> oldFov = mc.options.getFov().getValue())
            .tick(() -> mc.options.getFov().setValue(zmFov.i()))
            .off(() -> { if (oldFov != null) mc.options.getFov().setValue(oldFov); }));

        Setting chSize = Setting.num("Size", 6, 2, 16, 1), chGap = Setting.num("Gap", 3, 0, 10, 1);
        mm.add(new Mod(C, "Crosshair", "Custom animated crosshair").with(chSize, chGap).hud((c, w, h) -> {
            int cx = w / 2, cy = h / 2, s = chSize.i(), g = chGap.i(); int col = Colors.accent();
            c.fill(cx - g - s, cy, cx - g, cy + 1, col); c.fill(cx + g + 1, cy, cx + g + s + 1, cy + 1, col);
            c.fill(cx, cy - g - s, cx + 1, cy - g, col); c.fill(cx, cy + g + 1, cx + 1, cy + g + s + 1, col);
        }));

        mm.add(new Mod(C, "Watermark", "Shows the client logo and info on screen").hud((c, w, h) -> {
            String s = "N CLIENT | " + mc.getCurrentFps() + " fps | " + (mc.getNetworkHandler() != null && mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()) != null ? mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid()).getLatency() : 0) + " ms";
            int tw = Fonts.width(s);
            c.fill(6, 6, 14 + tw, 20, 0xA0101020);
            c.fillGradient(6, 6, 14 + tw, 8, Colors.accent(), Colors.accent2());
            Fonts.draw(c, s, 10, 9, Colors.TEXT);
        }));

        mm.add(new Mod(C, "ArrayList", "Lists enabled modules").hud((c, w, h) -> {
            List<Feature> on = NClient.modules().all().stream().filter(m -> m.enabled && !m.name.equals("ArrayList")).sorted(Comparator.comparingInt((Feature m) -> -Fonts.width(m.name))).toList();
            int y = 4, i = 0;
            for (Feature m : on) {
                int tw = Fonts.width(m.name);
                c.fill(w - tw - 10, y, w, y + 11, 0x90101020);
                c.fill(w - 2, y, w, y + 11, Colors.rainbow(0.5f, 0.75f, i * 0.06f));
                Fonts.draw(c, m.name, w - tw - 6, y + 1, Colors.rainbow(0.5f, 0.75f, i * 0.06f));
                y += 11; i++;
            }
        }));

        mm.add(new Mod(C, "Coordinates", "Shows your position and facing").hud((c, w, h) -> {
            String s = String.format("XYZ  %.1f / %.1f / %.1f   %s", mc.player.getX(), mc.player.getY(), mc.player.getZ(), mc.player.getHorizontalFacing().asString().toUpperCase());
            Fonts.drawShadow(c, s, 6, h - 14, Colors.TEXT);
            if (mc.world.getRegistryKey() == net.minecraft.world.World.OVERWORLD) Fonts.drawShadow(c, String.format("NETHER  %.1f / %.1f", mc.player.getX() / 8, mc.player.getZ() / 8), 6, h - 25, Colors.DIM);
        }));

        mm.add(new Mod(C, "SessionTimer", "Shows how long you have been playing").hud((c, w, h) -> {
            long s = (System.currentTimeMillis() - START) / 1000;
            Fonts.drawShadow(c, String.format("Session %02d:%02d:%02d", s / 3600, s / 60 % 60, s % 60), 6, 26, Colors.DIM);
        }));

        mm.add(new Mod(C, "Keystrokes", "On-screen WASD / mouse display").hud((c, w, h) -> {
            int x = 8, y = h / 2 - 30, s = 20;
            key(c, "W", x + s + 2, y, s, mc.options.forwardKey.isPressed());
            key(c, "A", x, y + s + 2, s, mc.options.leftKey.isPressed());
            key(c, "S", x + s + 2, y + s + 2, s, mc.options.backKey.isPressed());
            key(c, "D", x + 2 * (s + 2), y + s + 2, s, mc.options.rightKey.isPressed());
            key(c, "SPACE", x, y + 2 * (s + 2), s * 3 + 4, mc.options.jumpKey.isPressed());
        }));

        Setting rdSize = Setting.num("Range", 40, 10, 100, 5);
        mm.add(new Mod(C, "Radar", "Mini-map showing nearby entities").with(rdSize).hud((c, w, h) -> {
            int r = 44, cx = w - r - 8, cy = h - r - 30;
            c.fill(cx - r, cy - r, cx + r, cy + r, 0x90101020);
            c.fill(cx - r, cy, cx + r, cy + 1, 0x30FFFFFF); c.fill(cx, cy - r, cx + 1, cy + r, 0x30FFFFFF);
            c.fill(cx - 1, cy - 1, cx + 2, cy + 2, Colors.accent());
            double yaw = Math.toRadians(mc.player.getYaw()), cos = Math.cos(yaw), sin = Math.sin(yaw);
            for (Entity e : mc.world.getEntities()) {
                if (!(e instanceof LivingEntity) || e == mc.player) continue;
                double dx = e.getX() - mc.player.getX(), dz = e.getZ() - mc.player.getZ();
                double rx = dx * cos + dz * sin, rz = -dx * sin + dz * cos; // rotate so facing = up
                int px = (int) (rx / rdSize.d() * r), pz = (int) (rz / rdSize.d() * r);
                if (Math.abs(px) >= r - 1 || Math.abs(pz) >= r - 1) continue;
                int col = e instanceof PlayerEntity ? 0xFFFF5577 : e instanceof HostileEntity ? 0xFFFFAA33 : 0xFF55FF88;
                c.fill(cx + px - 1, cy + pz - 1, cx + px + 2, cy + pz + 2, col);
            }
        }));

        mm.add(new Mod(C, "ArmorHUD", "Shows your armor durability").hud((c, w, h) -> {
            int x = w / 2 + 10, y = h - 56;
            for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack st = mc.player.getEquippedStack(s);
                if (!st.isEmpty()) {
                    c.drawItem(st, x, y);
                    if (st.isDamageable()) { int pct = (int) (100f * (st.getMaxDamage() - st.getDamage()) / st.getMaxDamage()); Fonts.drawShadow(c, pct + "%", x + 18, y + 4, Colors.lerp(0xFFFF4444, 0xFF44FF88, pct / 100f)); }
                }
                y -= 18; if (y < h - 56 - 72) break;
            }
        }));

        mm.add(new Mod(C, "PotionHUD", "Shows active potion effects").hud((c, w, h) -> {
            int y = 40;
            for (StatusEffectInstance e : mc.player.getStatusEffects()) {
                int sec = e.getDuration() / 20;
                Fonts.drawShadow(c, e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1) + "  " + sec / 60 + ":" + String.format("%02d", sec % 60), 6, y, Colors.TEXT);
                y += 11;
            }
        }));
    }

    private static void key(DrawContext c, String l, int x, int y, int w, boolean on) {
        c.fill(x, y, x + w, y + 20, on ? Colors.alpha(Colors.accent(), 200) : 0xA0101020);
        Fonts.drawCentered(c, l, x + w / 2, y + 6, on ? 0xFF000000 : Colors.TEXT);
    }
}
