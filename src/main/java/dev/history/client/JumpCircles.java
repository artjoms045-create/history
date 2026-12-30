package dev.history.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public final class JumpCircles {
    private static final long LIFE = 900; // мс
    private static final float MAX_RADIUS = 1.6f;
    private static final int SEGMENTS = 64;

    private record Ring(Vec3d pos, long start) {
    }

    private static final List<Ring> RINGS = new ArrayList<>();
    private static boolean wasOnGround;
    private static Vec3d ground;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(JumpCircles::tick);
        WorldRenderEvents.BEFORE_TRANSLUCENT.register(JumpCircles::render);
    }

    private static void tick(MinecraftClient client) {
        var player = client.player;
        if (player == null) {
            RINGS.clear();
            ground = null;
            return;
        }
        boolean onGround = player.isOnGround();
        if (Settings.JUMP_CIRCLES.enabled && wasOnGround && !onGround && ground != null
                && player.getVelocity().y > 0 && !player.getAbilities().flying) {
            RINGS.add(new Ring(ground, System.currentTimeMillis()));
        }
        if (onGround) ground = new Vec3d(player.getX(), player.getY(), player.getZ());
        wasOnGround = onGround;
    }

    private static void render(WorldRenderContext context) {
        long now = System.currentTimeMillis();
        RINGS.removeIf(ring -> now - ring.start() > LIFE);
        if (RINGS.isEmpty()) return;

        Vec3d camera = context.worldState().cameraRenderState.pos;
        MatrixStack.Entry entry = context.matrices().peek();
        VertexConsumer buffer = context.consumers().getBuffer(RenderLayers.debugQuads());

        for (Ring ring : RINGS) {
            float t = (now - ring.start()) / (float) LIFE;
            float ease = 1 - (1 - t) * (1 - t) * (1 - t);
            float radius = 0.2f + (MAX_RADIUS - 0.2f) * ease;
            float fade = 1 - t * t;

            float x = (float) (ring.pos().x - camera.x);
            float y = (float) (ring.pos().y - camera.y) + 0.02f;
            float z = (float) (ring.pos().z - camera.z);

            // мягкое свечение внутрь, яркая кромка и лёгкий ореол снаружи
            band(buffer, entry, x, y, z, radius * 0.45f, radius - 0.05f, 0f, 0.45f * fade, now);
            band(buffer, entry, x, y, z, radius - 0.05f, radius, 0.45f * fade, fade, now);
            band(buffer, entry, x, y, z, radius, radius + 0.12f, fade, 0f, now);
        }
    }

    private static void band(VertexConsumer buffer, MatrixStack.Entry entry, float x, float y, float z,
                             float inner, float outer, float innerAlpha, float outerAlpha, long now) {
        for (int i = 0; i < SEGMENTS; i++) {
            double a = Math.PI * 2 * i / SEGMENTS;
            double b = Math.PI * 2 * (i + 1) / SEGMENTS;
            point(buffer, entry, x, y, z, a, inner, innerAlpha, now);
            point(buffer, entry, x, y, z, a, outer, outerAlpha, now);
            point(buffer, entry, x, y, z, b, outer, outerAlpha, now);
            point(buffer, entry, x, y, z, b, inner, innerAlpha, now);
        }
    }

    private static void point(VertexConsumer buffer, MatrixStack.Entry entry, float x, float y, float z,
                              double angle, float radius, float alpha, long now) {
        // фиолетовый и голубой бегут по кругу
        double wave = (Math.sin(angle + now / 250.0) + 1) / 2;
        int r = (int) (0x8B + (0x38 - 0x8B) * wave);
        int g = (int) (0x5C + (0xBD - 0x5C) * wave);
        int b = (int) (0xF6 + (0xF8 - 0xF6) * wave);
        buffer.vertex(entry, x + (float) Math.cos(angle) * radius, y, z + (float) Math.sin(angle) * radius)
                .color(r, g, b, (int) (alpha * 220));
    }
}
