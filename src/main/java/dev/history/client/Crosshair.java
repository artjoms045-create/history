package dev.history.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;

public final class Crosshair {
    // 0 маленький, 1 средний, 2 большой
    public static int size = 1;
    private static final String[] SIZES = {"S", "M", "L"};
    private static long hitAt;

    public static String sizeName() {
        return SIZES[size];
    }

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && entity instanceof LivingEntity) hitAt = System.currentTimeMillis();
            return ActionResult.PASS;
        });

        HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            boolean custom = Settings.CROSSHAIR.enabled && client.player != null
                    && client.options.getPerspective().isFirstPerson()
                    && !client.getDebugHud().shouldShowDebugHud();
            if (custom) draw(client, context);
            else original.render(context, tickCounter);
            if (Settings.HITMARKER.enabled) marker(context);
        });
    }

    private static void draw(MinecraftClient client, DrawContext context) {
        int cx = context.getScaledWindowWidth() / 2;
        int cy = context.getScaledWindowHeight() / 2;
        int length = 3 + size * 2;
        int gap = 2 + size;
        boolean onTarget = client.targetedEntity instanceof LivingEntity;
        int main = onTarget ? 0xFF38BDF8 : 0xFF8B5CF6;

        line(context, cx - gap - length, cy, length, 1, main);
        line(context, cx + gap + 1, cy, length, 1, main);
        line(context, cx, cy - gap - length, 1, length, main);
        line(context, cx, cy + gap + 1, 1, length, main);
        if (onTarget) line(context, cx, cy, 1, 1, 0xFFFFFFFF);

        // полоска перезарядки удара
        float charge = client.player.getAttackCooldownProgress(0f);
        if (charge < 1f) {
            int y = cy + gap + length + 4;
            context.fill(cx - 6, y, cx + 7, y + 2, 0x80000000);
            context.fill(cx - 6, y, cx - 6 + (int) (13 * charge), y + 2, main);
        }
    }

    // черта с тёмной обводкой, чтобы было видно на светлом
    private static void line(DrawContext context, int x, int y, int w, int h, int color) {
        context.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0x90000000);
        context.fill(x, y, x + w, y + h, color);
    }

    private static void marker(DrawContext context) {
        long age = System.currentTimeMillis() - hitAt;
        if (age > 250) return;
        int alpha = (int) (255 * (1 - age / 250f));
        if (alpha < 8) return;
        int color = alpha << 24 | 0xFFFFFF;
        int cx = context.getScaledWindowWidth() / 2;
        int cy = context.getScaledWindowHeight() / 2;
        int start = 4 + (int) (age / 60);
        for (int i = start; i < start + 4; i++) {
            for (int sx = -1; sx <= 1; sx += 2) {
                for (int sy = -1; sy <= 1; sy += 2) {
                    int x = cx + sx * i, y = cy + sy * i;
                    context.fill(x, y, x + 1, y + 1, color);
                }
            }
        }
    }
}
