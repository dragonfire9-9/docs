package dev.nclient.module.impl;

import dev.nclient.module.*;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import static dev.nclient.module.impl.U.mc;

public final class CombatModules {
    private CombatModules() {}
    private static int timer;

    public static void register(ModuleManager mm) {
        Category C = Category.COMBAT;

        Setting kaRange = Setting.num("Range", 4.0, 2, 6, 0.1), kaSmooth = Setting.num("Smooth", 0.6, 0.05, 1, 0.05);
        Setting kaPl = Setting.bool("Players", true), kaHo = Setting.bool("Hostiles", true), kaPa = Setting.bool("Passives", false), kaRot = Setting.bool("Rotate", true);
        mm.add(new Mod(C, "KillAura", "Attacks nearby entities automatically").with(kaRange, kaSmooth, kaPl, kaHo, kaPa, kaRot).tick(() -> {
            LivingEntity t = U.nearest(kaRange.d(), kaPl.b(), kaHo.b(), kaPa.b());
            if (t == null) return;
            if (kaRot.b()) U.faceTowards(t, kaSmooth.f());
            if (mc.player.getAttackCooldownProgress(0.5f) >= 0.97f) U.attack(t);
        }));

        mm.add(new Mod(C, "TriggerBot", "Attacks whatever your crosshair is on").tick(() -> {
            if (mc.crosshairTarget != null && mc.crosshairTarget.getType() == HitResult.Type.ENTITY
                    && ((EntityHitResult) mc.crosshairTarget).getEntity() instanceof LivingEntity le && le.isAlive()
                    && mc.player.getAttackCooldownProgress(0.5f) >= 0.97f) U.attack(le);
        }));

        Setting aaRange = Setting.num("Range", 5.0, 2, 8, 0.1), aaSpeed = Setting.num("Speed", 0.25, 0.05, 1, 0.05), aaFov = Setting.num("FOV", 90, 10, 180, 5);
        mm.add(new Mod(C, "AimAssist", "Smoothly nudges your aim to targets").with(aaRange, aaSpeed, aaFov).tick(() -> {
            if (mc.currentScreen != null) return;
            LivingEntity t = U.nearest(aaRange.d(), true, true, false);
            if (t == null) return;
            double dx = t.getX() - mc.player.getX(), dz = t.getZ() - mc.player.getZ();
            float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90f);
            if (Math.abs(net.minecraft.util.math.MathHelper.wrapDegrees(yaw - mc.player.getYaw())) <= aaFov.d() / 2) U.faceTowards(t, aaSpeed.f());
        }));

        Setting acCps = Setting.num("CPS", 10, 1, 20, 1);
        mm.add(new Mod(C, "AutoClicker", "Holds attack to click rapidly").with(acCps).tick(() -> {
            if (mc.currentScreen != null || !mc.options.attackKey.isPressed()) return;
            if (++timer >= 20 / acCps.i()) { timer = 0;
                if (mc.crosshairTarget instanceof EntityHitResult r) U.attack(r.getEntity()); }
        }));

        Setting atHp = Setting.num("Health", 8, 1, 19, 1);
        mm.add(new Mod(C, "AutoTotem", "Keeps a totem in your offhand").with(atHp).tick(() -> {
            if (mc.currentScreen != null || mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;
            for (int i = 0; i < 36; i++) if (mc.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
                int slot = i < 9 ? 36 + i : i;
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, 40, SlotActionType.SWAP, mc.player);
                return;
            }
        }));

        mm.add(new Mod(C, "AutoArmor", "Equips armor from your inventory").tick(() -> {
            if (mc.currentScreen != null || ++timer % 5 != 0) return;
            for (int i = 9; i < 36; i++) {
                ItemStack s = mc.player.getInventory().getStack(i);
                var eq = s.get(DataComponentTypes.EQUIPPABLE);
                if (eq == null) continue;
                EquipmentSlot slot = eq.slot();
                if (slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR || !mc.player.getEquippedStack(slot).isEmpty()) continue;
                mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
                return;
            }
        }));

        mm.add(new Mod(C, "AutoWeapon", "Switches to your best weapon when attacking").tick(() -> {
            if (!mc.options.attackKey.isPressed() || mc.currentScreen != null) return;
            int best = -1; double bd = 0;
            for (int i = 0; i < 9; i++) {
                ItemStack s = mc.player.getInventory().getStack(i);
                double d = s.isIn(net.minecraft.registry.tag.ItemTags.SWORDS) ? 8 : s.isIn(net.minecraft.registry.tag.ItemTags.AXES) ? 7 : 0;
                if (d > bd) { bd = d; best = i; }
            }
            if (best >= 0) mc.player.getInventory().setSelectedSlot(best);
        }));

        Setting chRange = Setting.num("Range", 4.0, 2, 6, 0.1);
        mm.add(new Mod(C, "CritHelper", "Jumps to land critical hits").with(chRange).tick(() -> {
            LivingEntity t = U.nearest(chRange.d(), true, true, false);
            if (t != null && mc.player.isOnGround() && mc.player.getAttackCooldownProgress(0.5f) > 0.9f && mc.options.attackKey.isPressed()) mc.player.jump();
        }));

        Setting sbDist = Setting.num("Distance", 3.0, 1, 5, 0.1);
        mm.add(new Mod(C, "Strafe Aura", "Circle-strafes around the closest target").with(sbDist).tick(() -> {
            LivingEntity t = U.nearest(6, true, true, false);
            if (t == null) return;
            double a = Math.atan2(mc.player.getZ() - t.getZ(), mc.player.getX() - t.getX()) + 0.35;
            double tx = t.getX() + Math.cos(a) * sbDist.d(), tz = t.getZ() + Math.sin(a) * sbDist.d();
            mc.player.setVelocity((tx - mc.player.getX()) * 0.35, mc.player.getVelocity().y, (tz - mc.player.getZ()) * 0.35);
        }));
    }
}
