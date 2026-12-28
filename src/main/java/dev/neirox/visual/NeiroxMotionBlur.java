package dev.neirox.visual;

import ladysnake.satin.api.event.ShaderEffectRenderCallback;
import ladysnake.satin.api.managed.ManagedShaderEffect;
import ladysnake.satin.api.managed.ShaderEffectManager;
import net.minecraft.util.Identifier;

public final class NeiroxMotionBlur {
    private static final ManagedShaderEffect EFFECT = ShaderEffectManager.getInstance().manage(
        new Identifier("neirox_visual", "shaders/post/motion_blur.json"),
        shader -> shader.setUniformValue("BlendFactor", getBlendFactor())
    );
    private static int appliedStrength = -1;

    private NeiroxMotionBlur() {}

    public static void register() {
        ShaderEffectRenderCallback.EVENT.register(tickDelta -> {
            if (!NeiroxVisual.motionBlur || NeiroxVisual.motionBlurStrength <= 0) return;
            int strength = Math.max(0, Math.min(90, NeiroxVisual.motionBlurStrength));
            if (strength != appliedStrength) {
                EFFECT.setUniformValue("BlendFactor", strength / 100.0F);
                appliedStrength = strength;
            }
            EFFECT.render(tickDelta);
        });
    }

    private static float getBlendFactor() {
        return Math.max(0, Math.min(90, NeiroxVisual.motionBlurStrength)) / 100.0F;
    }
}
