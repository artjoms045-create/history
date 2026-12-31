package dev.history.client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ClickGui extends Screen {
    private static final int W = 104, HEADER = 22, ROW = 18, GAP = 8;
    private static final int PURPLE = 0xFF8B5CF6, BLUE = 0xFF38BDF8;

    private static final String[] TITLES = {"HUD", "Визуалы", "Утилиты", "Removals"};
    // null в колонке "Визуалы" это переключатель растяга
    private static final Settings[][] COLUMNS = {
            {Settings.WATERMARK, Settings.NAME, Settings.FPS, Settings.PING, Settings.COORDS,
                    Settings.TARGET_HUD, Settings.ARMOR_HUD, Settings.EFFECTS, Settings.COUNTER},
            {Settings.JUMP_CIRCLES, Settings.TARGET_ESP, Settings.NIGHT_VISION, null, Settings.CROSSHAIR, Settings.HITMARKER},
            {Settings.SPRINT, Settings.ITEM_SCROLLER, Settings.ZOOM},
            {Settings.NO_PARTICLES, Settings.NO_EXPLOSIONS, Settings.NO_POTIONS}
    };

    public ClickGui() {
        super(Text.literal("history"));
    }

    private int left() {
        return (width - (W * COLUMNS.length + GAP * (COLUMNS.length - 1))) / 2;
    }

    private int top() {
        int rows = 0;
        for (Settings[] column : COLUMNS) rows = Math.max(rows, column.length);
        return (height - HEADER - ROW * rows) / 2;
    }

    private int buttonY() {
        int rows = 0;
        for (Settings[] column : COLUMNS) rows = Math.max(rows, column.length);
        return top() + HEADER + ROW * rows + 12;
    }

    private boolean overButton(double mouseX, double mouseY) {
        int x = width / 2 - W - 3, y = buttonY();
        return mouseX >= x && mouseX < x + W && mouseY >= y && mouseY < y + ROW;
    }

    private boolean overItems(double mouseX, double mouseY) {
        int x = width / 2 + 3, y = buttonY();
        return mouseX >= x && mouseX < x + W && mouseY >= y && mouseY < y + ROW;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fillGradient(0, 0, width, height, 0x662E1065, 0x660C4A6E);
        int y = top();
        context.drawCenteredTextWithShadow(textRenderer, "history", width / 2, y - 16, wave(0));

        for (int c = 0; c < COLUMNS.length; c++) {
            int x = left() + c * (W + GAP);
            int bottom = y + HEADER + ROW * COLUMNS[c].length + 4;

            // градиентная рамка и тёмная середина
            gradient(context, x - 1, y - 1, W + 2, bottom - y + 2);
            context.fill(x, y + HEADER, x + W, bottom, 0xF2121018);
            context.drawCenteredTextWithShadow(textRenderer, TITLES[c], x + W / 2, y + 7, 0xFFFFFFFF);

            int rowY = y + HEADER + 2;
            for (Settings s : COLUMNS[c]) {
                boolean on = s == null ? Aspect.current != Aspect.OFF : s.enabled;
                String title = s == null ? "Растяг: " + Aspect.current.title : s.title;
                if (s == Settings.CROSSHAIR) title += " (" + Crosshair.sizeName() + ")";
                if (mouseX >= x && mouseX < x + W && mouseY >= rowY && mouseY < rowY + ROW) {
                    context.fill(x + 2, rowY, x + W - 2, rowY + ROW, 0x408B5CF6);
                }
                context.drawText(textRenderer, title, x + 6, rowY + 5, on ? 0xFFFFFFFF : 0xFF8A879A, false);
                if (s != null) toggle(context, x + W - 20, rowY + 5, on);
                rowY += ROW;
            }
        }

        int bx = width / 2 - W - 3, by = buttonY();
        gradient(context, bx - 1, by - 1, W + 2, ROW + 2);
        if (!overButton(mouseX, mouseY)) context.fill(bx, by, bx + W, by + ROW, 0xF2121018);
        context.drawCenteredTextWithShadow(textRenderer, "Двигать худ", bx + W / 2, by + 5, 0xFFFFFFFF);

        int ix = width / 2 + 3;
        gradient(context, ix - 1, by - 1, W + 2, ROW + 2);
        if (!overItems(mouseX, mouseY)) context.fill(ix, by, ix + W, by + ROW, 0xF2121018);
        context.drawCenteredTextWithShadow(textRenderer, "Предметы", ix + W / 2, by + 5, 0xFFFFFFFF);
    }

    private void toggle(DrawContext context, int x, int y, boolean on) {
        if (on) gradient(context, x, y, 15, 8);
        else context.fill(x, y, x + 15, y + 8, 0xFF34313F);
        int knob = on ? x + 8 : x + 1;
        context.fill(knob, y + 1, knob + 6, y + 7, 0xFFFFFFFF);
    }

    // горизонтальный фиолетово-голубой градиент
    private void gradient(DrawContext context, int x, int y, int w, int h) {
        for (int i = 0; i < w; i++) {
            context.fill(x + i, y, x + i + 1, y + h, mix((double) i / Math.max(1, w - 1)));
        }
    }

    private static int wave(int offset) {
        return mix((Math.sin(System.currentTimeMillis() / 400.0 + offset) + 1) / 2);
    }

    private static int mix(double t) {
        int result = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int from = (PURPLE >> shift) & 0xFF;
            int to = (BLUE >> shift) & 0xFF;
            result |= (int) (from + (to - from) * t) << shift;
        }
        return result;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            if (overItems(click.x(), click.y())) {
                client.setScreen(new ItemsScreen());
                return true;
            }
            if (overButton(click.x(), click.y())) {
                client.setScreen(new HudEditor());
                return true;
            }
            for (int c = 0; c < COLUMNS.length; c++) {
                int x = left() + c * (W + GAP);
                int rowY = top() + HEADER + 2;
                for (Settings s : COLUMNS[c]) {
                    if (click.x() >= x && click.x() < x + W && click.y() >= rowY && click.y() < rowY + ROW) {
                        if (s == null) Aspect.next();
                        else s.enabled = !s.enabled;
                        Settings.save();
                        return true;
                    }
                    rowY += ROW;
                }
            }
        }
        // правый клик по прицелу меняет размер
        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            for (int c = 0; c < COLUMNS.length; c++) {
                int x = left() + c * (W + GAP);
                int rowY = top() + HEADER + 2;
                for (Settings s : COLUMNS[c]) {
                    if (s == Settings.CROSSHAIR && click.x() >= x && click.x() < x + W
                            && click.y() >= rowY && click.y() < rowY + ROW) {
                        Crosshair.size = (Crosshair.size + 1) % 3;
                        Settings.save();
                        return true;
                    }
                    rowY += ROW;
                }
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
