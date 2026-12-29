package dev.neirox.visual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.util.math.Vec3d;

public final class NeiroxAtmosphereEffects {
    private static int tickCounter;
    private NeiroxAtmosphereEffects() {}

    public static void tick(MinecraftClient client) {
        if (client.world == null || client.player == null) return;
        if (!NeiroxVisual.sakuraWeather && !NeiroxVisual.neonRain) return;
        if (++tickCounter % 3 != 0) return;

        Vec3d origin = client.player.getPos();
        for (int i = 0; i < 3; i++) {
            double x = origin.x + (client.world.random.nextDouble() - 0.5) * 18.0;
            double y = origin.y + 3.0 + client.world.random.nextDouble() * 7.0;
            double z = origin.z + (client.world.random.nextDouble() - 0.5) * 18.0;
            if (NeiroxVisual.sakuraWeather) {
                DustParticleEffect petal = new DustParticleEffect(1.0F, 0.42F, 0.72F, 0.9F);
                client.world.addParticle(petal, x, y, z,
                    (client.world.random.nextDouble() - 0.5) * 0.035,
                    -0.035 - client.world.random.nextDouble() * 0.025,
                    (client.world.random.nextDouble() - 0.5) * 0.035);
            }
            if (NeiroxVisual.neonRain) {
                boolean cyan = client.world.random.nextBoolean();
                DustParticleEffect rain = cyan
                    ? new DustParticleEffect(0.05F, 0.85F, 1.0F, 0.65F)
                    : new DustParticleEffect(0.72F, 0.18F, 1.0F, 0.65F);
                client.world.addParticle(rain, x, y, z,
                    (client.world.random.nextDouble() - 0.5) * 0.01,
                    -0.42,
                    (client.world.random.nextDouble() - 0.5) * 0.01);
            }
        }
    }
}
