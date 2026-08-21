package com.growthmod;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ClientPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import io.netty.buffer.Unpooled;

public class GrowthNetwork {
    public static final Identifier SYNC_PACKET_ID = new Identifier(GrowthMod.MODID, "sync_growth");

    // Called server-side to send data to client
    public static void syncToClient(ServerPlayerEntity player) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        int points = GrowthStorage.getGrowthPoints(player);
        buf.writeInt(points);
        // write additional fields if desired
        ServerPlayNetworking.send(player, SYNC_PACKET_ID, buf);
    }

    // Client registration (called in client initializer)
    public static void registerClientReceiver() {
        ClientPlayNetworking.registerGlobalReceiver(SYNC_PACKET_ID, (client, handler, buf, responseSender) -> {
            int points = buf.readInt();
            client.execute(() -> {
                ClientGrowthState.INSTANCE.setPoints(points);
            });
        });
    }
}
