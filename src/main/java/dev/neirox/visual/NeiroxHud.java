package dev.neirox.visual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;

public final class NeiroxHud {
    private static long fpsWindowStart = System.currentTimeMillis();
    private static int frames;
    private static int measuredFps;
    private NeiroxHud() {}

    public static void render(MatrixStack matrices) {
        if (!NeiroxVisual.hudEnabled) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null || client.world == null || client.options.hudHidden) return;

        frames++;
        long now = System.currentTimeMillis();
        if (now - fpsWindowStart >= 1000L) {
            measuredFps = frames;
            frames = 0;
            fpsWindowStart = now;
        }
        int y = 8;
        if (NeiroxVisual.fpsHud) {
            client.textRenderer.draw(matrices, "NEIROX  |  FPS " + measuredFps,
                8.0F, y, 0xFFB36BFF);
            y += 12;
        }
        if (NeiroxVisual.coordinatesHud) {
            String coords = String.format("X %.1f  Y %.1f  Z %.1f",
                client.player.getX(), client.player.getY(), client.player.getZ());
            client.textRenderer.draw(matrices, coords, 8.0F, y, 0xFFE7E2F0);
        }

        if (NeiroxVisual.showNametags && (NeiroxVisual.playerEsp || NeiroxVisual.mobEsp)) {
            int listY = 8;
            for (Entity entity : client.world.getEntities()) {
                if (entity == client.player || !entity.isAlive()) continue;
                boolean isPlayer = entity instanceof PlayerEntity;
                boolean isMob = entity instanceof MobEntity;
                if ((!isPlayer || !NeiroxVisual.playerEsp) && (!isMob || !NeiroxVisual.mobEsp)) continue;
                double distance = client.player.distanceTo(entity);
                if (distance > NeiroxVisual.espDistance) continue;

                String label = entity.getDisplayName().asString();
                if (NeiroxVisual.showHealth && entity instanceof LivingEntity) {
                    label += "  " + Math.round(((LivingEntity) entity).getHealth()) + " HP";
                }
                if (NeiroxVisual.showDistance) {
                    label += "  " + Math.round(distance) + "m";
                }
                int color = isPlayer ? 0xFFB36BFF : 0xFFFFAA55;
                int width = client.textRenderer.getWidth(label);
                client.textRenderer.draw(matrices, label, client.getWindow().getScaledWidth() - width - 8,
                    listY, color);
                listY += 11;
            }
        }
    }
}