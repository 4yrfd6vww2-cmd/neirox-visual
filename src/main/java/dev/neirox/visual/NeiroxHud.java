package dev.neirox.visual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;

public final class NeiroxHud {
    private NeiroxHud() {}

    public static void render(MatrixStack matrices) {
        if (!NeiroxVisual.hudEnabled) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null || client.world == null || client.options.hudHidden) return;

        int y = 8;
        if (NeiroxVisual.fpsHud) {
            client.textRenderer.draw(matrices, "NEIROX  |  FPS " + MinecraftClient.getCurrentFps(),
                8.0F, y, 0xFFB36BFF);
            y += 12;
        }
        if (NeiroxVisual.coordinatesHud) {
            String coords = String.format("X %.1f  Y %.1f  Z %.1f",
                client.player.getX(), client.player.getY(), client.player.getZ());
            client.textRenderer.draw(matrices, coords, 8.0F, y, 0xFFE7E2F0);
        }
    }
}