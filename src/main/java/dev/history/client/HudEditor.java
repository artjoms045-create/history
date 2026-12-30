package dev.history.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class HudEditor extends Screen {
    private HudPos dragged;
    private int grabX, grabY;

    public HudEditor() {
        super(Text.literal("history hud"));
    }

    // без размытия, чтобы худ было видно
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        for (HudPos p : HudPos.values()) {
            int x = p.x(width), y = p.y(height);
            int color = p == dragged ? 0xFF38BDF8 : 0xFF8B5CF6;
            context.fill(x, y, x + p.width, y + p.height, 0x408B5CF6);
            context.fill(x, y, x + p.width, y + 1, color);
            context.fill(x, y + p.height - 1, x + p.width, y + p.height, color);
            context.fill(x, y, x + 1, y + p.height, color);
            context.fill(x + p.width - 1, y, x + p.width, y + p.height, color);
            context.drawCenteredTextWithShadow(textRenderer, p.title,
                    x + p.width / 2, y + (p.height - 8) / 2, 0xFFFFFFFF);
        }
        context.drawCenteredTextWithShadow(textRenderer, "Перетащи мышкой. R: сбросить, Esc: назад",
                width / 2, height / 2 - 30, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            for (HudPos p : HudPos.values()) {
                int x = p.x(width), y = p.y(height);
                if (click.x() >= x && click.x() < x + p.width && click.y() >= y && click.y() < y + p.height) {
                    dragged = p;
                    grabX = (int) click.x() - x;
                    grabY = (int) click.y() - y;
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double offsetX, double offsetY) {
        if (dragged == null) return super.mouseDragged(click, offsetX, offsetY);
        dragged.moveTo((int) click.x() - grabX, (int) click.y() - grabY, width, height);
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (dragged != null) {
            dragged = null;
            Settings.save();
        }
        return super.mouseReleased(click);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_R) {
            for (HudPos p : HudPos.values()) {
                p.dx = 0;
                p.dy = 0;
            }
            Settings.save();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void close() {
        Settings.save();
        client.setScreen(new ClickGui());
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
