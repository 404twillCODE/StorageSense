package com.tomw.storagesense.listeners;

import com.tomw.storagesense.config.ModConfig;
import com.tomw.storagesense.hud.HudOverlay;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.Inventory;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.HitResult;

public final class ChestListener {
    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!ModConfig.get().showChestFullAlert) {
                HudOverlay.setChestStatus(null);
                return;
            }

            Status status = getChestStatus(client);
            if (status == Status.FULL) {
                HudOverlay.setChestStatus("Chest is Full");
            } else {
                HudOverlay.setChestStatus(null);
            }
        });
    }

    private enum Status { NONE, FULL, SPACE }

    private static Status getChestStatus(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null) return Status.NONE;

        // Only work in singleplayer - networking handles multiplayer
        if (client.getServer() == null) {
            return Status.NONE;
        }

        HitResult hit = client.crosshairTarget;
        if (!(hit instanceof BlockHitResult blockHit)) return Status.NONE;

        BlockPos pos = blockHit.getBlockPos();
        BlockState state = client.world.getBlockState(pos);
        BlockEntity be = client.world.getBlockEntity(pos);

        if (!(be instanceof ChestBlockEntity chestBE)) return Status.NONE;
        if (!(state.getBlock() instanceof ChestBlock)) return Status.NONE;

        Inventory inv = null;
        try {
            inv = ChestBlock.getInventory((ChestBlock) state.getBlock(), state, client.world, pos, false);
            if (inv == null) {
                inv = ChestBlock.getInventory((ChestBlock) state.getBlock(), state, client.world, pos, true);
            }
        } catch (Exception e) {
            // If getInventory fails, fall back to block entity
        }
        if (inv == null) inv = chestBE;

        if (inv == null) return Status.NONE;

        boolean anyEmpty = false;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isEmpty()) {
                anyEmpty = true;
                break;
            }
        }

        return anyEmpty ? Status.SPACE : Status.FULL;
    }
}
