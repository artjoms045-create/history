package dev.history.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;

public final class Features {
    // чтобы Removals не убирал наши искорки
    public static boolean ownParticles;
    private static LivingEntity target;
    private static long targetSeen;
    private static int ticks;

    public static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            target = null;
            return;
        }
        if (client.isPaused()) return;
        ticks++;
        autoSprint(client);
        nightVision(client);
        updateTarget(client);
        if (Settings.TARGET_ESP.enabled && target != null) esp(client);
    }

    private static void autoSprint(MinecraftClient client) {
        var player = client.player;
        if (!Settings.SPRINT.enabled || client.currentScreen != null) return;
        if (player.input.playerInput.forward() && !player.isSneaking() && !player.isUsingItem()
                && !player.horizontalCollision && player.getHungerManager().getFoodLevel() > 6) {
            player.setSprinting(true);
        }
    }

    private static void nightVision(MinecraftClient client) {
        StatusEffectInstance current = client.player.getStatusEffect(StatusEffects.NIGHT_VISION);
        // наш эффект короткий и без значка, настоящее зелье не трогаем
        boolean ours = current != null && !current.shouldShowIcon() && current.getDuration() <= 400;
        if (Settings.NIGHT_VISION.enabled) {
            if (current == null || ours) {
                client.player.addStatusEffect(
                        new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
            }
        } else if (ours) {
            client.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    }

    // цель: тот, на кого наведён прицел; только если его реально видно
    private static void updateTarget(MinecraftClient client) {
        if (client.targetedEntity instanceof LivingEntity living) {
            target = living;
            targetSeen = System.currentTimeMillis();
        }
        if (target != null && (!target.isAlive() || target.isRemoved() || target.isInvisible()
                || target.getEntityWorld() != client.world || !client.player.canSee(target)
                || System.currentTimeMillis() - targetSeen > 3000)) {
            target = null;
        }
    }

    private static void esp(MinecraftClient client) {
        double radius = target.getWidth() * 0.8;
        double height = (Math.sin(ticks / 6.0) + 1) / 2 * target.getHeight();
        ownParticles = true;
        for (int i = 0; i < 2; i++) {
            double angle = ticks / 3.0 + i * Math.PI;
            client.world.addParticleClient(ParticleTypes.ELECTRIC_SPARK,
                    target.getX() + Math.cos(angle) * radius,
                    target.getY() + height,
                    target.getZ() + Math.sin(angle) * radius,
                    0, 0, 0);
        }
        ownParticles = false;
    }

    public static void renderHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden
                || client.getDebugHud().shouldShowDebugHud()) return;

        if (Settings.ARMOR_HUD.enabled) armor(client, context);
        if (Settings.TARGET_HUD.enabled && target != null) targetHud(client, context);
    }

    private static void armor(MinecraftClient client, DrawContext context) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        int x = HudPos.ARMOR.x(context.getScaledWindowWidth());
        int y = HudPos.ARMOR.y(context.getScaledWindowHeight());
        for (EquipmentSlot slot : slots) {
            ItemStack stack = client.player.getEquippedStack(slot);
            if (!stack.isEmpty()) {
                context.drawItem(stack, x, y);
                context.drawStackOverlay(client.textRenderer, stack, x, y);
            }
            x += 18;
        }
    }

    private static void targetHud(MinecraftClient client, DrawContext context) {
        int x = HudPos.TARGET.x(context.getScaledWindowWidth());
        int y = HudPos.TARGET.y(context.getScaledWindowHeight());
        float health = target.getHealth();
        float part = Math.max(0f, Math.min(1f, health / target.getMaxHealth()));

        context.fill(x, y, x + 120, y + 34, 0xE0101014);
        context.drawText(client.textRenderer, client.textRenderer.trimToWidth(target.getName().getString(), 108),
                x + 6, y + 6, 0xFFFFFFFF, false);
        context.drawText(client.textRenderer, String.format("%.1f HP", health), x + 6, y + 17, 0xFFBBBBC4, false);
        context.fill(x + 6, y + 28, x + 114, y + 31, 0xFF3F3F46);
        context.fill(x + 6, y + 28, x + 6 + (int) (108 * part), y + 31, 0xFF8B5CF6);
    }
}
