package dev.history.client;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public final class Extras {
    private static final float ZOOM = 8f;
    private static KeyBinding zoomKey;
    private static float zoom = 1f;
    private static long lastZoomFrame;

    public static void register() {
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.history.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, KeyBinding.Category.MISC));
    }

    // во сколько раз сейчас приблизить, с плавным переходом
    public static float zoom() {
        float goal = Settings.ZOOM.enabled && zoomKey != null && zoomKey.isPressed() ? ZOOM : 1f;
        long now = System.currentTimeMillis();
        zoom += (goal - zoom) * Math.min(1f, (now - lastZoomFrame) / 60f);
        lastZoomFrame = now;
        return zoom;
    }

    public static void renderHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden
                || client.getDebugHud().shouldShowDebugHud()) return;

        if (Settings.EFFECTS.enabled) effects(client, context);
        if (Settings.COUNTER.enabled) counter(client, context);
    }

    private static void effects(MinecraftClient client, DrawContext context) {
        TextRenderer font = client.textRenderer;
        List<String> lines = new ArrayList<>();
        int width = 60;
        for (StatusEffectInstance effect : client.player.getStatusEffects()) {
            // наше ночное зрение не показываем
            if (effect.getEffectType().equals(StatusEffects.NIGHT_VISION)
                    && !effect.shouldShowIcon() && effect.getDuration() <= 400) continue;
            String name = effect.getEffectType().value().getName().getString();
            if (effect.getAmplifier() > 0) name += " " + (effect.getAmplifier() + 1);
            int seconds = effect.getDuration() / 20;
            String time = effect.isInfinite() ? "∞" : String.format("%d:%02d", seconds / 60, seconds % 60);
            String line = name + "  " + time;
            lines.add(line);
            width = Math.max(width, font.getWidth(line) + 12);
        }
        if (lines.isEmpty()) return;

        HudPos.EFFECTS.width = width;
        HudPos.EFFECTS.height = lines.size() * 11 + 6;
        int x = HudPos.EFFECTS.x(context.getScaledWindowWidth());
        int y = HudPos.EFFECTS.y(context.getScaledWindowHeight());
        context.fill(x, y, x + width, y + HudPos.EFFECTS.height, 0xE0101014);
        context.fill(x, y, x + 2, y + HudPos.EFFECTS.height, 0xFF8B5CF6);
        for (int i = 0; i < lines.size(); i++) {
            context.drawText(font, lines.get(i), x + 7, y + 4 + i * 11, 0xFFE5E7EB, false);
        }
    }

    private static void counter(MinecraftClient client, DrawContext context) {
        List<CountedItem> shown = new ArrayList<>();
        for (CountedItem c : CountedItem.values()) if (c.enabled) shown.add(c);
        if (shown.isEmpty()) return;

        HudPos.COUNTER.width = shown.size() * 20 + 4;
        int x = HudPos.COUNTER.x(context.getScaledWindowWidth());
        int y = HudPos.COUNTER.y(context.getScaledWindowHeight());
        context.fill(x, y, x + HudPos.COUNTER.width, y + HudPos.COUNTER.height, 0xE0101014);

        var inventory = client.player.getInventory();
        for (int i = 0; i < shown.size(); i++) {
            int total = 0;
            for (int slot = 0; slot < inventory.size(); slot++) {
                ItemStack stack = inventory.getStack(slot);
                if (stack.isOf(shown.get(i).item)) total += stack.getCount();
            }
            int itemX = x + 4 + i * 20;
            ItemStack icon = new ItemStack(shown.get(i).item);
            context.drawItem(icon, itemX, y + 2);
            context.drawStackOverlay(client.textRenderer, icon, itemX, y + 2, String.valueOf(total));
        }
    }
}
