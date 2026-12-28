package dev.neirox.visual;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;

public class VisualScreen extends Screen {
    private static final String[] TABS = {
        "ESP", "GAME", "VISUALS", "MOVEMENT", "PLAYER", "MISC", "CONFIG"
    };
    private int activeTab = 0;

    protected VisualScreen() {
        super(new LiteralText("NEIROX VISUAL"));
    }

    @Override
    protected void init() {
        clearChildren();
        int panelX = width / 2 - 245;
        int panelY = height / 2 - 150;
        int sideX = panelX + 12;
        int tabY = panelY + 48;

        for (int i = 0; i < TABS.length; i++) {
            final int tab = i;
            addButton(new ButtonWidget(sideX, tabY + i * 31, 112, 25,
                new LiteralText((activeTab == i ? "> " : "  ") + TABS[i]),
                b -> { activeTab = tab; init(); }));
        }

        int x = panelX + 143;
        int y = panelY + 54;
        int w = 164;
        int gap = 12;

        switch (activeTab) {
            case 0:
                option(x, y, w, "PLAYER ESP", NeiroxVisual.playerEsp, () -> NeiroxVisual.playerEsp = !NeiroxVisual.playerEsp);
                option(x + w + gap, y, w, "MOB ESP", NeiroxVisual.mobEsp, () -> NeiroxVisual.mobEsp = !NeiroxVisual.mobEsp);
                option(x, y + 48, w, "BLOCK ESP", NeiroxVisual.blockEsp, () -> NeiroxVisual.blockEsp = !NeiroxVisual.blockEsp);
                option(x + w + gap, y + 48, w, "NAMETAGS", NeiroxVisual.showNametags, () -> NeiroxVisual.showNametags = !NeiroxVisual.showNametags);
                option(x, y + 96, w, "HEALTH DISPLAY", NeiroxVisual.showHealth, () -> NeiroxVisual.showHealth = !NeiroxVisual.showHealth);
                option(x + w + gap, y + 96, w, "DISTANCE", NeiroxVisual.showDistance, () -> NeiroxVisual.showDistance = !NeiroxVisual.showDistance);
                addButton(new ButtonWidget(x, y + 144, 340, 20, new LiteralText("ESP DISTANCE: " + NeiroxVisual.espDistance + " BLOCKS"),
                    b -> { NeiroxVisual.espDistance = NeiroxVisual.espDistance >= 256 ? 16 : NeiroxVisual.espDistance + 16; init(); }));
                break;
            case 1:
                option(x, y, w, "FPS BOOST", NeiroxVisual.fpsBoost, NeiroxVisual::toggleFpsBoost);
                option(x + w + gap, y, w, "WORLD STRETCH", NeiroxVisual.worldStretch, () -> NeiroxVisual.worldStretch = !NeiroxVisual.worldStretch);
                addButton(new ButtonWidget(x, y + 48, 340, 24, new LiteralText("SAVE SETTINGS"),
                    b -> NeiroxVisual.saveConfig()));
                break;
            case 2:
                option(x, y, w, "MOTION BLUR", NeiroxVisual.motionBlur, () -> NeiroxVisual.motionBlur = !NeiroxVisual.motionBlur);
                option(x + w + gap, y, w, "CHEST HIGHLIGHT", NeiroxVisual.chestEsp, () -> NeiroxVisual.chestEsp = !NeiroxVisual.chestEsp);
                option(x, y + 48, w, "BED HIGHLIGHT", NeiroxVisual.bedEsp, () -> NeiroxVisual.bedEsp = !NeiroxVisual.bedEsp);
                option(x + w + gap, y + 48, w, "FURNACE HIGHLIGHT", NeiroxVisual.furnaceEsp, () -> NeiroxVisual.furnaceEsp = !NeiroxVisual.furnaceEsp);
                break;
            case 3:
                addButton(new ButtonWidget(x, y, 340, 30, new LiteralText("No movement modules enabled in this build"), b -> {}));
                break;
            case 4:
                addButton(new ButtonWidget(x, y, 340, 30, new LiteralText("HUD / crosshair settings are planned"), b -> {}));
                break;
            case 5:
                addButton(new ButtonWidget(x, y, 340, 30, new LiteralText("Additional client options"), b -> {}));
                break;
            default:
                addButton(new ButtonWidget(x, y, 164, 28, new LiteralText("SAVE CONFIG"),
                    b -> NeiroxVisual.saveConfig()));
                addButton(new ButtonWidget(x + w + gap, y, 164, 28, new LiteralText("RELOAD CONFIG"),
                    b -> { activeTab = 0; this.client.openScreen(new VisualScreen()); }));
                break;
        }

        addButton(new ButtonWidget(panelX + 390, panelY + 258, 92, 22,
            new LiteralText("CLOSE"), b -> this.client.openScreen(null)));
    }

    private void option(int x, int y, int w, String name, boolean enabled, Runnable action) {
        addButton(new ButtonWidget(x, y, w, 36,
            new LiteralText(name + "  [" + (enabled ? "ON" : "OFF") + "]"),
            b -> { action.run(); NeiroxVisual.saveConfig(); init(); }));
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        int x = width / 2 - 245;
        int y = height / 2 - 150;
        int right = x + 490;
        int bottom = y + 300;

        fill(matrices, x, y, right, bottom, 0xF20D0D13);
        fill(matrices, x + 1, y + 1, right - 1, y + 39, 0xFF17131F);
        fill(matrices, x + 130, y + 42, x + 131, bottom - 12, 0xFF30213F);
        drawString(matrices, textRenderer, "NEIROX", x + 16, y + 10, 0xFFFFFFFF);
        drawString(matrices, textRenderer, "VISUAL", x + 75, y + 10, 0xFFB36BFF);
        drawString(matrices, textRenderer, TABS[activeTab], x + 145, y + 17, 0xFFB36BFF);
        drawString(matrices, textRenderer, "MINECRAFT 1.16.5  |  CLIENT", x + 16, bottom - 17, 0xFF777481);
        super.render(matrices, mouseX, mouseY, delta);
    }
}