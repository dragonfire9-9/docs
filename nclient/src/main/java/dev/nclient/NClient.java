package dev.nclient;

import dev.nclient.gui.ClickGui;
import dev.nclient.module.*;
import dev.nclient.module.impl.RenderModules;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.lwjgl.glfw.GLFW;

public class NClient implements ClientModInitializer {
    public static final String VERSION = "1.0.0";
    public static final int GUI_KEY = GLFW.GLFW_KEY_RIGHT_SHIFT;
    private static ModuleManager modules;
    private static final boolean[] down = new boolean[512];
    private static boolean started;

    public static ModuleManager modules() { if (modules == null) modules = new ModuleManager(); return modules; }

    @Override public void onInitializeClient() {
        modules();
        Config.load();
        ClientTickEvents.END_CLIENT_TICK.register(NClient::tick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> Config.save());
        HudRenderCallback.EVENT.register((ctx, tc) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden) return;
            int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
            for (Feature m : modules().all()) if (m.enabled) m.onHud(ctx, w, h);
        });
    }

    private static void tick(MinecraftClient mc) {
        if (!started) { started = true; for (Feature m : modules().all()) if (m.enabled) { m.enabled = false; m.setEnabled(true); } }
        if (mc.getWindow() == null) return;
        long win = mc.getWindow().getHandle();
        boolean typing = mc.currentScreen != null;
        // ClickGUI key
        pollKey(win, GUI_KEY, () -> { if (mc.currentScreen == null || mc.currentScreen instanceof net.minecraft.client.gui.screen.TitleScreen) mc.setScreen(new ClickGui()); });
        if (!typing) for (Feature m : modules().all()) if (m.key > 0) pollKey(win, m.key, m::toggle);
        if (mc.player != null && mc.world != null) modules().tick();
    }

    private static void pollKey(long win, int key, Runnable r) {
        if (key < 0 || key >= down.length) return;
        boolean p = InputUtil.isKeyPressed(MinecraftClient.getInstance().getWindow(), key);
        if (p && !down[key]) r.run();
        down[key] = p;
    }

    // ---- ESP hooks used by EntityMixin ----
    public static boolean espActive() { RenderModules.Esp e = modules().get(RenderModules.Esp.class); return e != null && e.enabled; }
    public static boolean espTarget(LivingEntity le) {
        RenderModules.Esp e = modules().get(RenderModules.Esp.class);
        if (le == MinecraftClient.getInstance().player) return false;
        if (le instanceof PlayerEntity) return e.players.b();
        if (le instanceof HostileEntity) return e.hostiles.b();
        if (le instanceof PassiveEntity) return e.passives.b();
        return e.others.b();
    }
}
