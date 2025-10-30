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
import net.minecraft.network.packet.CustomPayload.Id;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public final class ChestStatusNetworking {

    // === Custom Payload Identifiers ===
    public static final Id<Request> REQUEST_ID =
            new Id<>(Identifier.of("storagesense", "chest_status_request"));
    public static final Id<Response> RESPONSE_ID =
            new Id<>(Identifier.of("storagesense", "chest_status_response"));

    // === Server registration ===
    public static void registerServer() {
        // Register payload types first (required for Fabric 1.21+)
        PayloadTypeRegistry.playC2S().register(REQUEST_ID, Request.CODEC);
        PayloadTypeRegistry.playS2C().register(RESPONSE_ID, Response.CODEC);
        
        // Then register the receiver
        ServerPlayNetworking.registerGlobalReceiver(REQUEST_ID, (payload, context) -> {
            BlockPos pos = payload.pos();
            context.server().execute(() -> handleRequest(context.player(), pos));
        });
    }

    private static void handleRequest(ServerPlayerEntity player, BlockPos pos) {
        net.minecraft.server.world.ServerWorld world = (net.minecraft.server.world.ServerWorld) player.getEntityWorld();
        BlockState state = world.getBlockState(pos);
        BlockEntity be = world.getBlockEntity(pos);

        boolean isChest = false;
        boolean isFull = false;
        java.util.List<String> preview = java.util.Collections.emptyList();

        if (state.getBlock() instanceof ChestBlock && be instanceof ChestBlockEntity chestBE) {
            isChest = true;
            Inventory inv = null;
            
            // Try to get inventory using ChestBlock.getInventory (handles double chests)
            try {
                inv = ChestBlock.getInventory((ChestBlock) state.getBlock(), state, world, pos, false);
                if (inv == null) {
                    inv = ChestBlock.getInventory((ChestBlock) state.getBlock(), state, world, pos, true);
                }
            } catch (Exception e) {
                // Ignore errors
            }
            
            // Fallback to block entity if getInventory failed
            if (inv == null) inv = chestBE;

            if (inv != null) {
                boolean anyEmpty = false;
                java.util.List<String> lines = new java.util.ArrayList<>();
                int added = 0;
                for (int i = 0; i < inv.size(); i++) {
                    var stack = inv.getStack(i);
                    if (stack.isEmpty()) {
                        anyEmpty = true;
                        continue;
                    }
                    if (added < 5) {
                        String name = stack.getName().getString();
                        lines.add(name + " x" + stack.getCount());
                        added++;
                    }
                }
                preview = lines;
                isFull = !anyEmpty;
            }
        }

        // send response back to client
        ServerPlayNetworking.send(player, new Response(pos, isChest, isFull, preview));
    }

    // === Custom Payload Definitions ===

    public record Request(BlockPos pos) implements CustomPayload {
        public static final Id<Request> ID = REQUEST_ID;
        public static final PacketCodec<PacketByteBuf, Request> CODEC = PacketCodec.tuple(
            BlockPos.PACKET_CODEC,
            Request::pos,
            Request::new
        );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record Response(BlockPos pos, boolean isChest, boolean isFull, java.util.List<String> preview) implements CustomPayload {
        public static final Id<Response> ID = RESPONSE_ID;
        public static final PacketCodec<PacketByteBuf, Response> CODEC = PacketCodec.tuple(
            BlockPos.PACKET_CODEC, Response::pos,
            PacketCodecs.BOOLEAN, Response::isChest,
            PacketCodecs.BOOLEAN, Response::isFull,
            PacketCodecs.STRING.collect(PacketCodecs.toCollection(java.util.ArrayList::new)), Response::preview,
            Response::new
        );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }
}


