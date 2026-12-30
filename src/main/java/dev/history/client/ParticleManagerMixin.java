package dev.history.client.mixin;

import dev.history.client.Features;
import dev.history.client.Settings;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
public class ParticleManagerMixin {
    // взрывы и зелья: фильтр по типу частицы
    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
            at = @At("HEAD"), cancellable = true)
    private void history$filter(ParticleEffect effect, double x, double y, double z,
                                double vx, double vy, double vz, CallbackInfoReturnable<Particle> cir) {
        ParticleType<?> type = effect.getType();
        boolean explosion = type == ParticleTypes.EXPLOSION || type == ParticleTypes.EXPLOSION_EMITTER;
        boolean potion = type == ParticleTypes.ENTITY_EFFECT || type == ParticleTypes.EFFECT
                || type == ParticleTypes.INSTANT_EFFECT;
        if (Settings.NO_EXPLOSIONS.enabled && explosion || Settings.NO_POTIONS.enabled && potion) {
            cir.setReturnValue(null);
        }
    }

    // все частицы, кроме нашего Target ESP
    @Inject(method = "addParticle(Lnet/minecraft/client/particle/Particle;)V", at = @At("HEAD"), cancellable = true)
    private void history$removeAll(Particle particle, CallbackInfo ci) {
        if (Settings.NO_PARTICLES.enabled && !Features.ownParticles) ci.cancel();
    }
}
