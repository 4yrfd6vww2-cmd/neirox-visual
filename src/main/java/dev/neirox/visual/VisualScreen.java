package dev.neirox.visual;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class VisualScreen extends Screen {
    private static final String[] TABS = {"ESP", "GAME", "VISUALS", "MOVEMENT", "PLAYER", "MISC", "CONFIG", "BIND"};
    private int activeTab = 0;
    private String selectedCfg;
    private int cfgPage = 0;
    private int bindPage = 0;
    private int listeningBind = -1;
    private int selectedBind = -1;
    private int scrollOffset = 0;
    private static final Map<String, Float> TOGGLE_ANIMATIONS = new HashMap<>();

    private static final class NeonButton extends ButtonWidget {
        private float hoverProgress = 0.0F;
        private long lastFrameNanos = System.nanoTime();

        NeonButton(int x, int y, int width, int height, LiteralText message, PressAction action) {
            super(x, y, width, height, message, action);
        }

        private static int blend(int from, int to, float amount) {
            amount = Math.max(0.0F, Math.min(1.0F, amount));
            int a = (from >>> 24) & 255, r = (from >>> 16) & 255;
            int g = (from >>> 8) & 255, b = from & 255;
            int ta = (to >>> 24) & 255, tr = (to >>> 16) & 255;
            int tg = (to >>> 8) & 255, tb = to & 255;
            int na = (int)(a + (ta - a) * amount);
            int nr = (int)(r + (tr - r) * amount);
            int ng = (int)(g + (tg - g) * amount);
            int nb = (int)(b + (tb - b) * amount);
            return (na << 24) | (nr << 16) | (ng << 8) | nb;
        }

        @Override
        public void renderButton(MatrixStack matrices, int mouseX, int mouseY, float delta) {
            long now = System.nanoTime();
            float frame = Math.min(0.05F, Math.max(0.0F, (now - lastFrameNanos) / 1000000000.0F));
            lastFrameNanos = now;
            boolean hover = mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
            float targetHover = hover && active ? 1.0F : 0.0F;
            hoverProgress += (targetHover - hoverProgress) * Math.min(1.0F, frame * 13.0F);
            String label = getMessage().getString();
            boolean toggle = label.endsWith("[ON]") || label.endsWith("[OFF]");
            boolean enabled = label.endsWith("[ON]");
            int background = blend(0xFF1D1926, 0xFF30243D, hoverProgress);
            if (!active) background = 0xFF15131B;
            fill(matrices, x, y, x + width, y + height, background);

            int accent = blend(0xFF51465C, enabled && toggle ? 0xFFCE8BFF : 0xFF76508F, toggle ? 1.0F : hoverProgress);
            if (!active) accent = 0xFF51465C;
            fill(matrices, x, y, x + 3, y + height, accent);
            if (hoverProgress > 0.01F) {
                int glow = blend(0x002D1C3B, 0x667B42A8, hoverProgress);
                fill(matrices, x + 3, y + height - 2, x + width, y + height, glow);
            }

            int color = !active ? 0xFF77717F : blend(0xFFE5DDED, 0xFFFFFFFF, hoverProgress);
            MinecraftClient client = MinecraftClient.getInstance();
            int textY = y + (height - 8) / 2;
            if (toggle) {
                String title = label.substring(0, label.length() - 6).trim();
                client.textRenderer.draw(matrices, title, x + 11, textY, color);
                int pillWidth = 38, pillX = x + width - pillWidth - 8;
                String animationKey = x + ":" + y + ":" + title;
                float target = enabled ? 1.0F : 0.0F;
                float current = TOGGLE_ANIMATIONS.containsKey(animationKey)
                    ? TOGGLE_ANIMATIONS.get(animationKey) : target;
                current += (target - current) * Math.min(1.0F, frame * 11.0F);
                TOGGLE_ANIMATIONS.put(animationKey, current);
                int pillColor = blend(0xFF302B36, 0xFF57377A, current);
                fill(matrices, pillX, y + 7, pillX + pillWidth, y + height - 7, pillColor);
                int knobX = pillX + 5 + Math.round(current * 20.0F);
                fill(matrices, knobX, y + height / 2 - 4, knobX + 8, y + height / 2 + 4,
                    blend(0xFF88818F, 0xFFE8C9FF, current));
                String state = enabled ? "ON" : "OFF";
                client.textRenderer.draw(matrices, state, pillX + 15, textY,
                    enabled ? 0xFFE8C9FF : 0xFFAAA3B0);
            } else {
                int textX = x + Math.max(10, (width - client.textRenderer.getWidth(getMessage())) / 2);
                client.textRenderer.draw(matrices, getMessage(), textX, textY, color);
            }
        }
    }

    protected VisualScreen() { super(new LiteralText("NEIROX VISUAL")); }

    @Override
    protected void init() {
        this.buttons.clear();
        this.children.clear();
        int panelX = width / 2 - 245, panelY = height / 2 - 175;
        int sideX = panelX + 12, tabY = panelY + 48;
        for (int i = 0; i < TABS.length; i++) {
            final int tab = i;
            addButton(new NeonButton(sideX, tabY + i * 31, 112, 25,
                new LiteralText((activeTab == i ? "> " : "  ") + TABS[i]),
                b -> { activeTab = tab; scrollOffset = 0; init(); }));
        }

        int x = panelX + 143, y = panelY + 54 - scrollOffset, w = 164, gap = 12;
        switch (activeTab) {
            case 0:
                option(x,y,w,"PLAYER ESP",NeiroxVisual.playerEsp,()->NeiroxVisual.playerEsp=!NeiroxVisual.playerEsp);
                option(x+w+gap,y,w,"MOB ESP",NeiroxVisual.mobEsp,()->NeiroxVisual.mobEsp=!NeiroxVisual.mobEsp);
                option(x,y+48,w,"BLOCK ESP",NeiroxVisual.blockEsp,()->NeiroxVisual.blockEsp=!NeiroxVisual.blockEsp);
                option(x+w+gap,y+48,w,"NAMETAGS",NeiroxVisual.showNametags,()->NeiroxVisual.showNametags=!NeiroxVisual.showNametags);
                option(x,y+96,w,"HEALTH DISPLAY",NeiroxVisual.showHealth,()->NeiroxVisual.showHealth=!NeiroxVisual.showHealth);
                option(x+w+gap,y+96,w,"DISTANCE",NeiroxVisual.showDistance,()->NeiroxVisual.showDistance=!NeiroxVisual.showDistance);
                option(x,y+144,w,"CHEST ESP",NeiroxVisual.chestEsp,()->NeiroxVisual.chestEsp=!NeiroxVisual.chestEsp);
                option(x+w+gap,y+144,w,"BED ESP",NeiroxVisual.bedEsp,()->NeiroxVisual.bedEsp=!NeiroxVisual.bedEsp);
                option(x,y+192,w,"FURNACE ESP",NeiroxVisual.furnaceEsp,()->NeiroxVisual.furnaceEsp=!NeiroxVisual.furnaceEsp);
                addButton(new NeonButton(x+w+gap,y+192,164,20,new LiteralText("RANGE: "+NeiroxVisual.espDistance+" BLOCKS"),
                    b->{NeiroxVisual.espDistance=NeiroxVisual.espDistance>=256?16:NeiroxVisual.espDistance+16;NeiroxVisual.saveConfig();init();}));
                String[] colors = {"PURPLE", "CYAN", "GREEN"};
                addButton(new NeonButton(x,y+220,340,20,new LiteralText("ESP COLOR: "+colors[NeiroxVisual.espColorMode]),
                    b->{NeiroxVisual.espColorMode=(NeiroxVisual.espColorMode+1)%3;NeiroxVisual.saveConfig();init();}));
                option(x,y+248,340,"ESP THROUGH WALLS",NeiroxVisual.espThroughWalls,()->NeiroxVisual.espThroughWalls=!NeiroxVisual.espThroughWalls);
                break;
            case 1:
                option(x,y,w,"FPS BOOST",NeiroxVisual.fpsBoost,NeiroxVisual::toggleFpsBoost);
                option(x+w+gap,y,w,"WORLD STRETCH",NeiroxVisual.worldStretch,()->NeiroxVisual.worldStretch=!NeiroxVisual.worldStretch);
                option(x,y+48,340,"BLOCK OVERLAY",NeiroxVisual.blockOverlay,()->NeiroxVisual.blockOverlay=!NeiroxVisual.blockOverlay);
                option(x,y+96,w,"SAKURA WEATHER",NeiroxVisual.sakuraWeather,()->NeiroxVisual.sakuraWeather=!NeiroxVisual.sakuraWeather);
                option(x+w+gap,y+96,w,"NEON RAIN",NeiroxVisual.neonRain,()->NeiroxVisual.neonRain=!NeiroxVisual.neonRain);
                break;
            case 2:
                option(x,y,w,"MOTION BLUR",NeiroxVisual.motionBlur,()->NeiroxVisual.motionBlur=!NeiroxVisual.motionBlur);
                addButton(new NeonButton(x+w+gap,y,164,36,
                    new LiteralText("INTENSITY: "+NeiroxVisual.motionBlurStrength+"%"),
                    b->{NeiroxVisual.motionBlurStrength=NeiroxVisual.motionBlurStrength>=90?0:NeiroxVisual.motionBlurStrength+10;NeiroxVisual.saveConfig();init();}));
                option(x,y+48,w,"HIT PARTICLES",NeiroxVisual.hitParticles,()->NeiroxVisual.hitParticles=!NeiroxVisual.hitParticles);
                option(x+w+gap,y+48,w,"HIT SOUND",NeiroxVisual.hitSound,()->NeiroxVisual.hitSound=!NeiroxVisual.hitSound);
                option(x,y+96,w,"KILL EFFECT",NeiroxVisual.killEffect,()->NeiroxVisual.killEffect=!NeiroxVisual.killEffect);
                option(x+w+gap,y+96,w,"HIT RANGE BUBBLE",NeiroxVisual.hitRange,()->NeiroxVisual.hitRange=!NeiroxVisual.hitRange);
                addButton(new NeonButton(x,y+144,340,26,new LiteralText("HIT RANGE: "+NeiroxVisual.hitRangeRadius+" BLOCKS"),
                    b->{NeiroxVisual.hitRangeRadius=NeiroxVisual.hitRangeRadius>=8?2:NeiroxVisual.hitRangeRadius+1;NeiroxVisual.saveConfig();init();}));
                String[] hitColors = {"PURPLE", "CYAN", "RED"};
                addButton(new NeonButton(x,y+176,340,26,new LiteralText("HIT COLOR: "+hitColors[NeiroxVisual.hitColorMode]),
                    b->{NeiroxVisual.hitColorMode=(NeiroxVisual.hitColorMode+1)%3;NeiroxVisual.saveConfig();init();}));
                option(x,y+208,w,"PLAYER TRAILS",NeiroxVisual.trails,()->NeiroxVisual.trails=!NeiroxVisual.trails);
                option(x+w+gap,y+208,w,"JUMP CIRCLES",NeiroxVisual.jumpCircles,()->NeiroxVisual.jumpCircles=!NeiroxVisual.jumpCircles);
                option(x,y+256,w,"SWORD SLASH",NeiroxVisual.swordSlash,()->NeiroxVisual.swordSlash=!NeiroxVisual.swordSlash);
                option(x+w+gap,y+256,w,"TRAJECTORY PREVIEW",NeiroxVisual.trajectoryPreview,()->NeiroxVisual.trajectoryPreview=!NeiroxVisual.trajectoryPreview);
                break;
            case 3:
                option(x,y,w,"AUTO SPRINT",NeiroxVisual.autoSprint,()->NeiroxVisual.autoSprint=!NeiroxVisual.autoSprint);
                option(x+w+gap,y,w,"OMNI SPRINT",NeiroxVisual.omniSprint,()->NeiroxVisual.omniSprint=!NeiroxVisual.omniSprint);
                option(x,y+48,w,"AUTO EAT",NeiroxVisual.autoEat,()->NeiroxVisual.autoEat=!NeiroxVisual.autoEat);
                option(x+w+gap,y+48,w,"AUTO POTION",NeiroxVisual.autoPotion,()->NeiroxVisual.autoPotion=!NeiroxVisual.autoPotion);
                option(x,y+96,w,"AUTO RESPAWN",NeiroxVisual.autoRespawn,()->NeiroxVisual.autoRespawn=!NeiroxVisual.autoRespawn);
                option(x+w+gap,y+96,w,"AUTO TOTEM",NeiroxVisual.autoTotem,()->NeiroxVisual.autoTotem=!NeiroxVisual.autoTotem);
                break;
            case 5:
                option(x,y,w,"REDUCE PARTICLES",NeiroxVisual.reduceParticles,()->NeiroxVisual.reduceParticles=!NeiroxVisual.reduceParticles);
                option(x+w+gap,y,w,"FULLBRIGHT",NeiroxVisual.fullbright,()->NeiroxVisual.fullbright=!NeiroxVisual.fullbright);
                option(x,y+48,w,"NO HURT CAMERA",NeiroxVisual.noHurtCamera,()->NeiroxVisual.noHurtCamera=!NeiroxVisual.noHurtCamera);
                addButton(new NeonButton(x,y+96,340,28,new LiteralText("OPEN CONFIG PROFILES"),b->{activeTab=6;scrollOffset=0;init();}));
                addButton(new NeonButton(x,y+136,340,28,new LiteralText("SAVE SETTINGS"),b->NeiroxVisual.saveConfig()));
                option(x,y+176,w,"INVENTORY HUD",NeiroxVisual.inventoryHud,()->NeiroxVisual.inventoryHud=!NeiroxVisual.inventoryHud);
                option(x+w+gap,y+176,w,"KEYSTROKES",NeiroxVisual.keystrokesHud,()->NeiroxVisual.keystrokesHud=!NeiroxVisual.keystrokesHud);
                option(x,y+224,w,"LOW HP ALERT",NeiroxVisual.lowHpHud,()->NeiroxVisual.lowHpHud=!NeiroxVisual.lowHpHud);
                option(x+w+gap,y+224,w,"TARGET HUD",NeiroxVisual.targetHud,()->NeiroxVisual.targetHud=!NeiroxVisual.targetHud);
                option(x,y+272,w,"ITEM COOLDOWN HUD",NeiroxVisual.cooldownHud,()->NeiroxVisual.cooldownHud=!NeiroxVisual.cooldownHud);
                option(x+w+gap,y+272,w,"TNT TIMER HUD",NeiroxVisual.tntTimerHud,()->NeiroxVisual.tntTimerHud=!NeiroxVisual.tntTimerHud);
                break;
            case 4:
                option(x,y,w,"HUD",NeiroxVisual.hudEnabled,()->NeiroxVisual.hudEnabled=!NeiroxVisual.hudEnabled);
                option(x+w+gap,y,w,"FPS COUNTER",NeiroxVisual.fpsHud,()->NeiroxVisual.fpsHud=!NeiroxVisual.fpsHud);
                option(x,y+48,w,"COORDINATES",NeiroxVisual.coordinatesHud,()->NeiroxVisual.coordinatesHud=!NeiroxVisual.coordinatesHud);
                option(x+w+gap,y+48,w,"NAMETAGS",NeiroxVisual.showNametags,()->NeiroxVisual.showNametags=!NeiroxVisual.showNametags);
                option(x,y+96,w,"HEALTH INFO",NeiroxVisual.showHealth,()->NeiroxVisual.showHealth=!NeiroxVisual.showHealth);
                option(x+w+gap,y+96,w,"DISTANCE INFO",NeiroxVisual.showDistance,()->NeiroxVisual.showDistance=!NeiroxVisual.showDistance);
                option(x,y+144,w,"WATERMARK",NeiroxVisual.watermarkHud,()->NeiroxVisual.watermarkHud=!NeiroxVisual.watermarkHud);
                option(x+w+gap,y+144,w,"ARMOR HUD",NeiroxVisual.armorHud,()->NeiroxVisual.armorHud=!NeiroxVisual.armorHud);
                option(x,y+192,w,"POTION HUD",NeiroxVisual.potionHud,()->NeiroxVisual.potionHud=!NeiroxVisual.potionHud);
                option(x+w+gap,y+192,w,"SATURATION",NeiroxVisual.saturationHud,()->NeiroxVisual.saturationHud=!NeiroxVisual.saturationHud);
                option(x,y+240,w,"TOTEM COUNTER",NeiroxVisual.totemHud,()->NeiroxVisual.totemHud=!NeiroxVisual.totemHud);
                addButton(new NeonButton(x+w+gap,y+240,w,36,new LiteralText("EDIT HUD"),
                    b->this.client.openScreen(new HudEditorScreen())));
                break;
            case 6:
                cfgControls(x,y);
                break;
            case 7:
                bindControls(x,y);
                break;
            default:
                break;
        }
        addButton(new NeonButton(panelX+390,panelY+8,92,22,new LiteralText("CLOSE"),b->this.client.openScreen(null)));
    }

    private void bindControls(int x, int y) {
        int pageSize = 12;
        int pages = (NeiroxVisual.BIND_NAMES.length + pageSize - 1) / pageSize;
        bindPage = Math.max(0, Math.min(bindPage, pages - 1));
        for (int local = 0; local < pageSize; local++) {
            final int index = bindPage * pageSize + local;
            if (index >= NeiroxVisual.BIND_NAMES.length) break;
            int col = local % 2, row = local / 2;
            int bx = x + col * 176, by = y + row * 39;
            String caption = NeiroxVisual.BIND_NAMES[index] + " : " + (listeningBind == index ? "PRESS KEY..." : NeiroxVisual.keyName(NeiroxVisual.bindKeys[index]));
            addButton(new NeonButton(bx, by, 164, 33, new LiteralText(caption), b -> { listeningBind = index; selectedBind = index; init(); }));
        }
        addButton(new NeonButton(x, y + 239, 164, 23, new LiteralText("PREVIOUS"), b -> { bindPage = Math.max(0, bindPage - 1); listeningBind = -1; init(); }));
        addButton(new NeonButton(x + 176, y + 239, 164, 23, new LiteralText("NEXT"), b -> { bindPage = Math.min(pages - 1, bindPage + 1); listeningBind = -1; init(); }));
        addButton(new NeonButton(x, y + 267, 340, 23, new LiteralText("CLEAR SELECTED BIND"), b -> { if (selectedBind >= 0) { NeiroxVisual.bindKeys[selectedBind] = 0; NeiroxVisual.saveConfig(); listeningBind = -1; selectedBind = -1; init(); } }));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        int panelX = width / 2 - 245;
        int panelY = height / 2 - 175;
        int contentLeft = panelX + 136;
        int contentRight = panelX + 478;
        int contentTop = panelY + 42;
        int contentBottom = panelY + 330;
        if (mouseX < contentLeft || mouseX > contentRight || mouseY < contentTop || mouseY > contentBottom) {
            return super.mouseScrolled(mouseX, mouseY, amount);
        }

        // Keep the content area scrollable on every tab that extends below its viewport.
        int maxScroll;
        switch (activeTab) {
            case 2: maxScroll = 24; break; // Visual effects
            case 5: maxScroll = 38; break; // Misc + HUD widgets
            case 7: maxScroll = 24; break; // Keybind list
            default: maxScroll = 0; break;
        }
        if (maxScroll == 0) return true;
        int previous = scrollOffset;
        scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int)Math.signum(amount) * 24));
        if (previous != scrollOffset) init();
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (listeningBind >= 0) {
            NeiroxVisual.bindKeys[listeningBind] = keyCode == 256 ? 0 : keyCode;
            NeiroxVisual.saveConfig();
            selectedBind = listeningBind;
            listeningBind = -1;
            init();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void cfgControls(int x, int y) {
        List<String> cfgs = NeiroxVisual.listCfgs();
        int pageCount = Math.max(1, (cfgs.size() + 3) / 4);
        cfgPage = Math.max(0, Math.min(cfgPage, pageCount - 1));
        if (selectedCfg == null && !cfgs.isEmpty()) selectedCfg = cfgs.get(0);
        int start = cfgPage * 4;
        int visible = Math.min(4, Math.max(0, cfgs.size() - start));
        for (int i = 0; i < visible; i++) {
            String name = cfgs.get(start + i);
            addButton(new NeonButton(x, y + i * 25, 340, 22,
                new LiteralText((name.equals(selectedCfg) ? "> " : "  ") + name),
                b -> { selectedCfg = name; init(); }));
        }
        int navY = y + 104;
        addButton(new NeonButton(x, navY, 164, 22, new LiteralText("< PREVIOUS"),
            b -> { cfgPage = Math.max(0, cfgPage - 1); init(); }));
        addButton(new NeonButton(x + 176, navY, 164, 22, new LiteralText("NEXT >"),
            b -> { cfgPage = Math.min(pageCount - 1, cfgPage + 1); init(); }));
        int actionY = y + 133;
        addButton(new NeonButton(x, actionY, 164, 27, new LiteralText("CREATE CFG"),
            b -> { String created = NeiroxVisual.createCfg(); if (created != null) { selectedCfg = created; cfgPage = Math.max(0, (NeiroxVisual.listCfgs().size() - 1) / 4); } init(); }));
        addButton(new NeonButton(x + 176, actionY, 164, 27, new LiteralText("SAVE SELECTED"),
            b -> { if (selectedCfg != null) NeiroxVisual.saveCfg(selectedCfg); init(); }));
        addButton(new NeonButton(x, actionY + 35, 164, 27, new LiteralText("LOAD SELECTED"),
            b -> { if (selectedCfg != null) { NeiroxVisual.loadCfg(selectedCfg); init(); } }));
        addButton(new NeonButton(x + 176, actionY + 35, 164, 27, new LiteralText("SAVE SETTINGS"),
            b -> NeiroxVisual.saveConfig()));
        addButton(new NeonButton(x, actionY + 70, 340, 24, new LiteralText("PROFILE FOLDER: .minecraft/cfg"),
            b -> {})).active = false;
    }

    private void option(int x,int y,int w,String name,boolean enabled,Runnable action) {
        addButton(new NeonButton(x,y,w,36,new LiteralText(name+"  ["+(enabled?"ON":"OFF")+"]"),
            b->{action.run();NeiroxVisual.saveConfig();init();}));
    }

    @Override
    public void render(MatrixStack matrices,int mouseX,int mouseY,float delta) {
        renderBackground(matrices);
        int x=width/2-245,y=height/2-175,right=x+490,bottom=y+350;
        fill(matrices,0,0,width,height,0x6605000B);
        fill(matrices,x-2,y-2,right+2,bottom+2,0xFF8A45C8);
        fill(matrices,x,y,right,bottom,0xF20D0D13);
        fill(matrices,x+2,y+42,x+128,bottom-2,0xFF121019);
        fill(matrices,x+132,y+42,right-2,bottom-2,0xFF100E16);
        fill(matrices,x+132,y+41,right-2,y+42,0xFF6D3B91);
        fill(matrices,x+1,y+1,right-1,y+39,0xFF17131F);
        fill(matrices,x+130,y+42,x+131,bottom-12,0xFF30213F);
        textRenderer.draw(matrices,"NEIROX",x+16,y+10,0xFFFFFFFF);
        textRenderer.draw(matrices,"VISUAL",x+75,y+10,0xFFB36BFF);
        fill(matrices,right-92,y+13,right-82,y+23,0xFFB36BFF);
        textRenderer.draw(matrices,"ACTIVE",right-76,y+15,0xFFBFA6D6);
        textRenderer.draw(matrices,TABS[activeTab],x+145,y+17,0xFFB36BFF);
        fill(matrices,x+142,y+32,right-12,y+33,0xFF292033);
        if (activeTab == 6) {
            textRenderer.draw(matrices,"SAVED PROFILES",x+143,y+38,0xFFB36BFF);
            if (NeiroxVisual.listCfgs().isEmpty()) textRenderer.draw(matrices,"No profiles yet - press SAVE CFG",x+143,y+82,0xFF9995A3);
        }
        textRenderer.draw(matrices,"MINECRAFT 1.16.5  |  CLIENT",x+16,bottom-17,0xFF777481);
        super.render(matrices,mouseX,mouseY,delta);
    }
}