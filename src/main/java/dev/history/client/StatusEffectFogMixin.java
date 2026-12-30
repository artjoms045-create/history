package dev.history.client.mixin;

import dev.history.client.Settings;
import net.minecraft.client.render.fog.StatusEffectFogModifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// убирает туман от слепоты и тьмы
@Mixin(StatusEffectFogModifier.class)
public class StatusEffectFogMixin {
    @Inject(method = "shouldApply", at = @At("HEAD"), cancellable = true, require = 0)
    private void history$noFog(CallbackInfoReturnable<Boolean> cir) {
        if (Settings.NO_POTIONS.enabled) cir.setReturnValue(false);
    }
}
