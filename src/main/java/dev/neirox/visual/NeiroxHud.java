package dev.neirox.visual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.hit.EntityHitResult;

public final class NeiroxHud {
    private static long fpsWindowStart = System.currentTimeMillis();
    private static int frames;
    private static int measuredFps;
    private NeiroxHud() {}

    public static void render(MatrixStack matrices) {
        if (!NeiroxVisual.hudEnabled) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null || client.world == null || client.options.hudHidden) return;

        matrices.push();
        matrices.translate(NeiroxVisual.hudOffsetX, NeiroxVisual.hudOffsetY, 0.0);
        matrices.scale(NeiroxVisual.hudScale, NeiroxVisual.hudScale, 1.0F);
        frames++;
        long now = System.currentTimeMillis();
        if (now - fpsWindowStart >= 1000L) {
            measuredFps = frames;
            frames = 0;
            fpsWindowStart = now;
        }
        int y = 8;
        if (NeiroxVisual.watermarkHud) {
            client.textRenderer.draw(matrices, "NEIROX VISUAL", 8.0F, y, 0xFFB36BFF);
            y += 12;
        }
        if (NeiroxVisual.fpsHud) {
            client.textRenderer.draw(matrices, "NEIROX  |  FPS " + measuredFps,
                8.0F, y, 0xFFB36BFF);
            y += 12;
        }
        if (NeiroxVisual.hitCounter > 0) {
            String hits = "HITS " + NeiroxVisual.hitCounter;
            client.textRenderer.draw(matrices, hits, 8.0F, y + 12, 0xFFFFA6E7);
        }
        if (NeiroxVisual.coordinatesHud) {
            String coords = String.format("X %.1f  Y %.1f  Z %.1f",
                client.player.getX(), client.player.getY(), client.player.getZ());
            client.textRenderer.draw(matrices, coords, 8.0F, y, 0xFFE7E2F0);
        }


        if (NeiroxVisual.armorHud) {
            int armorX = client.getWindow().getScaledWidth() / 2 - 36;
            int armorY = client.getWindow().getScaledHeight() - 58;
            int slot = 0;
            for (ItemStack stack : client.player.getArmorItems()) {
                if (!stack.isEmpty()) client.getItemRenderer().renderInGui(stack, armorX + slot * 18, armorY);
                slot++;
            }
        }
        if (NeiroxVisual.cooldownHud) {
            ItemStack held = client.player.getMainHandStack();
            if (!held.isEmpty()) {
                float cooldown = client.player.getItemCooldownManager().getCooldownProgress(held.getItem(), 0.0F);
                if (cooldown > 0.0F) {
                    int percent = Math.round(cooldown * 100.0F);
                    String line = "COOLDOWN " + percent + "%";
                    int cx = (client.getWindow().getScaledWidth() - client.textRenderer.getWidth(line)) / 2;
                    int cy = client.getWindow().getScaledHeight() - 42;
                    client.textRenderer.draw(matrices, line, cx, cy, 0xFFB36BFF);
                    net.minecraft.client.gui.DrawableHelper.fill(matrices, cx, cy + 10,
                        cx + 80, cy + 13, 0x8030203F);
                    net.minecraft.client.gui.DrawableHelper.fill(matrices, cx, cy + 10,
                        cx + Math.round(80.0F * cooldown), cy + 13, 0xFFB36BFF);
                }
            }
        }

        if (NeiroxVisual.tntTimerHud) {
            int timerY = 54;
            int shownTnt = 0;
            for (Entity entity : client.world.getEntities()) {
                if (!(entity instanceof TntEntity)) continue;
                double distance = client.player.distanceTo(entity);
                if (distance > 32.0D) continue;
                int fuse = ((TntEntity) entity).getFuse();
                String line = "TNT  " + String.format("%.1f", Math.max(0, fuse) / 20.0F)
                    + "s  (" + Math.round(distance) + "m)";
                int tx = client.getWindow().getScaledWidth() - client.textRenderer.getWidth(line) - 8;
                client.textRenderer.draw(matrices, line, tx, timerY, fuse <= 20 ? 0xFFFF5555 : 0xFFFFA6E7);
                timerY += 12;
                if (++shownTnt >= 5) break;
            }
        }

        if (NeiroxVisual.saturationHud) {
            String sat = "SAT " + String.format("%.1f", client.player.getHungerManager().getSaturationLevel());
            int sx = client.getWindow().getScaledWidth() - client.textRenderer.getWidth(sat) - 8;
            client.textRenderer.draw(matrices, sat, sx, client.getWindow().getScaledHeight() - 28, 0xFFFFD36A);
        }

