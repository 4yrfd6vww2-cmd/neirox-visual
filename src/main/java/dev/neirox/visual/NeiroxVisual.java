package dev.neirox.visual;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class NeiroxVisual implements ClientModInitializer {
    public static boolean fpsBoost = false;
    public static boolean playerEsp = true;
    public static boolean mobEsp = false;
    public static boolean motionBlur = false;
    public static boolean worldStretch = false;
    public static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.neirox_visual.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_0, "category.neirox_visual"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen instanceof VisualScreen) {
                    client.openScreen(null);
                } else if (client.currentScreen == null) {
                    client.openScreen(new VisualScreen());
                }
            }
        });
    }

    public static void toggleFpsBoost() {
        fpsBoost = !fpsBoost;
    }
}
