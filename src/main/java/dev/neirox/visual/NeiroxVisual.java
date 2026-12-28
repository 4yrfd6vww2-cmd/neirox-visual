package dev.neirox.visual;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class NeiroxVisual implements ClientModInitializer {
    public static boolean menuOpen = false;
    public static boolean fpsBoost = false;
    public static boolean playerEsp = true;
    public static boolean mobEsp = false;
    public static boolean motionBlur = false;
    public static boolean worldStretch = false;
    public static KeyBinding menuKey;

    @Override public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.neirox_visual.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_0, "category.neirox_visual"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                menuOpen = !menuOpen;
                if (client.currentScreen == null && menuOpen) client.setScreen(new VisualScreen());
                else if (client.currentScreen instanceof VisualScreen) client.setScreen(null);
            }
            if (client.currentScreen == null && menuOpen) client.setScreen(new VisualScreen());
            if (client.currentScreen != null && !(client.currentScreen instanceof VisualScreen)) menuOpen = false;
        });
    }

    public static void toggleFpsBoost() {
        fpsBoost = !fpsBoost;
    }
}
