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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

public class NeiroxVisual implements ClientModInitializer {
    public static boolean fpsBoost = false, playerEsp = false, mobEsp = false, blockEsp = false, blockOverlay = false;
    public static boolean motionBlur = false, worldStretch = false, espThroughWalls = false;
    public static int motionBlurStrength = 50;
    public static boolean hitParticles = true, hitSound = false, killEffect = true, hitRange = false;
    public static int hitCounter = 0, hitRangeRadius = 4, hitColorMode = 0;
    public static boolean trails = false, jumpCircles = false, swordSlash = false, customHandAnimation = false, trajectoryPreview = false;
    public static boolean sakuraWeather = false, neonRain = false;
    public static boolean watermarkHud = true, armorHud = true, potionHud = true, saturationHud = false, totemHud = true;
    public static boolean inventoryHud = false, keystrokesHud = false, lowHpHud = true, targetHud = true, cooldownHud = true, tntTimerHud = true;
    public static int hudOffsetX = 0, hudOffsetY = 0;
    public static float hudScale = 1.0F;
    public static boolean hudEnabled = true, coordinatesHud = true, fpsHud = true;
    public static boolean autoSprint = false, omniSprint = false, autoEat = false, autoRespawn = false, autoPotion = false, autoTotem = false, reduceParticles = false, fullbright = false, noHurtCamera = false;
    private static boolean autoEatActive = false, autoEatWasUsing = false;
    private static int autoEatPreviousSlot = -1, autoEatDelay = 0, autoRespawnTicks = 0, autoPotionCooldown = 0, autoPotionRestoreTicks = 0, autoPotionPreviousSlot = -1;
    private static int autoTotemSourceSlot = -1;
    private static boolean autoTotemWaitingForUse = false;
    private static double fullbrightRestoreGamma = 1.0;
    private static boolean fullbrightApplied = false;
    private static boolean fullbrightRestorePending = false;
    public static boolean showNametags = true, showHealth = true, showDistance = true;
    public static boolean chestEsp = true, bedEsp = true, furnaceEsp = true;
    public static int espDistance = 64;
    public static int espColorMode = 0;
    public static KeyBinding menuKey, zoomKey;
    public static float zoomProgress = 0.0F;
    public static final String[] BIND_NAMES = {"PLAYER ESP", "MOB ESP", "BLOCK ESP", "BLOCK OVERLAY", "MOTION BLUR", "HIT PARTICLES", "HIT SOUND", "KILL EFFECT", "HIT RANGE", "PLAYER TRAILS", "JUMP CIRCLES", "SWORD SLASH", "SAKURA WEATHER", "NEON RAIN", "AUTO SPRINT", "OMNI SPRINT", "AUTO EAT", "AUTO POTION", "AUTO RESPAWN", "FULLBRIGHT", "NO HURT CAMERA", "REDUCE PARTICLES", "HUD", "WATERMARK", "ARMOR HUD", "POTION HUD", "SATURATION", "TOTEM HUD", "INVENTORY HUD", "KEYSTROKES", "LOW HP ALERT", "TARGET HUD", "COOLDOWN HUD", "TNT TIMER", "LEAVE SERVER", "FAST SWAP", "ELYTRA SWAP", "TRAJECTORY PREVIEW", "AUTO TOTEM"};
    public static final int[] bindKeys = new int[BIND_NAMES.length];
    private static final boolean[] bindWasDown = new boolean[BIND_NAMES.length];
    private static Path configPath;
    private static Path cfgDirectory;

