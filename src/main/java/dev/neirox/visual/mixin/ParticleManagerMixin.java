package dev.neirox.visual.mixin;

import dev.neirox.visual.NeiroxVisual;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleManager.class)
public class ParticleManagerMixin {
    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)V", at = @At("HEAD"), cancellable = true)
    private void neirox$skipParticles(ParticleEffect parameters, double x, double y, double z,
                                      double velocityX, double velocityY, double velocityZ, CallbackInfo ci) {
        if (NeiroxVisual.fpsBoost) ci.cancel();
    }
}
