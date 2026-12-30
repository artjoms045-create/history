package dev.history.client;

import dev.history.client.mixin.HandledScreenAccessor;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.screen.slot.CraftingResultSlot;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;

public final class ItemScroller {
    private static Slot last;

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof HandledScreen<?> handled) || screen instanceof CreativeInventoryScreen) return;
            last = null;
            ScreenEvents.afterRender(screen).register(
                    (s, context, mouseX, mouseY, delta) -> drag(client, handled));
        });
    }

    private static void drag(MinecraftClient client, HandledScreen<?> screen) {
        if (!Settings.ITEM_SCROLLER.enabled || client.player == null || client.interactionManager == null) return;

        var window = client.getWindow();
        boolean leftHeld = GLFW.glfwGetMouseButton(window.getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean shiftHeld = InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_LEFT_SHIFT)
                || InputUtil.isKeyPressed(window, GLFW.GLFW_KEY_RIGHT_SHIFT);
        if (!leftHeld || !shiftHeld) {
            last = null;
            return;
        }

        Slot hovered = ((HandledScreenAccessor) screen).history$getFocusedSlot();
        if (hovered == last) return;
        last = hovered;
        if (hovered == null || !hovered.hasStack() || hovered instanceof CraftingResultSlot
                || !screen.getScreenHandler().getCursorStack().isEmpty()) return;

        client.interactionManager.clickSlot(screen.getScreenHandler().syncId, hovered.id, 0,
                SlotActionType.QUICK_MOVE, client.player);
    }
}
