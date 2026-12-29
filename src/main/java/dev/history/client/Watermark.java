package dev.history.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

public final class Watermark {
    // Цвета в формате 0xAARRGGBB
    private static final int BACKGROUND = 0xE0101014;
    private static final int ACCENT_A = 0xFF8B5CF6; // фиолетовый
    private static final int ACCENT_B = 0xFF38BDF8; // голубой
    private static final int TEXT = 0xFFE5E7EB;
    private static final int SEPARATOR = 0xFF4B5563;

    private static final int X = 6, Y = 6, HEIGHT = 17, PADDING = 7, GAP = 6;

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden
                || client.getDebugHud().shouldShowDebugHud()) return;

        TextRenderer font = client.textRenderer;
        String title = "history";
        String[] parts = {
                client.getSession().getUsername(),
                client.getCurrentFps() + " fps",
                ping(client) + " ms"
        };

        int width = PADDING * 2 + font.getWidth(title);
        for (String part : parts) width += GAP * 2 + 1 + font.getWidth(part);

        roundedRect(context, X, Y, width, HEIGHT, BACKGROUND);

        int textY = Y + 5;
        int x = X + PADDING;

        // Название с переливающимся градиентом
        for (int i = 0; i < title.length(); i++) {
            String letter = String.valueOf(title.charAt(i));
            double wave = (Math.sin(System.currentTimeMillis() / 400.0 - i * 0.6) + 1) / 2;
            context.drawText(font, letter, x, textY, mix(ACCENT_A, ACCENT_B, wave), true);
            x += font.getWidth(letter);
        }

        for (String part : parts) {
            x += GAP;
            context.fill(x, Y + 4, x + 1, Y + HEIGHT - 4, SEPARATOR);
            x += 1 + GAP;
            context.drawText(font, part, x, textY, TEXT, false);
            x += font.getWidth(part);
        }
    }

    private static int ping(MinecraftClient client) {
        if (client.getNetworkHandler() == null) return 0;
        PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
        return entry == null ? 0 : entry.getLatency();
    }

    private static void roundedRect(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x + 2, y, x + w - 2, y + 1, color);
        c.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        c.fill(x, y + 2, x + w, y + h - 2, color);
        c.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        c.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }

    private static int mix(int a, int b, double t) {
        int result = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int from = (a >> shift) & 0xFF;
            int to = (b >> shift) & 0xFF;
            result |= (int) (from + (to - from) * t) << shift;
        }
        return result;
    }
}
