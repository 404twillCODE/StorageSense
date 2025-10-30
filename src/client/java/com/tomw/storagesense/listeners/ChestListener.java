package com.tomw.storagesense.listeners;

import com.tomw.storagesense.config.ModConfig;
import com.tomw.storagesense.hud.HudOverlay;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;

public final class ChestListener {
    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!ModConfig.get().showChestFullAlert) {
                HudOverlay.setChestStatus(null);
                return;
            }
            
            // Only use ChestListener in singleplayer (integrated server) - networking client handles multiplayer
            // In singleplayer, getServer() returns the integrated server, in multiplayer it's null
            if (client.getServer() == null) {
                // In multiplayer, networking client handles it - don't interfere
                return;
            }
            
            Status status = getChestStatus(client);
            if (status == Status.FULL) {
                HudOverlay.setChestStatus("Chest is Full");
            } else {
                // Clear status when not full or not hovering over a chest
                HudOverlay.setChestStatus(null);
            }
        });
    }

    private enum Status { NONE, FULL, SPACE }

    private static Status getChestStatus(MinecraftClient client) {
        if (client == null || client.player == null) return Status.NONE;

        // Check if hovering over a chest block (hover-based, without opening GUI)
        if (client.world != null && client.crosshairTarget instanceof BlockHitResult bhr) {
            if (client.getServer() != null) {
                ServerWorld sw = client.getServer().getWorld(client.world.getRegistryKey());
                if (sw != null) {
                    BlockPos pos = bhr.getBlockPos();
                    BlockState state = sw.getBlockState(pos);
                    
                    // Check if it's a chest block
                    if (state.getBlock() instanceof ChestBlock chestBlock) {
                        Inventory inv = null;
                        
                        // Method 1: Use ChestBlock.getInventory - this handles both single and double chests correctly
                        // For double chests, this returns the combined inventory
                        try {
                            inv = ChestBlock.getInventory(chestBlock, state, sw, pos, false);
                            // If that fails, try with true (allow creating)
                            if (inv == null) {
                                inv = ChestBlock.getInventory(chestBlock, state, sw, pos, true);
                            }
                        } catch (Exception e) {
                            // Ignore errors and try alternative method
                        }
                        
                        // Method 2: Fallback to block entity (only works for single chests)
                        if (inv == null) {
                            BlockEntity be = sw.getBlockEntity(pos);
                            if (be instanceof ChestBlockEntity chestBE) {
                                inv = chestBE;
                            }
                        }
                        
                        if (inv != null) {
                            boolean anyEmpty = false;
                            int size = inv.size();
                            for (int i = 0; i < size; i++) {
                                ItemStack stack = inv.getStack(i);
                                if (stack.isEmpty()) {
                                    anyEmpty = true;
                                    break;
                                }
                            }
                            return anyEmpty ? Status.SPACE : Status.FULL;
                        }
                    }
                }
            }
        }

        // Fallback: when GUI is open, use container (works in multiplayer too)
        if (client.currentScreen instanceof HandledScreen<?> handled) {
            ScreenHandler handler = handled.getScreenHandler();
            if (handler instanceof GenericContainerScreenHandler container) {
                int rows = container.getRows();
                int containerSize = rows * 9;
                boolean anyEmpty = false;
                for (int i = 0; i < containerSize; i++) {
                    Slot slot = container.getSlot(i);
                    ItemStack stack = slot.getStack();
                    if (stack.isEmpty()) {
                        anyEmpty = true;
                        break;
                    }
                }
                return anyEmpty ? Status.SPACE : Status.FULL;
            }
        }

        return Status.NONE;
    }
}


