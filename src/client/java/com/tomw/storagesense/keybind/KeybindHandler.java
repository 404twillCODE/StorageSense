package com.tomw.storagesense.keybind;

import com.tomw.storagesense.config.ModConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class KeybindHandler {
    private static KeyBinding toggleAlerts;

    public static void register() {
        toggleAlerts = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.storagesense.toggle",
            GLFW.GLFW_KEY_H,
            KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (toggleAlerts.wasPressed()) {
                boolean inv = !ModConfig.get().showInventoryFullAlert;
                boolean chest = !ModConfig.get().showChestFullAlert;
                ModConfig.setShowInventoryFullAlert(inv);
                ModConfig.setShowChestFullAlert(chest);
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc.player != null) {
                    mc.player.sendMessage(Text.literal("Inventory Full Alert: " + (inv ? "ON" : "OFF")), true);
                    mc.player.sendMessage(Text.literal("Chest Full Alert: " + (chest ? "ON" : "OFF")), true);
                }
            }
        });
    }
}


