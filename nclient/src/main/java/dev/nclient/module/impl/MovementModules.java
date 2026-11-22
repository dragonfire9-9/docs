package dev.nclient.module.impl;

import dev.nclient.module.*;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.Vec3d;
import static dev.nclient.module.impl.U.mc;

public final class MovementModules {
    private MovementModules() {}

    public static void register(ModuleManager mm) {
        Category C = Category.MOVEMENT;

        mm.add(new Mod(C, "Sprint", "Always sprint while moving").tick(() -> {
            if (mc.options.forwardKey.isPressed() && !mc.player.horizontalCollision && !mc.player.isSneaking()) mc.player.setSprinting(true);
        }));

        Setting flSpeed = Setting.num("Speed", 1.0, 0.1, 5, 0.1);
        mm.add(new Mod(C, "Flight", "Creative-style flight").with(flSpeed)
            .tick(() -> { var a = mc.player.getAbilities(); a.allowFlying = true; a.flying = true; a.setFlySpeed(0.05f * flSpeed.f()); })
            .off(() -> { if (mc.player != null) { var a = mc.player.getAbilities(); a.setFlySpeed(0.05f); if (!mc.player.isCreative() && !mc.player.isSpectator()) { a.allowFlying = false; a.flying = false; } } }));

        Setting spVal = Setting.num("Speed", 0.28, 0.1, 1.2, 0.02);
        mm.add(new Mod(C, "Speed", "Moves faster on the ground").with(spVal).tick(() -> { if (mc.player.isOnGround()) U.setSpeed(spVal.d()); }));

        Setting bhVal = Setting.num("Speed", 0.3, 0.1, 1, 0.02);
        mm.add(new Mod(C, "BunnyHop", "Hops and accelerates continuously").with(bhVal).tick(() -> {
            if (U.moving()) { if (mc.player.isOnGround()) mc.player.jump(); U.setSpeed(bhVal.d()); }
        }));

        Setting stH = Setting.num("Height", 1.5, 0.6, 5, 0.1);
        mm.add(new Mod(C, "Step", "Walk up blocks without jumping").with(stH)
            .tick(() -> mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT).setBaseValue(stH.d()))
            .off(() -> { if (mc.player != null) mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT).setBaseValue(0.6); }));

        Setting hjVal = Setting.num("Power", 0.8, 0.42, 2, 0.02);
        mm.add(new Mod(C, "HighJump", "Jump much higher").with(hjVal).tick(() -> {
            if (mc.options.jumpKey.isPressed() && mc.player.isOnGround()) mc.player.setVelocity(mc.player.getVelocity().x, hjVal.d(), mc.player.getVelocity().z);
        }));

        mm.add(new Mod(C, "Jesus", "Walk on water and lava").tick(() -> {
            if (mc.player.isSneaking()) return;
            if (mc.player.isTouchingWater() || mc.player.isInLava()) { Vec3d v = mc.player.getVelocity(); mc.player.setVelocity(v.x, 0.12, v.z); }
        }));

        mm.add(new Mod(C, "NoFall", "Prevents fall damage").tick(() -> {
            if (mc.player.fallDistance > 2.5f && !mc.player.isGliding()) mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true, mc.player.horizontalCollision));
        }));

        Setting spiV = Setting.num("Speed", 0.2, 0.05, 0.6, 0.05);
        mm.add(new Mod(C, "Spider", "Climb walls like a spider").with(spiV).tick(() -> {
            if (mc.player.horizontalCollision) { Vec3d v = mc.player.getVelocity(); mc.player.setVelocity(v.x, spiV.d(), v.z); }
        }));

        Setting glV = Setting.num("Fall speed", 0.08, 0.01, 0.3, 0.01);
        mm.add(new Mod(C, "Glide", "Fall slowly").with(glV).tick(() -> {
            Vec3d v = mc.player.getVelocity();
            if (!mc.player.isOnGround() && v.y < -glV.d()) mc.player.setVelocity(v.x, -glV.d(), v.z);
        }));

        mm.add(new Mod(C, "AirJump", "Jump again in mid-air").tick(() -> {
            if (mc.options.jumpKey.isPressed() && !mc.player.isOnGround() && mc.player.getVelocity().y <= 0 && mc.player.age % 6 == 0) mc.player.jump();
        }));

        mm.add(new Mod(C, "AutoWalk", "Walk forward automatically")
            .tick(() -> mc.options.forwardKey.setPressed(true))
            .off(() -> { if (mc.options != null) mc.options.forwardKey.setPressed(false); }));

        mm.add(new Mod(C, "SafeWalk", "Sneaks at block edges so you never fall").tick(() -> {
            boolean edge = mc.player.isOnGround() && mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(mc.player.getVelocity().x * 2, -0.6, mc.player.getVelocity().z * 2));
            mc.options.sneakKey.setPressed(edge);
        }).off(() -> { if (mc.options != null) mc.options.sneakKey.setPressed(false); }));

        Setting ebV = Setting.num("Boost", 1.03, 1.0, 1.2, 0.005);
        mm.add(new Mod(C, "ElytraBoost", "Accelerate while gliding (hold forward)").with(ebV).tick(() -> {
            if (mc.player.isGliding() && mc.options.forwardKey.isPressed()) mc.player.setVelocity(mc.player.getVelocity().multiply(ebV.d()));
        }));

        mm.add(new Mod(C, "Parkour", "Auto-jump at the edge of blocks").tick(() -> {
            if (mc.player.isOnGround() && !mc.player.isSneaking() && U.moving()
                && mc.world.isSpaceEmpty(mc.player, mc.player.getBoundingBox().offset(mc.player.getVelocity().x * 2, -0.5, mc.player.getVelocity().z * 2))) mc.player.jump();
        }));

        mm.add(new Mod(C, "Freeze", "Locks your horizontal movement").tick(() -> mc.player.setVelocity(0, mc.player.getVelocity().y, 0)));

        Setting lgV = Setting.num("Boost", 0.9, 0.3, 2, 0.05);
        mm.add(new Mod(C, "LongJump", "Launches you forward when jumping").with(lgV).tick(() -> {
            if (mc.options.jumpKey.isPressed() && mc.player.isOnGround() && U.moving()) { mc.player.jump(); U.setSpeed(lgV.d()); }
        }));
    }
}
