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
import net.minecraft.world.World;

public final class NeiroxRenderer {
    private NeiroxRenderer() {}

    public static void render(WorldRenderContext context) {
        if (context.world() == null || context.camera() == null || context.consumers() == null) return;

        VertexConsumerProvider consumers = context.consumers();
        VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());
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
                    WorldRenderer.drawBox(context.matrixStack(), lines, box, 0.68F, 0.32F, 1.0F, 0.95F);
                } else {
                    WorldRenderer.drawBox(context.matrixStack(), lines, box, 1.0F, 0.55F, 0.20F, 0.90F);
                }
            }
        }

        if (NeiroxVisual.blockEsp) {
            renderBlocks(context, lines, camera);
        }
    }

    private static void renderBlocks(WorldRenderContext context, VertexConsumer lines, Vec3d camera) {
        World world = context.world();
        BlockPos playerPos = new BlockPos(camera.x, camera.y, camera.z);
        BlockPos.Mutable cursor = new BlockPos.Mutable();
        int radius = Math.min(16, Math.max(4, NeiroxVisual.espDistance));
        int minY = Math.max(0, playerPos.getY() - 8);
        int maxY = Math.min(world.getHeight() - 1, playerPos.getY() + 8);

        for (int x = playerPos.getX() - radius; x <= playerPos.getX() + radius; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = playerPos.getZ() - radius; z <= playerPos.getZ() + radius; z++) {
                    cursor.set(x, y, z);
                    BlockState state = world.getBlockState(cursor);
                    float red, green, blue;
                    if (NeiroxVisual.chestEsp && (state.isOf(Blocks.CHEST) || state.isOf(Blocks.TRAPPED_CHEST) || state.isOf(Blocks.ENDER_CHEST))) {
                        red = 1.0F; green = 0.72F; blue = 0.18F;
                    } else if (NeiroxVisual.bedEsp && state.isIn(BlockTags.BEDS)) {
                        red = 0.95F; green = 0.28F; blue = 0.48F;
                    } else if (NeiroxVisual.furnaceEsp && (state.isOf(Blocks.FURNACE) || state.isOf(Blocks.BLAST_FURNACE) || state.isOf(Blocks.SMOKER))) {
                        red = 0.35F; green = 0.78F; blue = 1.0F;
                    } else {
                        continue;
                    }
                    Box box = new Box(x, y, z, x + 1, y + 1, z + 1).offset(-camera.x, -camera.y, -camera.z);
                    WorldRenderer.drawBox(context.matrixStack(), lines, box, red, green, blue, 0.95F);
                }
            }
        }
    }
}