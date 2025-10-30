package com.tomw.storagesense.listeners;

import com.tomw.storagesense.hud.HudOverlay;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;

public final class InventoryListener {
    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean full = isInventoryFull(client);
            HudOverlay.setInventoryFull(full);
        });
    }

    private static boolean isInventoryFull(MinecraftClient client) {
        if (client == null || client.player == null) return false;
        PlayerInventory inv = client.player.getInventory();
        // Only check main inventory (0-35). Armor/offhand can be empty without meaning the main inventory has space.
        for (int i = 0; i < 36; i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }
}


