package dev.nclient.mixin;

import dev.nclient.util.Colors;
import dev.nclient.util.Fonts;
import dev.nclient.util.LogoRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.LogoDrawer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LogoDrawer.class)
public class LogoDrawerMixin {
    @Inject(method = "draw(Lnet/minecraft/client/gui/DrawContext;IFI)V", at = @At("HEAD"), cancellable = true)
    private void nclient$draw(DrawContext ctx, int screenWidth, float alpha, int y, CallbackInfo ci) {
        int h = 56;
        int w = (int) (h * 0.85f + h * 0.18f);
        int x = screenWidth / 2 - w / 2 - 3;
        LogoRenderer.draw(ctx, x, y - 2, h, alpha);
        String title = "C L I E N T";
        int tw = Fonts.width(title);
        Fonts.drawScaled(ctx, title, screenWidth / 2 - tw, y + h + 6, Colors.alpha(Colors.TEXT, (int) (alpha * 255)), 2f);
        ci.cancel();
    }
}