        if (NeiroxVisual.inventoryHud) {
            int invX = client.getWindow().getScaledWidth() / 2 - 90;
            int invY = client.getWindow().getScaledHeight() - 78;
            for (int slot = 0; slot < 9; slot++) {
                ItemStack stack = client.player.inventory.getStack(slot);
                if (!stack.isEmpty()) client.getItemRenderer().renderInGui(stack, invX + slot * 20, invY);
            }
        }
        if (NeiroxVisual.keystrokesHud) {
            int kx = 8;
            int ky = client.getWindow().getScaledHeight() - 62;
            String forward = client.options.keyForward.isPressed() ? "[W]" : " W ";
            String left = client.options.keyLeft.isPressed() ? "[A]" : " A ";
            String back = client.options.keyBack.isPressed() ? "[S]" : " S ";
            String right = client.options.keyRight.isPressed() ? "[D]" : " D ";
            String jump = client.options.keyJump.isPressed() ? "[SPACE]" : " SPACE ";
            client.textRenderer.draw(matrices, forward, kx + 20, ky, 0xFFE7E2F0);
            client.textRenderer.draw(matrices, left + " " + back + " " + right, kx, ky + 11, 0xFFE7E2F0);
            client.textRenderer.draw(matrices, jump, kx + 4, ky + 22, 0xFFB36BFF);
        }

        if (NeiroxVisual.targetHud && client.crosshairTarget instanceof EntityHitResult) {
            Entity target = ((EntityHitResult) client.crosshairTarget).getEntity();
            if (target instanceof LivingEntity && target.isAlive()) {
                LivingEntity living = (LivingEntity) target;
                String targetName = living.getDisplayName().asString();
                String healthText = Math.round(living.getHealth()) + " / " + Math.round(living.getMaxHealth()) + " HP";
                int boxWidth = Math.max(client.textRenderer.getWidth(targetName), client.textRenderer.getWidth(healthText)) + 18;
                int tx = (client.getWindow().getScaledWidth() - boxWidth) / 2;
                int ty = client.getWindow().getScaledHeight() - 92;
                net.minecraft.client.gui.DrawableHelper.fill(matrices, tx, ty, tx + boxWidth, ty + 34, 0xB0181422);
                client.textRenderer.draw(matrices, targetName, tx + 8, ty + 5, 0xFFB36BFF);
                client.textRenderer.draw(matrices, healthText, tx + 8, ty + 18, 0xFFE7E2F0);
            }
        }

        if (NeiroxVisual.lowHpHud && client.player.getHealth() <= 6.0F) {
            String warning = "LOW HP!";
            int wx = (client.getWindow().getScaledWidth() - client.textRenderer.getWidth(warning)) / 2;
            client.textRenderer.draw(matrices, warning, wx, 36, 0xFFFF4444);
        }

        if (NeiroxVisual.totemHud) {
            int count = client.player.inventory.count(Items.TOTEM_OF_UNDYING);
            String totems = "TOTEMS " + count;
            int tx = client.getWindow().getScaledWidth() - client.textRenderer.getWidth(totems) - 8;
            client.textRenderer.draw(matrices, totems, tx, client.getWindow().getScaledHeight() - 16, 0xFFFFD36A);
        }
        if (NeiroxVisual.potionHud) {
            int potionY = 8;
            for (StatusEffectInstance effect : client.player.getActiveStatusEffects().values()) {
                String name = effect.getEffectType().getName() + " " + (effect.getAmplifier() + 1);
                int seconds = effect.getDuration() / 20;
                String line = name + "  " + (seconds / 60) + ":" + String.format("%02d", seconds % 60);
                int px = client.getWindow().getScaledWidth() - client.textRenderer.getWidth(line) - 8;
                client.textRenderer.draw(matrices, line, px, potionY, 0xFFE7E2F0);
                potionY += 11;
            }
        }

        // Compact telemetry list; actual nameplates are rendered above entities in-world.
        if (NeiroxVisual.showHealth || NeiroxVisual.showDistance) {
            int listY = 8;
            int right = client.getWindow().getScaledWidth() - 8;
            client.textRenderer.draw(matrices, "NEARBY", right - client.textRenderer.getWidth("NEARBY"),
                listY, 0xFFB36BFF);
            listY += 12;
            int shown = 0;
            for (Entity entity : client.world.getEntities()) {
                if (entity == client.player || !entity.isAlive()) continue;
                boolean player = entity instanceof PlayerEntity;
                boolean mob = entity instanceof MobEntity;
                if ((!player || !NeiroxVisual.playerEsp) && (!mob || !NeiroxVisual.mobEsp)) continue;
                double distance = client.player.distanceTo(entity);
                if (distance > NeiroxVisual.espDistance) continue;

                String label = entity.getDisplayName().asString();
                if (NeiroxVisual.showHealth && entity instanceof LivingEntity) {
                    label += "  " + Math.round(((LivingEntity) entity).getHealth()) + " HP";
                }
                if (NeiroxVisual.showDistance) label += "  " + Math.round(distance) + "m";
                int color = player ? 0xFFB36BFF : 0xFFFFAA55;
                int width = client.textRenderer.getWidth(label);
                client.textRenderer.draw(matrices, label, right - width, listY, color);
                listY += 11;
                if (++shown >= 8) break;
            }
        }
        matrices.pop();
    }
}
