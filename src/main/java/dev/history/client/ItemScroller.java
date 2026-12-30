package dev.history.client;

import dev.history.client.mixin.HandledScreenAccessor;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.CraftingResultSlot;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;

public final class ItemScroller {
    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof HandledScreen<?> handled) || screen instanceof CreativeInventoryScreen) return;
            ScreenMouseEvents.allowMouseScroll(screen).register(
                    (s, mouseX, mouseY, horizontal, vertical) -> !scroll(client, handled));
        });
    }

    // true, если прокрутку обработали мы
    private static boolean scroll(MinecraftClient client, HandledScreen<?> screen) {
        if (!Settings.ITEM_SCROLLER.enabled || client.player == null || client.interactionManager == null) return false;
        Slot hovered = ((HandledScreenAccessor) screen).history$getFocusedSlot();
        if (hovered == null || !hovered.hasStack() || hovered instanceof CraftingResultSlot
                || !screen.getScreenHandler().getCursorStack().isEmpty()) return false;

        boolean all = InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_LEFT_CONTROL);
        if (!all) {
            move(client, screen, hovered);
            return true;
        }

        ItemStack sample = hovered.getStack().copy();
        var matching = new ArrayList<Slot>();
        for (Slot slot : screen.getScreenHandler().slots) {
            if (slot.inventory == hovered.inventory && !(slot instanceof CraftingResultSlot)
                    && ItemStack.areItemsAndComponentsEqual(slot.getStack(), sample)) {
                matching.add(slot);
            }
        }
        for (Slot slot : matching) move(client, screen, slot);
        return true;
    }

    private static void move(MinecraftClient client, HandledScreen<?> screen, Slot slot) {
        client.interactionManager.clickSlot(screen.getScreenHandler().syncId, slot.id, 0,
                SlotActionType.QUICK_MOVE, client.player);
    }
}
