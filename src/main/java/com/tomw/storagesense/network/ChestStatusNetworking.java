package com.tomw.storagesense.network;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public final class ChestStatusNetworking {
    public static final class Request implements CustomPayload {
        public static final Id<Request> ID = new Id<>(Identifier.of("storagesense", "chest_status_req"));
        public static final PacketCodec<PacketByteBuf, Request> CODEC = PacketCodec.tuple(BlockPos.PACKET_CODEC, r -> r.pos, pos -> new Request(pos));
        public final BlockPos pos;
        public Request(BlockPos pos) { this.pos = pos; }
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    public static final class Response implements CustomPayload {
        public static final Id<Response> ID = new Id<>(Identifier.of("storagesense", "chest_status_resp"));
        public static final PacketCodec<PacketByteBuf, Response> CODEC = PacketCodec.tuple(BlockPos.PACKET_CODEC, r -> r.pos, PacketCodecs.BOOLEAN, r -> r.isChest, PacketCodecs.BOOLEAN, r -> r.isFull, (pos, isChest, isFull) -> new Response(pos, isChest, isFull));
        public final BlockPos pos; public final boolean isChest; public final boolean isFull;
        public Response(BlockPos pos, boolean isChest, boolean isFull) { this.pos = pos; this.isChest = isChest; this.isFull = isFull; }
        @Override public Id<? extends CustomPayload> getId() { return ID; }
    }

    public static void registerServer() {
        PayloadTypeRegistry.playC2S().register(Request.ID, Request.CODEC);
        PayloadTypeRegistry.playS2C().register(Response.ID, Response.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(Request.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            context.server().execute(() -> {
                net.minecraft.server.world.ServerWorld world = (net.minecraft.server.world.ServerWorld) player.getEntityWorld();
                handleRequest(player, payload.pos, world);
            });
        });
    }

    private static void handleRequest(ServerPlayerEntity player, BlockPos pos, net.minecraft.server.world.ServerWorld world) {
        BlockState state = world.getBlockState(pos);
        boolean isChest = false;
        boolean isFull = false;
        if (state.getBlock() instanceof ChestBlock chestBlock) {
            isChest = true;
            Inventory inv = null;
            
            // Method 1: Use ChestBlock.getInventory - this handles both single and double chests correctly
            // For double chests, this returns the combined inventory
            try {
                inv = ChestBlock.getInventory(chestBlock, state, world, pos, false);
                // If that fails, try with true (allow creating)
                if (inv == null) {
                    inv = ChestBlock.getInventory(chestBlock, state, world, pos, true);
                }
            } catch (Exception e) {
                // Ignore errors and try alternative method
            }
            
            // Method 2: Fallback to block entity (only works for single chests)
            if (inv == null) {
                BlockEntity be = world.getBlockEntity(pos);
                if (be instanceof ChestBlockEntity chestBE) {
                    inv = chestBE;
                }
            }
            
            if (inv != null) {
                boolean anyEmpty = false;
                int invSize = inv.size();
                for (int i = 0; i < invSize; i++) {
                    if (inv.getStack(i).isEmpty()) {
                        anyEmpty = true;
                        break;
                    }
                }
                isFull = !anyEmpty;
            }
        }
        ServerPlayNetworking.send(player, new Response(pos, isChest, isFull));
    }
}


