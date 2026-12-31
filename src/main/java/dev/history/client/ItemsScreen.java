package dev.history.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ItemsScreen extends Screen {
    private static final int W = 150, ROW = 20;

    public ItemsScreen() {
        super(Text.literal("history items"));
    }

    private int left() {
        return (width - W) / 2;
    }

    private int top() {
        return (height - ROW * CountedItem.values().length) / 2;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int x = left(), y = top();
        context.drawCenteredTextWithShadow(textRenderer, "Что считать (Esc: назад)", width / 2, y - 16, 0xFFFFFFFF);
        context.fill(x - 1, y - 1, x + W + 1, y + ROW * CountedItem.values().length + 1, 0xFF8B5CF6);

        for (CountedItem c : CountedItem.values()) {
            boolean hover = mouseX >= x && mouseX < x + W && mouseY >= y && mouseY < y + ROW;
            context.fill(x, y, x + W, y + ROW, hover ? 0xFF262035 : 0xFF121018);
            context.drawItem(new ItemStack(c.item), x + 4, y + 2);
            context.drawText(textRenderer, c.title, x + 26, y + 6, c.enabled ? 0xFFFFFFFF : 0xFF8A879A, false);
            context.fill(x + W - 16, y + 6, x + W - 8, y + 14, c.enabled ? 0xFF38BDF8 : 0xFF34313F);
            y += ROW;
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT && click.x() >= left() && click.x() < left() + W) {
            int y = top();
            for (CountedItem c : CountedItem.values()) {
                if (click.y() >= y && click.y() < y + ROW) {
                    c.enabled = !c.enabled;
                    Settings.save();
                    return true;
                }
                y += ROW;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public void close() {
        client.setScreen(new ClickGui());
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
