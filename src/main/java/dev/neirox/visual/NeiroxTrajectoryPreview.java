package dev.neirox.visual;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Matrix4f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public final class NeiroxTrajectoryPreview {
    private NeiroxTrajectoryPreview() {}

    public static void register() {
        WorldRenderEvents.LAST.register(NeiroxTrajectoryPreview::render);
    }

    private static void render(WorldRenderContext context) {
        if (!NeiroxVisual.trajectoryPreview || context.world() == null
            || context.camera() == null || context.consumers() == null) return;
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.player;
        if (player == null || player.isSpectator()) return;

        Vec3d camera = context.camera().getPos();
        Vec3d start = player.getCameraPosVec(context.tickDelta());
        Vec3d velocity = player.getRotationVec(context.tickDelta()).multiply(1.5D);
        Vec3d previous = start;
        VertexConsumer lines = context.consumers().getBuffer(RenderLayer.getLines());
        Matrix4f matrix = context.matrixStack().peek().getModel();

        for (int step = 0; step < 100; step++) {
            Vec3d next = previous.add(velocity);
            BlockHitResult hit = context.world().raycast(new RaycastContext(previous, next,
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, player));
            if (hit.getType() != HitResult.Type.MISS) next = hit.getPos();

            float fade = 1.0F - step / 120.0F;
            lines.vertex(matrix, (float)(previous.x - camera.x), (float)(previous.y - camera.y),
                (float)(previous.z - camera.z)).color(0.72F, 0.32F, 1.0F, fade).next();
            lines.vertex(matrix, (float)(next.x - camera.x), (float)(next.y - camera.y),
                (float)(next.z - camera.z)).color(0.25F, 0.82F, 1.0F, fade).next();
            if (hit.getType() != HitResult.Type.MISS) break;
            previous = next;
            velocity = velocity.multiply(0.99D).add(0.0D, -0.05D, 0.0D);
        }
    }
}
