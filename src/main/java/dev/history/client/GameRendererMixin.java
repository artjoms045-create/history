package dev.history.client.mixin;

import dev.history.client.Aspect;
import dev.history.client.Extras;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"))
    private void history$stretch(float fovDegrees, CallbackInfoReturnable<Matrix4f> cir) {
        Matrix4f matrix = cir.getReturnValue();

        float zoom = Extras.zoom();
        matrix.m00(matrix.m00() * zoom);
        matrix.m11(matrix.m11() * zoom);

        Aspect aspect = Aspect.current;
        if (aspect == Aspect.OFF) return;
        var window = MinecraftClient.getInstance().getWindow();
        if (window.getFramebufferHeight() == 0) return;
        float screen = (float) window.getFramebufferWidth() / window.getFramebufferHeight();
        matrix.m00(matrix.m00() * screen / aspect.ratio);
    }
}
