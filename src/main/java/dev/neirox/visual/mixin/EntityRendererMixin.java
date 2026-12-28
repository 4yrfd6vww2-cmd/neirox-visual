package dev.neirox.visual.mixin;

import dev.neirox.visual.NeiroxVisual;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Inject(method = "hasLabel", at = @At("HEAD"), cancellable = true)
    private void neirox$showEspNameplate(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (!NeiroxVisual.showNametags || entity == null || !entity.isAlive()) return;

        boolean supported = entity instanceof PlayerEntity && NeiroxVisual.playerEsp
            || entity instanceof MobEntity && NeiroxVisual.mobEsp;
        MinecraftClient client = MinecraftClient.getInstance();
        if (!supported || client.player == null || entity == client.player) return;

        if (client.player.squaredDistanceTo(entity) <= (double) NeiroxVisual.espDistance * NeiroxVisual.espDistance) {
            cir.setReturnValue(true);
        }
    }
}
