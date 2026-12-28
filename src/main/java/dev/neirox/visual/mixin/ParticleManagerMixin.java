package dev.neirox.visual.mixin;

import dev.neirox.visual.NeiroxVisual;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
public class ParticleManagerMixin {
    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;", at = @At("HEAD"), cancellable = true)
    private void neirox$reduceCosmeticParticles(ParticleEffect parameters, double x, double y, double z,
                                                double velocityX, double velocityY, double velocityZ,
                                                CallbackInfoReturnable<Particle> cir) {
        if (!NeiroxVisual.fpsBoost && !NeiroxVisual.reduceParticles) return;

        // Keep combat and gameplay feedback; remove only decorative ambient effects.
        if (parameters.getType() == ParticleTypes.AMBIENT_ENTITY_EFFECT
            || parameters.getType() == ParticleTypes.SMOKE
            || parameters.getType() == ParticleTypes.LARGE_SMOKE
            || parameters.getType() == ParticleTypes.CLOUD
            || parameters.getType() == ParticleTypes.CAMPFIRE_COSY_SMOKE
            || parameters.getType() == ParticleTypes.CAMPFIRE_SIGNAL_SMOKE
            || parameters.getType() == ParticleTypes.CRIMSON_SPORE
            || parameters.getType() == ParticleTypes.WARPED_SPORE
            || parameters.getType() == ParticleTypes.MYCELIUM
            || parameters.getType() == ParticleTypes.ASH
            || parameters.getType() == ParticleTypes.WHITE_ASH) {
            cir.setReturnValue(null);
        }
    }
}
