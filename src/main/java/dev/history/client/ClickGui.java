package dev.history.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ClickGui extends Screen {
    private static final int W = 140, HEADER = 22, ROW = 18;

    public ClickGui() {
        super(Text.literal("history"));
    }

    private int left() {
        return (width - W) / 2;
    }

    private int top() {
        return (height - HEADER - ROW * (Settings.values().length + 1)) / 2;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int x = left(), y = top();
        context.fill(x, y, x + W, y + HEADER, 0xF0101014);
        context.fill(x, y + HEADER - 2, x + W, y + HEADER, 0xFF8B5CF6);
        context.drawCenteredTextWithShadow(textRenderer, "history", x + W / 2, y + 6, 0xFFFFFFFF);

        int rowY = y + HEADER;
        for (Settings s : Settings.values()) {
            boolean hover = mouseX >= x && mouseX < x + W && mouseY >= rowY && mouseY < rowY + ROW;
            context.fill(x, rowY, x + W, rowY + ROW, hover ? 0xF0262630 : 0xF018181E);
            context.drawText(textRenderer, s.title, x + 8, rowY + 5, s.enabled ? 0xFFFFFFFF : 0xFF777780, false);
            context.fill(x + W - 16, rowY + 5, x + W - 8, rowY + 13, s.enabled ? 0xFF38BDF8 : 0xFF3F3F46);
            rowY += ROW;
        }

        boolean hover = mouseX >= x && mouseX < x + W && mouseY >= rowY && mouseY < rowY + ROW;
        context.fill(x, rowY, x + W, rowY + ROW, hover ? 0xF0262630 : 0xF018181E);
        context.drawText(textRenderer, "Растяг: " + Aspect.current.title, x + 8, rowY + 5,
                Aspect.current == Aspect.OFF ? 0xFF777780 : 0xFFFFFFFF, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int x = left(), rowY = top() + HEADER;
        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            for (Settings s : Settings.values()) {
                if (click.x() >= x && click.x() < x + W && click.y() >= rowY && click.y() < rowY + ROW) {
                    s.enabled = !s.enabled;
                    Settings.save();
                    return true;
                }
                rowY += ROW;
            }
            if (click.x() >= x && click.x() < x + W && click.y() >= rowY && click.y() < rowY + ROW) {
                Aspect.next();
                Settings.save();
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
