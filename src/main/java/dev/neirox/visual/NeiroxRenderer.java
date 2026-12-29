package dev.neirox.visual;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Matrix4f;
import java.util.ArrayList;
import java.util.List;

public final class NeiroxRenderer {
    private static final List<BlockPos> BLOCK_CACHE = new ArrayList<>();
    private static long lastBlockScan = Long.MIN_VALUE;
    private static World cachedWorld;
    private NeiroxRenderer() {}

    public static void render(WorldRenderContext context) {
        if (context.world() == null || context.camera() == null || context.consumers() == null) return;

        VertexConsumerProvider consumers = context.consumers();
        VertexConsumer lines = consumers.getBuffer(NeiroxVisual.espThroughWalls ? NeiroxRenderLayers.THROUGH_WALL_LINES : RenderLayer.getLines());
        Vec3d camera = context.camera().getPos();

        if (NeiroxVisual.playerEsp || NeiroxVisual.mobEsp) {
            for (Entity entity : context.world().getEntities()) {
                if (entity == null || entity == context.camera().getFocusedEntity() || !entity.isAlive()) continue;
                boolean player = entity instanceof PlayerEntity;
                boolean mob = entity instanceof MobEntity;
                if ((player && !NeiroxVisual.playerEsp) || (mob && !NeiroxVisual.mobEsp) || (!player && !mob)) continue;
                if (entity.squaredDistanceTo(camera.x, camera.y, camera.z) > NeiroxVisual.espDistance * NeiroxVisual.espDistance) continue;

                Box box = entity.getBoundingBox().offset(-camera.x, -camera.y, -camera.z).expand(0.04);
                if (player) {
                    float[][] palette = {{0.68F, 0.32F, 1.0F}, {0.25F, 0.78F, 1.0F}, {0.30F, 0.95F, 0.55F}};
                    float[] color = palette[NeiroxVisual.espColorMode];
                    WorldRenderer.drawBox(context.matrixStack(), lines, box, color[0], color[1], color[2], 0.95F);
                } else {
                    float[][] palette = {{1.0F, 0.55F, 0.20F}, {0.25F, 0.95F, 0.78F}, {1.0F, 0.78F, 0.22F}};
                    float[] color = palette[NeiroxVisual.espColorMode];
                    WorldRenderer.drawBox(context.matrixStack(), lines, box, color[0], color[1], color[2], 0.90F);
                }
            }
        }
        if (NeiroxVisual.blockEsp) renderBlocks(context, lines, camera);
        if (NeiroxVisual.blockOverlay) renderBlockOverlay(context, lines, camera);
        if (NeiroxVisual.hitRange) renderHitRange(context, lines, camera);
    }


    private static void renderBlockOverlay(WorldRenderContext context, VertexConsumer lines, Vec3d camera) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.crosshairTarget == null || !(client.crosshairTarget instanceof BlockHitResult)) return;
        BlockPos pos = ((BlockHitResult) client.crosshairTarget).getBlockPos();
        if (context.world().getBlockState(pos).isAir()) return;
        Box box = new Box(pos.getX(), pos.getY(), pos.getZ(),
            pos.getX() + 1.0, pos.getY() + 1.0, pos.getZ() + 1.0)
            .expand(0.002).offset(-camera.x, -camera.y, -camera.z);
        WorldRenderer.drawBox(context.matrixStack(), lines, box, 0.72F, 0.32F, 1.0F, 1.0F);
    }

    private static void renderHitRange(WorldRenderContext context, VertexConsumer lines, Vec3d camera) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) return;
        double cx = client.player.getX() - camera.x;
        double cy = client.player.getY() - camera.y + 0.06;
        double cz = client.player.getZ() - camera.z;
        double radius = NeiroxVisual.hitRangeRadius;
        Matrix4f matrix = context.matrixStack().peek().getModel();
        int segments = 64;
        for (int i = 0; i < segments; i++) {
            double a0 = Math.PI * 2.0 * i / segments;
            double a1 = Math.PI * 2.0 * (i + 1) / segments;
            float x0 = (float)(cx + Math.cos(a0) * radius);
            float z0 = (float)(cz + Math.sin(a0) * radius);
            float x1 = (float)(cx + Math.cos(a1) * radius);
            float z1 = (float)(cz + Math.sin(a1) * radius);
            lines.vertex(matrix, x0, (float)cy, z0).color(0.70F, 0.30F, 1.0F, 0.85F).next();
            lines.vertex(matrix, x1, (float)cy, z1).color(0.70F, 0.30F, 1.0F, 0.85F).next();
        }
    }

    private static void renderBlocks(WorldRenderContext context, VertexConsumer lines, Vec3d camera) {
        World world = context.world();
        BlockPos playerPos = new BlockPos(camera.x, camera.y, camera.z);
        long worldTick = world.getTime();
        if (cachedWorld != world || worldTick != lastBlockScan && worldTick % 10L == 0L) {
            BLOCK_CACHE.clear();
            cachedWorld = world;
            lastBlockScan = worldTick;
            BlockPos.Mutable cursor = new BlockPos.Mutable();
            int radius = Math.min(12, Math.max(4, NeiroxVisual.espDistance));
            int minY = Math.max(0, playerPos.getY() - 6);
            int maxY = Math.min(world.getHeight() - 1, playerPos.getY() + 6);
            for (int x = playerPos.getX() - radius; x <= playerPos.getX() + radius; x++) {
                for (int y = minY; y <= maxY; y++) {
                    for (int z = playerPos.getZ() - radius; z <= playerPos.getZ() + radius; z++) {
                        cursor.set(x, y, z);
                        BlockState state = world.getBlockState(cursor);
                        if ((NeiroxVisual.chestEsp && (state.isOf(Blocks.CHEST) || state.isOf(Blocks.TRAPPED_CHEST) || state.isOf(Blocks.ENDER_CHEST)))
                            || (NeiroxVisual.bedEsp && state.isIn(BlockTags.BEDS))
                            || (NeiroxVisual.furnaceEsp && (state.isOf(Blocks.FURNACE) || state.isOf(Blocks.BLAST_FURNACE) || state.isOf(Blocks.SMOKER)))) {
                            BLOCK_CACHE.add(cursor.toImmutable());
                        }
                    }
                }
            }
        }
        for (BlockPos pos : BLOCK_CACHE) {
            BlockState state = world.getBlockState(pos);
            float red, green, blue;
            if (state.isOf(Blocks.CHEST) || state.isOf(Blocks.TRAPPED_CHEST) || state.isOf(Blocks.ENDER_CHEST)) {
                red = 1.0F; green = 0.72F; blue = 0.18F;
            } else if (state.isIn(BlockTags.BEDS)) {
                red = 0.95F; green = 0.28F; blue = 0.48F;
            } else {
                red = 0.35F; green = 0.78F; blue = 1.0F;
            }
            Box box = new Box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1).offset(-camera.x, -camera.y, -camera.z);
            WorldRenderer.drawBox(context.matrixStack(), lines, box, red, green, blue, 0.95F);
        }
    }
}