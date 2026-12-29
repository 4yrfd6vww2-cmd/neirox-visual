package dev.neirox.visual;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Matrix4f;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

public final class NeiroxMotionEffects {
    private static final Deque<Vec3d> TRAIL = new ArrayDeque<>();
    private static final List<JumpRing> JUMP_RINGS = new ArrayList<>();
    private static boolean wasOnGround = true;
    private NeiroxMotionEffects() {}

    public static void register() {
        WorldRenderEvents.LAST.register(NeiroxMotionEffects::render);
    }

    public static void tick(MinecraftClient client) {
        PlayerEntity player = client.player;
        if (player == null || client.world == null) {
            TRAIL.clear();
            JUMP_RINGS.clear();
            wasOnGround = true;
            return;
        }
        if (NeiroxVisual.trails) {
            Vec3d point = player.getPos().add(0.0, 0.08, 0.0);
            if (TRAIL.isEmpty() || TRAIL.peekLast().squaredDistanceTo(point) > 0.0025) {
                TRAIL.addLast(point);
                while (TRAIL.size() > 36) TRAIL.removeFirst();
            }
        } else {
            TRAIL.clear();
        }

        boolean onGround = player.isOnGround();
        if (NeiroxVisual.jumpCircles && wasOnGround && !onGround && player.getVelocity().y > 0.0) {
            JUMP_RINGS.add(new JumpRing(player.getX(), player.getY() + 0.04, player.getZ()));
        }
        wasOnGround = onGround;
        Iterator<JumpRing> iterator = JUMP_RINGS.iterator();
        while (iterator.hasNext()) {
            JumpRing ring = iterator.next();
            ring.age++;
            if (ring.age > 24) iterator.remove();
        }
        if (!NeiroxVisual.jumpCircles) JUMP_RINGS.clear();
    }

    private static void render(WorldRenderContext context) {
        if (context.world() == null || context.camera() == null || context.consumers() == null) return;
        Vec3d camera = context.camera().getPos();
        VertexConsumer lines = context.consumers().getBuffer(RenderLayer.getLines());
        Matrix4f matrix = context.matrixStack().peek().getModel();

        if (NeiroxVisual.trails && TRAIL.size() > 1) {
            Vec3d previous = null;
            int index = 0;
            for (Vec3d point : TRAIL) {
                if (previous != null) {
                    float alpha = 0.18F + 0.72F * index / Math.max(1, TRAIL.size() - 1);
                    lines.vertex(matrix, (float)(previous.x-camera.x), (float)(previous.y-camera.y), (float)(previous.z-camera.z))
                        .color(0.68F, 0.30F, 1.0F, alpha).next();
                    lines.vertex(matrix, (float)(point.x-camera.x), (float)(point.y-camera.y), (float)(point.z-camera.z))
                        .color(0.25F, 0.82F, 1.0F, alpha).next();
                }
                previous = point;
                index++;
            }
        }

        if (NeiroxVisual.jumpCircles) {
            for (JumpRing ring : JUMP_RINGS) {
                double radius = 0.35 + ring.age * 0.105;
                float alpha = Math.max(0.08F, 0.9F * (1.0F - ring.age / 25.0F));
                double y = ring.y + ring.age * 0.012;
                for (int i = 0; i < 48; i++) {
                    double a0 = Math.PI * 2.0 * i / 48.0;
                    double a1 = Math.PI * 2.0 * (i + 1) / 48.0;
                    lines.vertex(matrix, (float)(ring.x + Math.cos(a0)*radius-camera.x), (float)(y-camera.y),
                        (float)(ring.z + Math.sin(a0)*radius-camera.z)).color(0.72F,0.32F,1.0F,alpha).next();
                    lines.vertex(matrix, (float)(ring.x + Math.cos(a1)*radius-camera.x), (float)(y-camera.y),
                        (float)(ring.z + Math.sin(a1)*radius-camera.z)).color(0.25F,0.82F,1.0F,alpha).next();
                }
            }
        }
    }

    private static final class JumpRing {
        final double x, y, z;
        int age;
        JumpRing(double x, double y, double z) { this.x=x; this.y=y; this.z=z; }
    }
}
