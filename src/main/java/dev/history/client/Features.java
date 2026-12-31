package dev.history.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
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

    private static LivingEntity shownTarget;
    private static long appearedAt, lastFrame;
    private static float shownPart, trailPart;

    private static void targetHud(MinecraftClient client, DrawContext context) {
        int x = HudPos.TARGET.x(context.getScaledWindowWidth());
        int y = HudPos.TARGET.y(context.getScaledWindowHeight());
        int w = HudPos.TARGET.width, h = HudPos.TARGET.height;
        float health = target.getHealth();
        float part = Math.max(0f, Math.min(1f, health / target.getMaxHealth()));

        long now = System.currentTimeMillis();
        if (shownTarget != target || now - lastFrame > 250) {
            shownTarget = target;
            appearedAt = now;
            shownPart = part;
            trailPart = part;
        } else {
            float dt = now - lastFrame;
            shownPart += (part - shownPart) * Math.min(1f, dt / 90f);
            trailPart += (part - trailPart) * Math.min(1f, dt / 350f);
        }
        lastFrame = now;

        // плавное "выпрыгивание" из центра
        float t = Math.min(1f, (now - appearedAt) / 180f);
        float scale = 0.6f + 0.4f * (1 - (1 - t) * (1 - t));
        var matrices = context.getMatrices();
        matrices.pushMatrix();
        matrices.translate(x + w / 2f, y + h / 2f);
        matrices.scale(scale, scale);
        matrices.translate(-(x + w / 2f), -(y + h / 2f));

        context.fill(x + 1, y, x + w - 1, y + h, 0xE6121018);
        context.fill(x, y + 1, x + 1, y + h - 1, 0xE6121018);
        context.fill(x + w - 1, y + 1, x + w, y + h - 1, 0xE6121018);

        // голова: у игроков скин, у мобов буква
        if (target instanceof AbstractClientPlayerEntity player) {
            PlayerSkinDrawer.draw(context, player.getSkin(), x + 6, y + 6, 32);
        } else {
            context.fill(x + 6, y + 6, x + 38, y + 38, 0xFF2A2638);
            String letter = client.textRenderer.trimToWidth(target.getName().getString(), 8);
            context.drawCenteredTextWithShadow(client.textRenderer, letter, x + 22, y + 18, 0xFFFFFFFF);
        }

        context.drawText(client.textRenderer, client.textRenderer.trimToWidth(target.getName().getString(), w - 50),
                x + 44, y + 6, 0xFFFFFFFF, false);
        context.drawText(client.textRenderer, String.format("%.1f HP", health), x + 44, y + 19, 0xFFBBBBC4, false);

        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        matrices.pushMatrix();
        matrices.translate(x + w - 50, y + 17);
        matrices.scale(0.7f, 0.7f);
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = target.getEquippedStack(slots[i]);
            if (!stack.isEmpty()) context.drawItem(stack, i * 16, 0);
        }
        matrices.popMatrix();

        int barX = x + 44, barY = y + 33, barW = w - 50;
        context.fill(barX, barY, barX + barW, barY + 5, 0xFF2A2638);
        context.fill(barX, barY, barX + (int) (barW * trailPart), barY + 5, 0x99FFFFFF);
        int filled = (int) (barW * shownPart);
        for (int i = 0; i < filled; i++) {
            double m = (double) i / barW;
            int r = (int) (0x8B + (0x38 - 0x8B) * m);
            int g = (int) (0x5C + (0xBD - 0x5C) * m);
            int b = (int) (0xF6 + (0xF8 - 0xF6) * m);
            context.fill(barX + i, barY, barX + i + 1, barY + 5, 0xFF000000 | r << 16 | g << 8 | b);
        }

        matrices.popMatrix();
    }
}
