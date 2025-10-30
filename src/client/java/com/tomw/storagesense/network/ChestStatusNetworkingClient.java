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
    private static BlockPos lastTargetPos = null;
    private static long lastTargetUpdateMs = 0L;

    public static void register() {
        // Receive server response
        ClientPlayNetworking.registerGlobalReceiver(ChestStatusNetworking.RESPONSE_ID, (payload, context) -> {
                BlockPos pos = payload.pos();
                boolean isChest = payload.isChest();
                boolean showFull = payload.isFull();
                java.util.List<String> preview = payload.preview();
            context.client().execute(() -> {
                MinecraftClient mc = MinecraftClient.getInstance();
                if (mc == null) return;
                
                // Verify we're still looking at the same block position
                if (!(mc.crosshairTarget instanceof BlockHitResult bhr) || !bhr.getBlockPos().equals(pos)) {
                    // Not looking at this block anymore - don't update status
                    return;
                }
                
                if (!isChest) {
                    HudOverlay.setChestStatus(null);
                    return;
                }

                StringBuilder sb = new StringBuilder();
                if (showFull) {
                    sb.append("Chest is Full");
                } else {
                    sb.append("Chest Preview:");
                }
                if (preview != null && !preview.isEmpty()) {
                    for (String line : preview) {
                        sb.append('\n').append("• ").append(line);
                    }
                }
                HudOverlay.setChestStatus(sb.toString());
            });
        });

        // Periodically request status when looking at a block (multiplayer only)
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) {
                // Clear status when disconnected
                HudOverlay.setChestStatus(null);
                lastSentPos = null;
                lastTargetPos = null;
                return;
            }
            
            // In singleplayer (integrated server), let ChestListener handle it - skip networking
            if (client.getServer() != null) {
                return;
            }
            
            if (!(client.crosshairTarget instanceof BlockHitResult bhr)) {
                // Clear status when not looking at any block
                HudOverlay.setChestStatus(null);
                lastSentPos = null;
                lastTargetPos = null;
                return;
            }
            
            // Rate limit to avoid spamming the server
            BlockPos pos = bhr.getBlockPos();
            long now = System.currentTimeMillis();
            // Skip if still looking at same block and refreshed recently (< 3000 ms)
            if (lastTargetPos != null && lastTargetPos.equals(pos) && (now - lastTargetUpdateMs) < 3000L) {
                // Still enforce the short 300 ms movement rate limit
                if (lastSentPos != null && lastSentPos.equals(pos) && now - lastSentAtMs < 300L) {
                    return;
                }
            }
            if (lastSentPos != null && lastSentPos.equals(pos) && now - lastSentAtMs < 300L) {
                return; // rate limit
            }
            
            // Only send network request if we have a network handler (multiplayer)
            if (client.getNetworkHandler() != null) {
                lastSentPos = pos;
                lastSentAtMs = now;
                lastTargetPos = pos;
                lastTargetUpdateMs = now;
                ClientPlayNetworking.send(new ChestStatusNetworking.Request(pos));
            }
        });
    }
}

