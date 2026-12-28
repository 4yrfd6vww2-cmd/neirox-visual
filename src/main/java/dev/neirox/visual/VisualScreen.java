package dev.neirox.visual;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.LiteralText;

public class VisualScreen extends Screen {
    protected VisualScreen() {
        super(new LiteralText("NEIROX VISUAL"));
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 100;
        int y = this.height / 2 - 72;

        addButton(new ButtonWidget(x, y, 200, 20, label("FPS BOOST", NeiroxVisual.fpsBoost),
            b -> {
                NeiroxVisual.toggleFpsBoost();
                b.setMessage(label("FPS BOOST", NeiroxVisual.fpsBoost));
            }));
        addButton(new ButtonWidget(x, y + 25, 200, 20, label("PLAYER ESP", NeiroxVisual.playerEsp),
            b -> {
                NeiroxVisual.playerEsp = !NeiroxVisual.playerEsp;
                b.setMessage(label("PLAYER ESP", NeiroxVisual.playerEsp));
            }));
        addButton(new ButtonWidget(x, y + 50, 200, 20, label("MOB ESP", NeiroxVisual.mobEsp),
            b -> {
                NeiroxVisual.mobEsp = !NeiroxVisual.mobEsp;
                b.setMessage(label("MOB ESP", NeiroxVisual.mobEsp));
            }));
        addButton(new ButtonWidget(x, y + 75, 200, 20, label("MOTION BLUR (EXPERIMENTAL)", NeiroxVisual.motionBlur),
            b -> {
                NeiroxVisual.motionBlur = !NeiroxVisual.motionBlur;
                b.setMessage(label("MOTION BLUR (EXPERIMENTAL)", NeiroxVisual.motionBlur));
            }));
        addButton(new ButtonWidget(x, y + 100, 200, 20, new LiteralText("CLOSE"),
            b -> this.client.openScreen(null)));
    }

    private static LiteralText label(String name, boolean enabled) {
        return new LiteralText(name + ": " + (enabled ? "ON" : "OFF"));
    }

    @Override
    public void render(net.minecraft.client.util.math.MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        drawCenteredText(matrices, textRenderer, title, width / 2, height / 2 - 105, 0xFFB36BFF);
        super.render(matrices, mouseX, mouseY, delta);
    }
}
