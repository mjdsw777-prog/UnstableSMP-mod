package dev.teowok0k.unstablesmp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class UnstableSMPClient implements ClientModInitializer {
    private static KeyBinding OPEN_MENU;

    @Override
    public void onInitializeClient() {
        OPEN_MENU = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.unstable_smp.open",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F9,
                new KeyBinding.Category(Identifier.of("unstable_smp", "keys"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_MENU.wasPressed()) {
                if (client.player != null) {
                    client.setScreen(new ControlCenterScreen());
                }
            }
        });
    }
}
