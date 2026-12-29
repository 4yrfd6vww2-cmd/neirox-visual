package dev.neirox.visual.mixin;

import dev.neirox.visual.NeiroxVisual;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.util.math.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "bobViewWhenHurt(Lnet/minecraft/client/util/math/MatrixStack;F)V", at = @At("HEAD"), cancellable = true)
    private void neirox$disableHurtCamera(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (NeiroxVisual.noHurtCamera) ci.cancel();
    }

    @Inject(
        method = "getBasicProjectionMatrix(Lnet/minecraft/client/render/Camera;FZ)Lnet/minecraft/util/math/Matrix4f;",
        at = @At("RETURN"),
        cancellable = true
    )
    private void neirox$stretchWorldProjection(Camera camera, float tickDelta, boolean changingFov,
                                                CallbackInfoReturnable<Matrix4f> cir) {
        if (!NeiroxVisual.worldStretch) return;

        Matrix4f projection = cir.getReturnValue().copy();
        projection.multiply(Matrix4f.scale(0.78F, 1.0F, 1.0F));
        cir.setReturnValue(projection);
    }
    @Inject(method = "getFov(Lnet/minecraft/client/render/Camera;FZ)D", at = @At("RETURN"), cancellable = true)
    private void neirox$smoothZoom(Camera camera, float tickDelta, boolean changingFov,
                                   CallbackInfoReturnable<Double> cir) {
        if (NeiroxVisual.zoomProgress <= 0.001F) return;
        double factor = 1.0D - 0.75D * NeiroxVisual.zoomProgress;
        cir.setReturnValue(cir.getReturnValue() * factor);
    }

}
