package dev.nclient.module.impl;

import dev.nclient.NClient;
import dev.nclient.module.*;
import net.minecraft.text.Text;
import static dev.nclient.module.impl.U.mc;

public final class MiscModules {
    private MiscModules() {}
    private static int t;

    public static void register(ModuleManager mm) {
        Category C = Category.MISC;

        mm.add(new Mod(C, "Panic", "Instantly disables every module").on(() -> {
            for (Feature m : NClient.modules().all()) if (m.name != "Panic") m.setEnabled(false);
            NClient.modules().byName("Panic").setEnabled(false);
        }));

        Setting spDelay = Setting.num("Delay (s)", 10, 2, 60, 1);
        mm.add(new Mod(C, "Spammer", "Sends a chat message periodically (edit text in code)").with(spDelay).tick(() -> {
            if (++t >= spDelay.i() * 20) { t = 0; mc.player.networkHandler.sendChatMessage("N Client on top!"); }
        }));

        Setting alHp = Setting.num("Health", 6, 1, 19, 1);
        mm.add(new Mod(C, "AutoLog", "Disconnects when your health is low").with(alHp).tick(() -> {
            if (mc.player.getHealth() <= alHp.i() && mc.getNetworkHandler() != null)
                mc.getNetworkHandler().getConnection().disconnect(Text.literal("[N Client] AutoLog: health was " + mc.player.getHealth()));
        }));

        mm.add(new Mod(C, "Twerk", "Rapidly sneaks and unsneaks").tick(() -> mc.options.sneakKey.setPressed(mc.player.age % 4 < 2))
            .off(() -> { if (mc.options != null) mc.options.sneakKey.setPressed(false); }));

        mm.add(new Mod(C, "AutoJump", "Jumps constantly").tick(() -> { if (mc.player.isOnGround()) mc.player.jump(); }));

        mm.add(new Mod(C, "SneakLock", "Holds sneak for you")
            .tick(() -> mc.options.sneakKey.setPressed(true)).off(() -> { if (mc.options != null) mc.options.sneakKey.setPressed(false); }));

        mm.add(new Mod(C, "Headbang", "Nods your head up and down").tick(() -> mc.player.setPitch((float) Math.sin(mc.player.age * 0.6) * 40f)));

        mm.add(new Mod(C, "AutoSwim", "Swims up automatically in water").tick(() -> { if (mc.player.isTouchingWater() && !mc.player.isSneaking()) mc.options.jumpKey.setPressed(true); })
            .off(() -> { if (mc.options != null) mc.options.jumpKey.setPressed(false); }));
    }
}
