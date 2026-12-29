package dev.neirox.visual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;

public final class NeiroxCombatEffects {
    private static final Map<Entity, Float> LAST_HEALTH = new IdentityHashMap<>();
    private NeiroxCombatEffects() {}

    public static void register() {
        // Client-side health deltas are observed from the authoritative entity updates.
    }

    public static void tick(MinecraftClient client) {
        if (client.world == null || client.player == null) {
            LAST_HEALTH.clear();
            return;
        }
        Iterator<Map.Entry<Entity, Float>> iterator = LAST_HEALTH.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Entity, Float> entry = iterator.next();
            if (entry.getKey().isRemoved()) iterator.remove();
        }
        for (Entity entity : client.world.getEntities()) {
            if (!(entity instanceof LivingEntity) || entity == client.player) continue;
            LivingEntity living = (LivingEntity) entity;
            float health = living.getHealth();
            Float previous = LAST_HEALTH.put(entity, health);
            if (previous == null || health >= previous.floatValue() - 0.05F) continue;

            NeiroxVisual.hitCounter++;
            if (NeiroxVisual.hitParticles) {
                float[][] hitColors = {{0.72F, 0.28F, 1.0F}, {0.20F, 0.85F, 1.0F}, {1.0F, 0.25F, 0.30F}};
                float[] rgb = hitColors[NeiroxVisual.hitColorMode];
                DustParticleEffect hitDust = new DustParticleEffect(rgb[0], rgb[1], rgb[2], 1.15F);
                Vec3d pos = entity.getPos().add(0.0, entity.getHeight() * 0.55, 0.0);
                for (int i = 0; i < 7; i++) {
                    double ox = (client.world.random.nextDouble() - 0.5) * 0.55;
                    double oy = client.world.random.nextDouble() * 0.55;
                    double oz = (client.world.random.nextDouble() - 0.5) * 0.55;
                    client.world.addParticle(hitDust, pos.x + ox, pos.y + oy, pos.z + oz,
                        ox * 0.15, 0.08 + oy * 0.1, oz * 0.15);
                }
            }
            if (NeiroxVisual.hitSound) {
                client.world.playSound(entity.getX(), entity.getY(), entity.getZ(),
                    SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, SoundCategory.PLAYERS, 0.45F, 1.35F, false);
            }
            if (health <= 0.0F && NeiroxVisual.killEffect) {
                Vec3d pos = entity.getPos().add(0.0, entity.getHeight() * 0.5, 0.0);
                for (int i = 0; i < 18; i++) {
                    double angle = Math.PI * 2.0 * i / 18.0;
                    double vx = Math.cos(angle) * 0.18;
                    double vz = Math.sin(angle) * 0.18;
                    client.world.addParticle(ParticleTypes.TOTEM_OF_UNDYING,
                        pos.x, pos.y, pos.z, vx, 0.12, vz);
                }
            }
        }
    }
}
