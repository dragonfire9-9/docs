package dev.nclient.module.impl;

import dev.nclient.module.*;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import static dev.nclient.module.impl.U.mc;

public final class WorldModules {
    private WorldModules() {}

    public static void register(ModuleManager mm) {
        Category C = Category.WORLD;

        Setting nkR = Setting.num("Radius", 4, 1, 6, 1);
        mm.add(new Mod(C, "Nuker", "Breaks all blocks around you").with(nkR).tick(() -> {
            int r = nkR.i(); BlockPos p = mc.player.getBlockPos();
            for (int x = -r; x <= r; x++) for (int y = -r; y <= r; y++) for (int z = -r; z <= r; z++) {
                BlockPos b = p.add(x, y, z); BlockState st = mc.world.getBlockState(b);
                if (st.isAir() || st.getHardness(mc.world, b) < 0 || !st.getFluidState().isEmpty()) continue;
                mc.interactionManager.updateBlockBreakingProgress(b, Direction.UP);
                mc.player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
                return;
            }
        }));

        Setting tcTime = Setting.num("Time", 6000, 0, 24000, 500);
        mm.add(new Mod(C, "TimeChanger", "Client-side time of day").with(tcTime).tick(() -> mc.world.setTime(mc.world.getTime(), (long) tcTime.d(), false))
            .off(() -> { if (mc.world != null) mc.world.setTime(mc.world.getTime(), mc.world.getTimeOfDay(), true); }));

        mm.add(new Mod(C, "ClearWeather", "Removes rain and thunder visuals").tick(() -> { mc.world.setRainGradient(0f); mc.world.setThunderGradient(0f); }));

        Setting afR = Setting.num("Radius", 4, 1, 6, 1);
        mm.add(new Mod(C, "AutoFarm", "Harvests fully-grown crops nearby").with(afR).tick(() -> {
            int r = afR.i(); BlockPos p = mc.player.getBlockPos();
            for (int x = -r; x <= r; x++) for (int y = -2; y <= 2; y++) for (int z = -r; z <= r; z++) {
                BlockPos b = p.add(x, y, z); BlockState st = mc.world.getBlockState(b);
                if (st.getBlock() instanceof CropBlock cb && cb.isMature(st)) {
                    mc.interactionManager.attackBlock(b, Direction.UP); mc.player.swingHand(net.minecraft.util.Hand.MAIN_HAND); return;
                }
            }
        }));

        Setting tvH = Setting.num("Power", 0.42, 0.2, 0.8, 0.02);
        mm.add(new Mod(C, "Tower", "Jump straight up while placing blocks").with(tvH).tick(() -> {
            if (mc.options.jumpKey.isPressed() && mc.player.getVelocity().y < 0.1 && mc.player.getMainHandStack().getItem() instanceof net.minecraft.item.BlockItem && !mc.player.isOnGround() == false)
                mc.player.setVelocity(mc.player.getVelocity().x, tvH.d(), mc.player.getVelocity().z);
        }));
    }
}
