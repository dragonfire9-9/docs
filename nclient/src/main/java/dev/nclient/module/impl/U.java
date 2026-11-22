package dev.nclient.module.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Shared helpers. */
public final class U {
    public static final MinecraftClient mc = MinecraftClient.getInstance();
    private U() {}

    public static LivingEntity nearest(double range, boolean players, boolean hostiles, boolean passives) {
        LivingEntity best = null; double bd = range * range;
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity le) || e == mc.player || !le.isAlive() || le.getHealth() <= 0) continue;
            boolean ok = (e instanceof PlayerEntity && players) || (e instanceof HostileEntity && hostiles) || (e instanceof PassiveEntity && passives);
            if (!ok) continue;
            double d = mc.player.squaredDistanceTo(e);
            if (d < bd) { bd = d; best = le; }
        }
        return best;
    }

    public static void faceTowards(Entity e, float smooth) {
        Vec3d from = mc.player.getEyePos(), to = e.getEyePos().subtract(0, e.getHeight() * 0.25, 0);
        double dx = to.x - from.x, dy = to.y - from.y, dz = to.z - from.z;
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90f);
        float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
        float dyaw = MathHelper.wrapDegrees(yaw - mc.player.getYaw()), dp = pitch - mc.player.getPitch();
        mc.player.setYaw(mc.player.getYaw() + dyaw * smooth);
        mc.player.setPitch(MathHelper.clamp(mc.player.getPitch() + dp * smooth, -90, 90));
    }

    public static void attack(Entity e) {
        mc.interactionManager.attackEntity(mc.player, e);
        mc.player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
    }
    public static boolean moving() { var i = mc.player.input; return mc.options.forwardKey.isPressed() || mc.options.backKey.isPressed() || mc.options.leftKey.isPressed() || mc.options.rightKey.isPressed(); }
    public static void setSpeed(double speed) {
        float yaw = mc.player.getYaw();
        double f = (mc.options.forwardKey.isPressed() ? 1 : 0) - (mc.options.backKey.isPressed() ? 1 : 0);
        double s = (mc.options.leftKey.isPressed() ? 1 : 0) - (mc.options.rightKey.isPressed() ? 1 : 0);
        if (f == 0 && s == 0) return;
        double len = Math.sqrt(f * f + s * s); f /= len; s /= len;
        double r = Math.toRadians(yaw);
        double vx = (-Math.sin(r) * f + Math.cos(r) * s) * speed, vz = (Math.cos(r) * f + Math.sin(r) * s) * speed;
        mc.player.setVelocity(vx, mc.player.getVelocity().y, vz);
    }
}
