package dev.neirox.visual;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;

public final class HudEditorScreen extends Screen {
    private boolean dragging;
    private int dragX, dragY;
    public HudEditorScreen() { super(new LiteralText("NEIROX HUD EDITOR")); }

    @Override
    protected void init() {
        addButton(new ButtonWidget(width / 2 - 100, height - 42, 96, 20, new LiteralText("RESET"),
            b -> { NeiroxVisual.hudOffsetX=0; NeiroxVisual.hudOffsetY=0; NeiroxVisual.hudScale=1.0F; NeiroxVisual.saveConfig(); }));
        addButton(new ButtonWidget(width / 2 + 4, height - 42, 96, 20, new LiteralText("DONE"),
            b -> { NeiroxVisual.saveConfig(); client.openScreen(new VisualScreen()); }));
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        fill(matrices, 0, 0, width, height, 0x99000000);
        int x = 30 + NeiroxVisual.hudOffsetX;
        int y = 30 + NeiroxVisual.hudOffsetY;
        matrices.push();
        matrices.translate(x, y, 0.0);
        matrices.scale(NeiroxVisual.hudScale, NeiroxVisual.hudScale, 1.0F);
        fill(matrices, -5, -5, 150, 20, 0xAA17131F);
        textRenderer.draw(matrices, "NEIROX VISUAL  |  HUD PREVIEW", 0, 0, 0xFFB36BFF);
        matrices.pop();
        drawCenteredText(matrices, textRenderer, "DRAG THE PREVIEW TO MOVE THE HUD  •  SCROLL TO RESIZE",
            width / 2, 18, 0xFFE7E2F0);
        drawCenteredText(matrices, textRenderer, "SCALE: " + Math.round(NeiroxVisual.hudScale * 100) + "%",
            width / 2, 34, 0xFFB36BFF);
        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = 30 + NeiroxVisual.hudOffsetX;
        int y = 30 + NeiroxVisual.hudOffsetY;
        if (button == 0 && mouseX >= x - 8 && mouseX <= x + 165
            && mouseY >= y - 8 && mouseY <= y + 32) {
            dragging = true;
            dragX = (int) mouseX - NeiroxVisual.hudOffsetX;
            dragY = (int) mouseY - NeiroxVisual.hudOffsetY;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging && button == 0) {
            NeiroxVisual.hudOffsetX = Math.max(-500, Math.min(500, (int) mouseX - dragX));
            NeiroxVisual.hudOffsetY = Math.max(-300, Math.min(300, (int) mouseY - dragY));
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && dragging) {
            dragging = false;
            NeiroxVisual.saveConfig();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        NeiroxVisual.hudScale = Math.max(0.75F, Math.min(1.5F,
            NeiroxVisual.hudScale + (amount > 0 ? 0.05F : -0.05F)));
        NeiroxVisual.saveConfig();
        return true;
    }
}