    @Override
    public void onInitializeClient() {
        configPath = FabricLoader.getInstance().getConfigDir().resolve("neirox-visual.properties");
        cfgDirectory = FabricLoader.getInstance().getGameDir().resolve("cfg");
        reloadConfig();
        WorldRenderEvents.AFTER_ENTITIES.register(NeiroxRenderer::render);
        NeiroxMotionBlur.register();
        NeiroxCombatEffects.register();
        NeiroxMotionEffects.register();
        NeiroxTrajectoryPreview.register();
        HudRenderCallback.EVENT.register((matrices, tickDelta) -> NeiroxHud.render(matrices));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.neirox_visual.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_Z, "category.neirox_visual"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.neirox_visual.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_0, "category.neirox_visual"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            NeiroxCombatEffects.tick(client);
            NeiroxMotionEffects.tick(client);
            NeiroxAtmosphereEffects.tick(client);
            tickAutoEat(client);
            tickAutoRespawn(client);
            tickAutoPotion(client);
            tickAutoTotem(client);
            tickFeatureBinds(client);
            float zoomTarget = zoomKey.isPressed() ? 1.0F : 0.0F;
            zoomProgress += (zoomTarget - zoomProgress) * 0.28F;
            if (Math.abs(zoomTarget - zoomProgress) < 0.002F) zoomProgress = zoomTarget;
            if (autoSprint && client.player != null && client.options.keyForward.isPressed()
                && !client.options.keySneak.isPressed()) client.player.setSprinting(true);
            if (omniSprint && client.player != null && !client.options.keySneak.isPressed()
                && (client.options.keyForward.isPressed() || client.options.keyBack.isPressed()
                    || client.options.keyLeft.isPressed() || client.options.keyRight.isPressed())) {
                client.player.setSprinting(true);
            }
            if (fullbright && !fullbrightApplied) {
                if (!fullbrightRestorePending) fullbrightRestoreGamma = client.options.gamma;
                client.options.gamma = 16.0;
                fullbrightApplied = true;
                fullbrightRestorePending = false;
                saveConfig();
            } else if (!fullbright && fullbrightApplied) {
                client.options.gamma = fullbrightRestoreGamma;
                fullbrightApplied = false;
                client.options.write();
            } else if (fullbright) {
                client.options.gamma = 16.0;
            }
            while (menuKey.wasPressed()) {
                if (client.currentScreen instanceof VisualScreen) client.openScreen(null);
                else if (client.currentScreen == null) client.openScreen(new VisualScreen());
            }
        });
    }

    private static Properties captureSettings() {
        Properties p = new Properties();
        for (int i = 0; i < bindKeys.length; i++) p.setProperty("bind." + i, Integer.toString(bindKeys[i]));
        p.setProperty("fpsBoost", Boolean.toString(fpsBoost));
        p.setProperty("playerEsp", Boolean.toString(playerEsp));
        p.setProperty("mobEsp", Boolean.toString(mobEsp));
        p.setProperty("blockEsp", Boolean.toString(blockEsp));
        p.setProperty("blockOverlay", Boolean.toString(blockOverlay));
        p.setProperty("motionBlur", Boolean.toString(motionBlur));
        p.setProperty("motionBlurStrength", Integer.toString(motionBlurStrength));
        p.setProperty("hitParticles", Boolean.toString(hitParticles));
        p.setProperty("hitSound", Boolean.toString(hitSound));
        p.setProperty("killEffect", Boolean.toString(killEffect));
        p.setProperty("hitRange", Boolean.toString(hitRange));
        p.setProperty("hitRangeRadius", Integer.toString(hitRangeRadius));
        p.setProperty("hitColorMode", Integer.toString(hitColorMode));
        p.setProperty("trails", Boolean.toString(trails));
        p.setProperty("jumpCircles", Boolean.toString(jumpCircles));
        p.setProperty("swordSlash", Boolean.toString(swordSlash));
        p.setProperty("sakuraWeather", Boolean.toString(sakuraWeather));
        p.setProperty("neonRain", Boolean.toString(neonRain));
        p.setProperty("customHandAnimation", Boolean.toString(customHandAnimation));
        p.setProperty("trajectoryPreview", Boolean.toString(trajectoryPreview));
        p.setProperty("watermarkHud", Boolean.toString(watermarkHud));
        p.setProperty("armorHud", Boolean.toString(armorHud));
        p.setProperty("potionHud", Boolean.toString(potionHud));
        p.setProperty("saturationHud", Boolean.toString(saturationHud));
        p.setProperty("totemHud", Boolean.toString(totemHud));
        p.setProperty("inventoryHud", Boolean.toString(inventoryHud));
        p.setProperty("keystrokesHud", Boolean.toString(keystrokesHud));
        p.setProperty("lowHpHud", Boolean.toString(lowHpHud));
        p.setProperty("targetHud", Boolean.toString(targetHud));
        p.setProperty("cooldownHud", Boolean.toString(cooldownHud));
        p.setProperty("tntTimerHud", Boolean.toString(tntTimerHud));
        p.setProperty("hudOffsetX", Integer.toString(hudOffsetX));
        p.setProperty("hudOffsetY", Integer.toString(hudOffsetY));
        p.setProperty("hudScale", Float.toString(hudScale));
        p.setProperty("worldStretch", Boolean.toString(worldStretch));
        p.setProperty("espThroughWalls", Boolean.toString(espThroughWalls));
        p.setProperty("hudEnabled", Boolean.toString(hudEnabled));
        p.setProperty("coordinatesHud", Boolean.toString(coordinatesHud));
        p.setProperty("fpsHud", Boolean.toString(fpsHud));
        p.setProperty("autoSprint", Boolean.toString(autoSprint));
        p.setProperty("omniSprint", Boolean.toString(omniSprint));
        p.setProperty("autoEat", Boolean.toString(autoEat));
        p.setProperty("autoRespawn", Boolean.toString(autoRespawn));
        p.setProperty("autoPotion", Boolean.toString(autoPotion));
        p.setProperty("autoTotem", Boolean.toString(autoTotem));
        p.setProperty("reduceParticles", Boolean.toString(reduceParticles));
        p.setProperty("fullbright", Boolean.toString(fullbright));
        p.setProperty("noHurtCamera", Boolean.toString(noHurtCamera));
        p.setProperty("fullbrightRestoreGamma", Double.toString(fullbrightRestoreGamma));
        p.setProperty("showNametags", Boolean.toString(showNametags));
        p.setProperty("showHealth", Boolean.toString(showHealth));
        p.setProperty("showDistance", Boolean.toString(showDistance));
        p.setProperty("chestEsp", Boolean.toString(chestEsp));
        p.setProperty("bedEsp", Boolean.toString(bedEsp));
        p.setProperty("furnaceEsp", Boolean.toString(furnaceEsp));
        p.setProperty("espDistance", Integer.toString(espDistance));
        p.setProperty("espColorMode", Integer.toString(espColorMode));
        return p;
    }

    private static void applySettings(Properties p) {
        for (int i = 0; i < bindKeys.length; i++) bindKeys[i] = Math.max(0, Math.min(GLFW.GLFW_KEY_LAST, Integer.parseInt(p.getProperty("bind." + i, "0"))));
        fpsBoost = Boolean.parseBoolean(p.getProperty("fpsBoost", "false"));
        playerEsp = Boolean.parseBoolean(p.getProperty("playerEsp", "false"));
        mobEsp = Boolean.parseBoolean(p.getProperty("mobEsp", "false"));
        blockEsp = Boolean.parseBoolean(p.getProperty("blockEsp", "false"));
        blockOverlay = Boolean.parseBoolean(p.getProperty("blockOverlay", "false"));
        motionBlur = Boolean.parseBoolean(p.getProperty("motionBlur", "false"));
        motionBlurStrength = Math.max(0, Math.min(90, Integer.parseInt(p.getProperty("motionBlurStrength", "50"))));
        hitParticles = Boolean.parseBoolean(p.getProperty("hitParticles", "true"));
        hitSound = Boolean.parseBoolean(p.getProperty("hitSound", "false"));
        killEffect = Boolean.parseBoolean(p.getProperty("killEffect", "true"));
        hitRange = Boolean.parseBoolean(p.getProperty("hitRange", "false"));
        hitRangeRadius = Math.max(2, Math.min(8, Integer.parseInt(p.getProperty("hitRangeRadius", "4"))));
        hitColorMode = Math.floorMod(Integer.parseInt(p.getProperty("hitColorMode", "0")), 3);
        trails = Boolean.parseBoolean(p.getProperty("trails", "false"));
        jumpCircles = Boolean.parseBoolean(p.getProperty("jumpCircles", "false"));
        swordSlash = Boolean.parseBoolean(p.getProperty("swordSlash", "false"));
        sakuraWeather = Boolean.parseBoolean(p.getProperty("sakuraWeather", "false"));
        neonRain = Boolean.parseBoolean(p.getProperty("neonRain", "false"));
        customHandAnimation = Boolean.parseBoolean(p.getProperty("customHandAnimation", "false"));
        trajectoryPreview = Boolean.parseBoolean(p.getProperty("trajectoryPreview", "false"));
        watermarkHud = Boolean.parseBoolean(p.getProperty("watermarkHud", "true"));
        armorHud = Boolean.parseBoolean(p.getProperty("armorHud", "true"));
        potionHud = Boolean.parseBoolean(p.getProperty("potionHud", "true"));
        saturationHud = Boolean.parseBoolean(p.getProperty("saturationHud", "false"));
        totemHud = Boolean.parseBoolean(p.getProperty("totemHud", "true"));
        inventoryHud = Boolean.parseBoolean(p.getProperty("inventoryHud", "false"));
        keystrokesHud = Boolean.parseBoolean(p.getProperty("keystrokesHud", "false"));
        lowHpHud = Boolean.parseBoolean(p.getProperty("lowHpHud", "true"));
        targetHud = Boolean.parseBoolean(p.getProperty("targetHud", "true"));
        cooldownHud = Boolean.parseBoolean(p.getProperty("cooldownHud", "true"));
        tntTimerHud = Boolean.parseBoolean(p.getProperty("tntTimerHud", "true"));
        hudOffsetX = Math.max(-500, Math.min(500, Integer.parseInt(p.getProperty("hudOffsetX", "0"))));
        hudOffsetY = Math.max(-300, Math.min(300, Integer.parseInt(p.getProperty("hudOffsetY", "0"))));
        hudScale = Math.max(0.75F, Math.min(1.5F, Float.parseFloat(p.getProperty("hudScale", "1.0"))));
        worldStretch = Boolean.parseBoolean(p.getProperty("worldStretch", "false"));
        espThroughWalls = Boolean.parseBoolean(p.getProperty("espThroughWalls", "false"));
        hudEnabled = Boolean.parseBoolean(p.getProperty("hudEnabled", "true"));
        coordinatesHud = Boolean.parseBoolean(p.getProperty("coordinatesHud", "true"));
        fpsHud = Boolean.parseBoolean(p.getProperty("fpsHud", "true"));
        autoSprint = Boolean.parseBoolean(p.getProperty("autoSprint", "false"));
        omniSprint = Boolean.parseBoolean(p.getProperty("omniSprint", "false"));
        autoEat = Boolean.parseBoolean(p.getProperty("autoEat", "false"));
        autoRespawn = Boolean.parseBoolean(p.getProperty("autoRespawn", "false"));
        autoPotion = Boolean.parseBoolean(p.getProperty("autoPotion", "false"));
        autoTotem = Boolean.parseBoolean(p.getProperty("autoTotem", "false"));
        reduceParticles = Boolean.parseBoolean(p.getProperty("reduceParticles", "false"));
        fullbright = Boolean.parseBoolean(p.getProperty("fullbright", "false"));
        fullbrightRestorePending = fullbright;
        noHurtCamera = Boolean.parseBoolean(p.getProperty("noHurtCamera", "false"));
        fullbrightRestoreGamma = Math.max(0.0, Math.min(1.0, Double.parseDouble(p.getProperty("fullbrightRestoreGamma", "1.0"))));
        showNametags = Boolean.parseBoolean(p.getProperty("showNametags", "true"));
        showHealth = Boolean.parseBoolean(p.getProperty("showHealth", "true"));
        showDistance = Boolean.parseBoolean(p.getProperty("showDistance", "true"));
        chestEsp = Boolean.parseBoolean(p.getProperty("chestEsp", "true"));
        bedEsp = Boolean.parseBoolean(p.getProperty("bedEsp", "true"));
        furnaceEsp = Boolean.parseBoolean(p.getProperty("furnaceEsp", "true"));
        espDistance = Math.max(8, Math.min(256, Integer.parseInt(p.getProperty("espDistance", "64"))));
        espColorMode = Math.floorMod(Integer.parseInt(p.getProperty("espColorMode", "0")), 3);
    }

    public static void saveConfig() {
        try (OutputStream out = Files.newOutputStream(configPath)) {
            captureSettings().store(out, "NEIROX VISUAL settings");
        } catch (Exception e) {
            System.err.println("[NEIROX] Could not save config: " + e.getMessage());
        }
    }

    public static void reloadConfig() {
        if (configPath == null || !Files.exists(configPath)) return;
        try (InputStream in = Files.newInputStream(configPath)) {
            Properties p = new Properties();
            p.load(in);
            applySettings(p);
        } catch (Exception e) {
            System.err.println("[NEIROX] Could not load config: " + e.getMessage());
        }
    }

    public static List<String> listCfgs() {
        try {
            Files.createDirectories(cfgDirectory);
            List<String> names = new ArrayList<>();
            try (java.util.stream.Stream<Path> files = Files.list(cfgDirectory)) {
                files.filter(Files::isRegularFile).filter(path -> path.getFileName().toString().endsWith(".cfg"))
                    .forEach(path -> names.add(path.getFileName().toString().substring(0,
                        path.getFileName().toString().length() - 4)));
            }
            Collections.sort(names, String.CASE_INSENSITIVE_ORDER);
            return names;
        } catch (Exception e) {
            System.err.println("[NEIROX] Could not list cfg files: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static String createCfg() {
        try {
            Files.createDirectories(cfgDirectory);
            int number = 1;
            String name;
            do { name = "CFG_" + number++; } while (Files.exists(cfgDirectory.resolve(name + ".cfg")));
            if (!saveCfg(name)) return null;
            return name;
        } catch (Exception e) {
            System.err.println("[NEIROX] Could not create cfg: " + e.getMessage());
            return null;
        }
    }

    public static boolean saveCfg(String name) {
        if (!isValidCfgName(name)) return false;
        try {
            Files.createDirectories(cfgDirectory);
            try (OutputStream out = Files.newOutputStream(cfgDirectory.resolve(name + ".cfg"))) {
                captureSettings().store(out, "NEIROX VISUAL profile: " + name);
            }
            return true;
        } catch (Exception e) {
            System.err.println("[NEIROX] Could not save cfg: " + e.getMessage());
            return false;
        }
    }

    public static boolean loadCfg(String name) {
        if (!isValidCfgName(name)) return false;
        Path file = cfgDirectory.resolve(name + ".cfg").normalize();
        if (!file.getParent().equals(cfgDirectory.normalize()) || !Files.isRegularFile(file)) return false;
        try (InputStream in = Files.newInputStream(file)) {
            Properties p = new Properties();
            p.load(in);
            applySettings(p);
            saveConfig();
            return true;
        } catch (Exception e) {
            System.err.println("[NEIROX] Could not load cfg: " + e.getMessage());
            return false;
        }
    }



    private static void tickAutoTotem(net.minecraft.client.MinecraftClient client) {
        if (client.player == null || client.world == null || client.interactionManager == null) return;
        net.minecraft.client.network.ClientPlayerEntity player = client.player;

        // Once the totem has activated, the offhand becomes empty. Restore the
        // item that was previously there from the exact inventory slot used.
        if (autoTotemWaitingForUse && player.getOffHandStack().getItem() != net.minecraft.item.Items.TOTEM_OF_UNDYING) {
            if (autoTotemSourceSlot >= 0) {
                int screenSlot = autoTotemSourceSlot < 9 ? 36 + autoTotemSourceSlot : autoTotemSourceSlot;
                client.interactionManager.clickSlot(player.playerScreenHandler.syncId, screenSlot, 40,
                    net.minecraft.screen.slot.SlotActionType.SWAP, player);
            }
            autoTotemWaitingForUse = false;
            autoTotemSourceSlot = -1;
            return;
        }

        if (!autoTotem || client.currentScreen != null || autoTotemWaitingForUse
            || player.getHealth() > 6.0F
            || player.getOffHandStack().getItem() == net.minecraft.item.Items.TOTEM_OF_UNDYING) return;

        for (int slot = 0; slot < player.inventory.main.size(); slot++) {
            net.minecraft.item.ItemStack stack = player.inventory.getStack(slot);
            if (stack.getItem() != net.minecraft.item.Items.TOTEM_OF_UNDYING) continue;
            int screenSlot = slot < 9 ? 36 + slot : slot;
            client.interactionManager.clickSlot(player.playerScreenHandler.syncId, screenSlot, 40,
                net.minecraft.screen.slot.SlotActionType.SWAP, player);
            autoTotemSourceSlot = slot;
            autoTotemWaitingForUse = true;
            break;
        }
    }

    private static void tickAutoPotion(net.minecraft.client.MinecraftClient client) {
        if (client.player == null || client.world == null || !autoPotion) {
            autoPotionCooldown = 0;
            autoPotionRestoreTicks = 0;
            autoPotionPreviousSlot = -1;
            return;
        }
        if (autoPotionCooldown > 0) autoPotionCooldown--;
        if (autoPotionRestoreTicks > 0 && --autoPotionRestoreTicks == 0) {
            if (autoPotionPreviousSlot >= 0) client.player.inventory.selectedSlot = autoPotionPreviousSlot;
            autoPotionPreviousSlot = -1;
        }
        if (autoPotionCooldown > 0 || autoPotionRestoreTicks > 0 || client.currentScreen != null
            || client.player.getHealth() > 8.0F || client.player.isUsingItem()
            || client.interactionManager == null) return;
        for (int slot = 0; slot < 9; slot++) {
            net.minecraft.item.ItemStack stack = client.player.inventory.getStack(slot);
            if (stack.getItem() != net.minecraft.item.Items.SPLASH_POTION) continue;
            boolean healing = net.minecraft.potion.PotionUtil.getPotion(stack).getEffects().stream()
                .anyMatch(effect -> effect.getEffectType() == net.minecraft.entity.effect.StatusEffects.INSTANT_HEALTH);
            if (!healing) continue;
            autoPotionPreviousSlot = client.player.inventory.selectedSlot;
            client.player.inventory.selectedSlot = slot;
            client.interactionManager.interactItem(client.player, client.world, net.minecraft.util.Hand.MAIN_HAND);
            client.player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
            autoPotionRestoreTicks = 4;
            autoPotionCooldown = 60;
            break;
        }
    }


    private static void tickFeatureBinds(net.minecraft.client.MinecraftClient client) {
        long handle = client.getWindow().getHandle();
        for (int i = 0; i < bindKeys.length; i++) {
            int key = bindKeys[i];
            boolean down = key > 0 && GLFW.glfwGetKey(handle, key) == GLFW.GLFW_PRESS;
            if (down && !bindWasDown[i] && client.currentScreen == null) {
                if (i == 34) {
                    if (client.world != null) client.disconnect();
                } else if (i == 35) {
                    fastSwap(client);
                } else if (i == 36) {
                    elytraSwap(client);
                } else {
                    toggleBoundFeature(i);
                    saveConfig();
                }
            }
            bindWasDown[i] = down;
        }
    }


    private static void fastSwap(net.minecraft.client.MinecraftClient client) {
        if (client.player == null || client.interactionManager == null) return;
        client.interactionManager.clickSlot(client.player.playerScreenHandler.syncId, 45,
            client.player.inventory.selectedSlot, net.minecraft.screen.slot.SlotActionType.SWAP, client.player);
    }

    private static void elytraSwap(net.minecraft.client.MinecraftClient client) {
        if (client.player == null || client.interactionManager == null) return;
        net.minecraft.entity.player.PlayerInventory inv = client.player.inventory;
        int selected = -1;
        for (int i = 0; i < 9; i++) {
            net.minecraft.item.Item item = inv.getStack(i).getItem();
            if (item == net.minecraft.item.Items.ELYTRA || item == net.minecraft.item.Items.DIAMOND_CHESTPLATE
                || item == net.minecraft.item.Items.NETHERITE_CHESTPLATE || item == net.minecraft.item.Items.IRON_CHESTPLATE
                || item == net.minecraft.item.Items.GOLDEN_CHESTPLATE || item == net.minecraft.item.Items.CHAINMAIL_CHESTPLATE
                || item == net.minecraft.item.Items.LEATHER_CHESTPLATE) { selected = i; break; }
        }
        if (selected >= 0) client.interactionManager.clickSlot(client.player.playerScreenHandler.syncId, 6,
            selected, net.minecraft.screen.slot.SlotActionType.SWAP, client.player);
    }

    public static void toggleBoundFeature(int i) {
        switch (i) {
            case 0: playerEsp = !playerEsp; break;
            case 1: mobEsp = !mobEsp; break;
            case 2: blockEsp = !blockEsp; break;
            case 3: blockOverlay = !blockOverlay; break;
            case 4: motionBlur = !motionBlur; break;
            case 5: hitParticles = !hitParticles; break;
            case 6: hitSound = !hitSound; break;
            case 7: killEffect = !killEffect; break;
            case 8: hitRange = !hitRange; break;
            case 9: trails = !trails; break;
            case 10: jumpCircles = !jumpCircles; break;
            case 11: swordSlash = !swordSlash; break;
            case 12: sakuraWeather = !sakuraWeather; break;
            case 13: neonRain = !neonRain; break;
            case 14: autoSprint = !autoSprint; break;
            case 15: omniSprint = !omniSprint; break;
            case 16: autoEat = !autoEat; break;
            case 17: autoPotion = !autoPotion; break;
            case 18: autoRespawn = !autoRespawn; break;
            case 19: fullbright = !fullbright; break;
            case 20: noHurtCamera = !noHurtCamera; break;
            case 21: reduceParticles = !reduceParticles; break;
            case 22: hudEnabled = !hudEnabled; break;
            case 23: watermarkHud = !watermarkHud; break;
            case 24: armorHud = !armorHud; break;
            case 25: potionHud = !potionHud; break;
            case 26: saturationHud = !saturationHud; break;
            case 27: totemHud = !totemHud; break;
            case 28: inventoryHud = !inventoryHud; break;
            case 29: keystrokesHud = !keystrokesHud; break;
            case 30: lowHpHud = !lowHpHud; break;
            case 31: targetHud = !targetHud; break;
            case 32: cooldownHud = !cooldownHud; break;
            case 33: tntTimerHud = !tntTimerHud; break;
            case 37: trajectoryPreview = !trajectoryPreview; break;
            case 38: autoTotem = !autoTotem; break;
            default: return;
        }
    }

    public static String keyName(int key) {
        if (key == 0) return "NONE";
        String name = GLFW.glfwGetKeyName(key, 0);
        return name == null ? "KEY " + key : name.toUpperCase(java.util.Locale.ROOT);
    }

    private static boolean isValidCfgName(String name) {
        return name != null && name.matches("[A-Za-z0-9_-]{1,32}");
    }

    private static void tickAutoRespawn(net.minecraft.client.MinecraftClient client) {
        if (!autoRespawn || client.player == null
            || !(client.currentScreen instanceof net.minecraft.client.gui.screen.DeathScreen)) {
            autoRespawnTicks = 0;
            return;
        }
        if (++autoRespawnTicks >= 20) {
            client.player.requestRespawn();
            client.openScreen(null);
            autoRespawnTicks = 0;
        }
    }

    private static void tickAutoEat(net.minecraft.client.MinecraftClient client) {
        if (client.player == null || client.world == null || !autoEat) {
            stopAutoEat(client);
            return;
        }
        if (autoEatDelay > 0) autoEatDelay--;
        net.minecraft.client.network.ClientPlayerEntity player = client.player;
        if (autoEatActive) {
            if (player.getHungerManager().getFoodLevel() >= 20 || client.currentScreen != null
                || (autoEatWasUsing && !player.isUsingItem())) {
                stopAutoEat(client);
                autoEatDelay = 8;
                return;
            }
            net.minecraft.item.ItemStack held = player.getMainHandStack();
            if (held.isEmpty() || !held.getItem().isFood()) {
                stopAutoEat(client);
                autoEatDelay = 8;
                return;
            }
            autoEatWasUsing = player.isUsingItem();
            client.options.keyUse.setPressed(true);
            return;
        }
        if (autoEatDelay > 0 || client.currentScreen != null
            || player.getHungerManager().getFoodLevel() > 16 || player.isUsingItem()
            || client.options.keyUse.isPressed()) return;
        for (int slot = 0; slot < 9; slot++) {
            net.minecraft.item.ItemStack stack = player.inventory.getStack(slot);
            if (!stack.isEmpty() && stack.getItem().isFood()) {
                autoEatPreviousSlot = player.inventory.selectedSlot;
                player.inventory.selectedSlot = slot;
                autoEatActive = true;
                autoEatWasUsing = false;
                client.options.keyUse.setPressed(true);
                return;
            }
        }
    }

    private static void stopAutoEat(net.minecraft.client.MinecraftClient client) {
        if (autoEatActive) {
            client.options.keyUse.setPressed(false);
            if (client.player != null && autoEatPreviousSlot >= 0)
                client.player.inventory.selectedSlot = autoEatPreviousSlot;
        }
        autoEatActive = false;
        autoEatWasUsing = false;
        autoEatPreviousSlot = -1;
    }

    public static void toggleFpsBoost() {
        fpsBoost = !fpsBoost;
        saveConfig();
    }
}