package dev.neirox.visual;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;

public class VisualScreen extends Screen {
    private static final String[] TABS = {
        "THEME EDITOR", "COMBAT", "MOVEMENT", "VISUALS", "PLAYER", "MISC", "CONFIG"
    };
    private int activeTab = 3;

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
                b -> {
                    activeTab = tab;
                    init();
                }));
        }

        int contentX = panelX + 143;
        int contentY = panelY + 58;
        int colW = 166;
        int gap = 12;

        if (activeTab == 0) {
            addOption(contentX, contentY, colW, "ACCENT: PURPLE", "Theme preset preview");
            addOption(contentX + colW + gap, contentY, colW, "DARK MODE: ON", "Interface theme");
        } else if (activeTab == 1) {
            addOption(contentX, contentY, colW, "NO MODULES YET", "Combat features are not implemented");
        } else if (activeTab == 2) {
            addOption(contentX, contentY, colW, "WORLD STRETCH", "Experimental setting", NeiroxVisual.worldStretch, () -> {
                NeiroxVisual.worldStretch = !NeiroxVisual.worldStretch;
            });
            addOption(contentX + colW + gap, contentY, colW, "MOTION BLUR", "Experimental setting", NeiroxVisual.motionBlur, () -> {
                NeiroxVisual.motionBlur = !NeiroxVisual.motionBlur;
            });
        } else if (activeTab == 3) {
            addOption(contentX, contentY, colW, "PLAYER ESP", "Player highlighting", NeiroxVisual.playerEsp, () -> {
                NeiroxVisual.playerEsp = !NeiroxVisual.playerEsp;
            });
            addOption(contentX + colW + gap, contentY, colW, "MOB ESP", "Mob highlighting", NeiroxVisual.mobEsp, () -> {
                NeiroxVisual.mobEsp = !NeiroxVisual.mobEsp;
            });
            addOption(contentX, contentY + 58, colW, "BLOCK ESP", "Block highlighting", false, () -> {});
            addOption(contentX + colW + gap, contentY + 58, colW, "FPS BOOST", "Particle optimization", NeiroxVisual.fpsBoost, () -> {
                NeiroxVisual.toggleFpsBoost();
            });
        } else if (activeTab == 4) {
            addOption(contentX, contentY, colW, "HUD", "Interface elements", false, () -> {});
            addOption(contentX + colW + gap, contentY, colW, "CROSSHAIR", "Crosshair options", false, () -> {});
        } else if (activeTab == 5) {
            addOption(contentX, contentY, colW, "MODULE ANIMATIONS", "Interface animation preview", false, () -> {});
            addOption(contentX + colW + gap, contentY, colW, "TOOLTIPS", "Hints in the menu", true, () -> {});
        } else {
            addOption(contentX, contentY, colW, "DEFAULT CONFIG", "Configuration slot", false, () -> {});
            addOption(contentX + colW + gap, contentY, colW, "SAVE CONFIG", "Saving is not implemented yet");
        }

        addButton(new ButtonWidget(panelX + 390, panelY + 258, 92, 22,
            new LiteralText("CLOSE"), b -> this.client.openScreen(null)));
    }

    private void addOption(int x, int y, int w, String name, String description) {
        addButton(new ButtonWidget(x, y, w, 34, new LiteralText(name),
            b -> {}));
    }

    private void addOption(int x, int y, int w, String name, String description,
                           boolean enabled, Runnable action) {
        addButton(new ButtonWidget(x, y, w, 34,
            new LiteralText(name + "  [" + (enabled ? "ON" : "OFF") + "]"),
            b -> {
                action.run();
                init();
            }));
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
        drawString(matrices, textRenderer, "1.16.5  |  CLIENT MENU", x + 16, bottom - 17, 0xFF777481);

        super.render(matrices, mouseX, mouseY, delta);
    }
}
