package dev.neirox.visual;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class NeiroxVisual implements ClientModInitializer {
    public static boolean fpsBoost = false, playerEsp = false, mobEsp = false, blockEsp = false;
    public static boolean motionBlur = false, worldStretch = false, espThroughWalls = false;
    public static boolean hudEnabled = true, coordinatesHud = true, fpsHud = true;
    public static boolean autoSprint = false;
    public static boolean showNametags = true, showHealth = true, showDistance = true;
    public static boolean chestEsp = true, bedEsp = true, furnaceEsp = true;
    public static int espDistance = 64;
    public static int espColorMode = 0;
    public static KeyBinding menuKey;
    private static Path configPath;

    @Override
    public void onInitializeClient() {
        configPath = FabricLoader.getInstance().getConfigDir().resolve("neirox-visual.properties");
        reloadConfig();
        WorldRenderEvents.AFTER_ENTITIES.register(NeiroxRenderer::render);
        HudRenderCallback.EVENT.register((matrices, tickDelta) -> NeiroxHud.render(matrices));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.neirox_visual.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_0, "category.neirox_visual"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (autoSprint && client.player != null && client.options.keyForward.isPressed()
                && !client.options.keySneak.isPressed()) {
                client.player.setSprinting(true);
            }
            while (menuKey.wasPressed()) {
                if (client.currentScreen instanceof VisualScreen) client.openScreen(null);
                else if (client.currentScreen == null) client.openScreen(new VisualScreen());
            }
        });
    }

    public static void saveConfig() {
        Properties p = new Properties();
        p.setProperty("fpsBoost", Boolean.toString(fpsBoost));
        p.setProperty("playerEsp", Boolean.toString(playerEsp));
        p.setProperty("mobEsp", Boolean.toString(mobEsp));
        p.setProperty("blockEsp", Boolean.toString(blockEsp));
        p.setProperty("motionBlur", Boolean.toString(motionBlur));
        p.setProperty("worldStretch", Boolean.toString(worldStretch));
        p.setProperty("espThroughWalls", Boolean.toString(espThroughWalls));
        p.setProperty("hudEnabled", Boolean.toString(hudEnabled));
        p.setProperty("coordinatesHud", Boolean.toString(coordinatesHud));
        p.setProperty("fpsHud", Boolean.toString(fpsHud));
        p.setProperty("autoSprint", Boolean.toString(autoSprint));
        p.setProperty("showNametags", Boolean.toString(showNametags));
        p.setProperty("showHealth", Boolean.toString(showHealth));
        p.setProperty("showDistance", Boolean.toString(showDistance));
        p.setProperty("chestEsp", Boolean.toString(chestEsp));
        p.setProperty("bedEsp", Boolean.toString(bedEsp));
        p.setProperty("furnaceEsp", Boolean.toString(furnaceEsp));
        p.setProperty("espDistance", Integer.toString(espDistance));
        p.setProperty("espColorMode", Integer.toString(espColorMode));
        try (OutputStream out = Files.newOutputStream(configPath)) {
            p.store(out, "NEIROX VISUAL settings");
        } catch (Exception e) {
            System.err.println("[NEIROX] Could not save config: " + e.getMessage());
        }
    }

    public static void reloadConfig() {
        if (configPath == null || !Files.exists(configPath)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(configPath)) {
            p.load(in);
            fpsBoost = Boolean.parseBoolean(p.getProperty("fpsBoost", "false"));
            playerEsp = Boolean.parseBoolean(p.getProperty("playerEsp", "false"));
            mobEsp = Boolean.parseBoolean(p.getProperty("mobEsp", "false"));
            blockEsp = Boolean.parseBoolean(p.getProperty("blockEsp", "false"));
            motionBlur = Boolean.parseBoolean(p.getProperty("motionBlur", "false"));
            worldStretch = Boolean.parseBoolean(p.getProperty("worldStretch", "false"));
            espThroughWalls = Boolean.parseBoolean(p.getProperty("espThroughWalls", "false"));
            hudEnabled = Boolean.parseBoolean(p.getProperty("hudEnabled", "true"));
            coordinatesHud = Boolean.parseBoolean(p.getProperty("coordinatesHud", "true"));
            fpsHud = Boolean.parseBoolean(p.getProperty("fpsHud", "true"));
            autoSprint = Boolean.parseBoolean(p.getProperty("autoSprint", "false"));
            showNametags = Boolean.parseBoolean(p.getProperty("showNametags", "true"));
            showHealth = Boolean.parseBoolean(p.getProperty("showHealth", "true"));
            showDistance = Boolean.parseBoolean(p.getProperty("showDistance", "true"));
            chestEsp = Boolean.parseBoolean(p.getProperty("chestEsp", "true"));
            bedEsp = Boolean.parseBoolean(p.getProperty("bedEsp", "true"));
            furnaceEsp = Boolean.parseBoolean(p.getProperty("furnaceEsp", "true"));
            espDistance = Math.max(8, Math.min(256, Integer.parseInt(p.getProperty("espDistance", "64"))));
            espColorMode = Math.floorMod(Integer.parseInt(p.getProperty("espColorMode", "0")), 3);
        } catch (Exception e) {
            System.err.println("[NEIROX] Could not load config: " + e.getMessage());
        }
    }

    public static void toggleFpsBoost() {
        fpsBoost = !fpsBoost;
        saveConfig();
    }
}