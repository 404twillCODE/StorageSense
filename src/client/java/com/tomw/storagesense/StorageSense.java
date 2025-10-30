package com.tomw.storagesense;

import com.tomw.storagesense.config.ModConfig;
import com.tomw.storagesense.hud.HudOverlay;
import com.tomw.storagesense.keybind.KeybindHandler;
import com.tomw.storagesense.listeners.ChestListener;
import com.tomw.storagesense.listeners.InventoryListener;
import com.tomw.storagesense.network.ChestStatusNetworkingClient;
import net.fabricmc.api.ClientModInitializer;

public final class StorageSense implements ClientModInitializer {
    public static final String MOD_ID = "storagesense";

    @Override
    public void onInitializeClient() {
        ModConfig.load();
        KeybindHandler.register();
        HudOverlay.register();
        InventoryListener.register();
        ChestListener.register();
        ChestStatusNetworkingClient.register();
    }
}


