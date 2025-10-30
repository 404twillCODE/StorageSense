package com.tomw.storagesense;

import com.tomw.storagesense.network.ChestStatusNetworking;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.api.ModInitializer;

public final class StorageSenseServerInit implements ModInitializer, DedicatedServerModInitializer {
    @Override
    public void onInitialize() {
        ChestStatusNetworking.registerServer();
    }

    @Override
    public void onInitializeServer() {
        ChestStatusNetworking.registerServer();
    }
}


