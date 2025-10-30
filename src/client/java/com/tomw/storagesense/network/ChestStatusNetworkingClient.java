package com.tomw.storagesense.network;

import com.tomw.storagesense.hud.HudOverlay;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;

public final class ChestStatusNetworkingClient {
    private static long lastSentAtMs = 0L;
    private static BlockPos lastSentPos = null;

    public static void register() {
        // Receive server response
        ClientPlayNetworking.registerGlobalReceiver(ChestStatusNetworking.Response.ID, (payload, context) -> {
            BlockPos pos = payload.pos;
            boolean isChest = payload.isChest;
            boolean showFull = payload.isFull;
            context.client().execute(() -> {
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc == null) return;
                
                // Verify we're still looking at the same block position
                if (!(mc.crosshairTarget instanceof BlockHitResult bhr) || !bhr.getBlockPos().equals(pos)) {
                    // Not looking at this block anymore - don't update status
                    return;
                }
                
                // Only show status if it's a chest and it's full
                if (isChest && showFull) {
                    HudOverlay.setChestStatus("Chest is Full");
                } else {
                    // Not a chest or not full - clear status
                    HudOverlay.setChestStatus(null);
                }
            });
        });

        // Periodically request status when looking at a block
        // This works in multiplayer; in singleplayer, ChestListener handles it more efficiently
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) {
                // Clear status when disconnected
                HudOverlay.setChestStatus(null);
                lastSentPos = null;
                return;
            }
            
            // In singleplayer (integrated server), let ChestListener handle it - skip networking for efficiency
            // Only use networking in multiplayer or when ChestListener can't work
            if (client.getServer() != null) {
                // Singleplayer - ChestListener will handle it
                return;
            }
            
            if (!(client.crosshairTarget instanceof BlockHitResult bhr)) {
                // Clear status when not looking at any block
                HudOverlay.setChestStatus(null);
                lastSentPos = null;
                return;
            }
            
            // Rate limit to avoid spamming the server
            BlockPos pos = bhr.getBlockPos();
            long now = System.currentTimeMillis();
            if (lastSentPos != null && lastSentPos.equals(pos) && now - lastSentAtMs < 300L) {
                return; // rate limit
            }
            
            // Only send network request if we have a network handler (multiplayer)
            if (client.getNetworkHandler() != null) {
                lastSentPos = pos;
                lastSentAtMs = now;
                ClientPlayNetworking.send(new ChestStatusNetworking.Request(pos));
            }
        });
    }
}


