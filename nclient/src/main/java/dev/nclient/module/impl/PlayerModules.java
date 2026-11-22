package dev.nclient.module.impl;

import dev.nclient.module.*;
import dev.nclient.mixin.MinecraftClientAccessor;
import dev.nclient.mixin.InteractionManagerAccessor;
import net.minecraft.block.BlockState;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import static dev.nclient.module.impl.U.mc;

public final class PlayerModules {
    private PlayerModules() {}
    private static int t;

    public static void register(ModuleManager mm) {
        Category C = Category.PLAYER;

        Setting aeHunger = Setting.num("Hunger", 14, 1, 19, 1);
        mm.add(new Mod(C, "AutoEat", "Eats food when you get hungry").with(aeHunger)
            .tick(() -> {
                if (mc.player.getHungerManager().getFoodLevel() > aeHunger.i()) { return; }
                for (int i = 0; i < 9; i++) {
                    ItemStack s = mc.player.getInventory().getStack(i);
                    if (s.contains(DataComponentTypes.FOOD)) { mc.player.getInventory().setSelectedSlot(i); mc.options.useKey.setPressed(true); return; }
                }
            }).off(() -> { if (mc.options != null) mc.options.useKey.setPressed(false); }));

        mm.add(new Mod(C, "FastPlace", "Removes the block placement delay")
            .tick(() -> ((MinecraftClientAccessor) mc).nclient$setItemUseCooldown(0)));

        mm.add(new Mod(C, "FastBreak", "Removes the block breaking delay")
            .tick(() -> ((InteractionManagerAccessor) mc.interactionManager).nclient$setBreakCooldown(0)));

        mm.add(new Mod(C, "AutoRespawn", "Respawns instantly when you die").tick(() -> {
            if (mc.currentScreen instanceof DeathScreen) { mc.player.requestRespawn(); mc.setScreen(null); }
        }));

        mm.add(new Mod(C, "AutoTool", "Selects the best tool for the block you mine").tick(() -> {
            if (!mc.options.attackKey.isPressed() || !(mc.crosshairTarget instanceof BlockHitResult br)) return;
            BlockState st = mc.world.getBlockState(br.getBlockPos());
            float best = 1f; int slot = -1;
            for (int i = 0; i < 9; i++) { float sp = mc.player.getInventory().getStack(i).getMiningSpeedMultiplier(st); if (sp > best) { best = sp; slot = i; } }
            if (slot >= 0) mc.player.getInventory().setSelectedSlot(slot);
        }));

        Setting csDelay = Setting.num("Delay (ticks)", 2, 0, 10, 1);
        mm.add(new Mod(C, "ChestStealer", "Quickly takes all items from chests").with(csDelay).tick(() -> {
            if (!(mc.currentScreen instanceof GenericContainerScreen gcs)) return;
            if (++t < csDelay.i()) return; t = 0;
            var h = gcs.getScreenHandler();
            for (int i = 0; i < h.getRows() * 9; i++) if (!h.getSlot(i).getStack().isEmpty()) { mc.interactionManager.clickSlot(h.syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player); return; }
        }));

        mm.add(new Mod(C, "Scaffold", "Places blocks under your feet").tick(() -> {
            BlockPos below = mc.player.getBlockPos().down();
            if (!mc.world.getBlockState(below).isReplaceable()) return;
            int slot = -1;
            for (int i = 0; i < 9; i++) if (mc.player.getInventory().getStack(i).getItem() instanceof net.minecraft.item.BlockItem) { slot = i; break; }
            if (slot < 0) return;
            for (Direction d : Direction.values()) {
                BlockPos nb = below.offset(d);
                if (d == Direction.UP || mc.world.getBlockState(nb).isReplaceable()) continue;
                mc.player.getInventory().setSelectedSlot(slot);
                Vec3d hit = Vec3d.ofCenter(nb).add(Vec3d.of(d.getOpposite().getVector()).multiply(0.5));
                mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, new BlockHitResult(hit, d.getOpposite(), nb, false));
                mc.player.swingHand(Hand.MAIN_HAND);
                return;
            }
        }));

        mm.add(new Mod(C, "AntiAFK", "Moves periodically so you are not kicked").tick(() -> {
            if (mc.player.age % 400 == 0) mc.player.jump();
            if (mc.player.age % 200 == 0) mc.player.setYaw(mc.player.getYaw() + 45);
        }));

        mm.add(new Mod(C, "Derp", "Spins your head wildly for everyone else").tick(() -> mc.player.setYaw(mc.player.getYaw() + 37)));
    }
}
