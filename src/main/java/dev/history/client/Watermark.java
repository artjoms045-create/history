package dev.history.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

import java.util.ArrayList;
import java.util.List;

public final class Watermark {
    // Цвета в формате 0xAARRGGBB
    private static final int BACKGROUND = 0xE0101014;
    private static final int ACCENT_A = 0xFF8B5CF6; // фиолетовый
    private static final int ACCENT_B = 0xFF38BDF8; // голубой
    private static final int TEXT = 0xFFE5E7EB;
    private static final int SEPARATOR = 0xFF4B5563;

    private static final int HEIGHT = 17, PADDING = 7, GAP = 6;

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden
                || client.getDebugHud().shouldShowDebugHud()) return;

        TextRenderer font = client.textRenderer;

        if (Settings.COORDS.enabled) {
            String coords = String.format("XYZ: %d %d %d", client.player.getBlockX(),
                    client.player.getBlockY(), client.player.getBlockZ());
            HudPos.COORDS.width = font.getWidth(coords) + PADDING * 2;
            int coordsX = HudPos.COORDS.x(context.getScaledWindowWidth());
            int coordsY = HudPos.COORDS.y(context.getScaledWindowHeight());
            roundedRect(context, coordsX, coordsY, font.getWidth(coords) + PADDING * 2, HEIGHT, BACKGROUND);
            context.drawText(font, coords, coordsX + PADDING, coordsY + 5, TEXT, false);
        }
        if (!Settings.WATERMARK.enabled) return;

        String title = "history";
        List<String> parts = new ArrayList<>();
        if (Settings.NAME.enabled) parts.add(client.getSession().getUsername());
        if (Settings.FPS.enabled) parts.add(client.getCurrentFps() + " fps");
        if (Settings.PING.enabled) parts.add(ping(client) + " ms");

        int width = PADDING * 2 + font.getWidth(title);
        for (String part : parts) width += GAP * 2 + 1 + font.getWidth(part);

        HudPos.WATERMARK.width = width;
        int left = HudPos.WATERMARK.x(context.getScaledWindowWidth());
        int top = HudPos.WATERMARK.y(context.getScaledWindowHeight());
        roundedRect(context, left, top, width, HEIGHT, BACKGROUND);

        int textY = top + 5;
        int x = left + PADDING;

        // Название с переливающимся градиентом
        for (int i = 0; i < title.length(); i++) {
            String letter = String.valueOf(title.charAt(i));
            double wave = (Math.sin(System.currentTimeMillis() / 400.0 - i * 0.6) + 1) / 2;
            context.drawText(font, letter, x, textY, mix(ACCENT_A, ACCENT_B, wave), true);
            x += font.getWidth(letter);
        }

        for (String part : parts) {
            x += GAP;
            context.fill(x, top + 4, x + 1, top + HEIGHT - 4, SEPARATOR);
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
