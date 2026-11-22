package dev.nclient.mixin;

import dev.nclient.NClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "isGlowing", at = @At("HEAD"), cancellable = true)
    private void nclient$glow(CallbackInfoReturnable<Boolean> cir) {
        if (NClient.espActive() && (Object) this instanceof LivingEntity le && NClient.espTarget(le)) cir.setReturnValue(true);
    }
}
