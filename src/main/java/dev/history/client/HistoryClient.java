package dev.history.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class HistoryClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Settings.load();
        Extras.register();
        Crosshair.register();
        HudElementRegistry.addLast(Identifier.of("history", "extras"),
                (context, tickCounter) -> Extras.renderHud(context));
        ItemScroller.register();
        JumpCircles.register();

        KeyBinding openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.history.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ClickGui());
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(Features::tick);

        HudElementRegistry.addLast(Identifier.of("history", "features"),
                (context, tickCounter) -> Features.renderHud(context));

        HudElementRegistry.addLast(Identifier.of("history", "watermark"),
                (context, tickCounter) -> Watermark.render(context));
    }
}
