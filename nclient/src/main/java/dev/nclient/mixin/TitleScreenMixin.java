package dev.nclient.mixin;

import dev.nclient.NClient;
import dev.nclient.util.Colors;
import dev.nclient.util.Fonts;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {
    @Inject(method = "renderBackground", at = @At("TAIL"))
    private void nclient$bg(DrawContext ctx, int mx, int my, float dt, CallbackInfo ci) {
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        ctx.fillGradient(0, 0, w, h, 0xB0070712, 0xD0120826);
        long t = System.currentTimeMillis();
        for (int i = 0; i < 70; i++) {
            double s = i * 12.9898;
            float px = (float) ((Math.sin(s) * 43758.5453) % 1.0); px = Math.abs(px);
            float py = (float) ((Math.sin(s * 1.7) * 24634.6345) % 1.0); py = Math.abs(py);
            float sp = 0.00002f + (i % 7) * 0.000008f;
            int x = (int) ((px * w + Math.sin(t * 0.0004 + i) * 14) % w);
            int y = (int) (h - ((py + t * sp) % 1f) * h);
            int a = 40 + (i % 5) * 25;
            int sz = 1 + (i % 3 == 0 ? 1 : 0);
            ctx.fill(x, y, x + sz, y + sz, Colors.alpha(i % 2 == 0 ? Colors.accent() : Colors.accent2(), a));
        }
        ctx.fill(0, h - 36, w, h - 14, 0x90000000);
        ctx.fill(0, h - 36, w, h - 35, Colors.alpha(Colors.accent(), 160));
        Fonts.draw(ctx, "N Client  v" + NClient.VERSION + "  |  Minecraft 1.21.11  |  " + NClient.modules().all().size() + " modules  |  RSHIFT = ClickGUI", 8, h - 29, Colors.DIM);
    }
}
