package dev.neirox.visual.mixin;

import dev.neirox.visual.NeiroxVisual;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.util.math.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "getBasicProjectionMatrix(D)Lnet/minecraft/util/math/Matrix4f;", at = @At("RETURN"), cancellable = true)
    private void neirox$stretchWorldProjection(double fov, CallbackInfoReturnable<Matrix4f> cir) {
        if (!NeiroxVisual.worldStretch) return;

        Matrix4f projection = cir.getReturnValue().copy();
        projection.multiply(Matrix4f.scale(0.78F, 1.0F, 1.0F));
        cir.setReturnValue(projection);
    }
}
