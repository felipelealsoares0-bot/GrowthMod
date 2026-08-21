package com.growthmod;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

public class GrowthServer {
    // Called from GrowthMod registration
    public static void onServerTick(MinecraftServer server) {
        // Iterate players and add 1 growth point a cada 30 segundos vivo (600 ticks)
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (player.isAlive()) {
                int ticks = GrowthStorage.getAliveTicks(player) + 1;
                GrowthStorage.setAliveTicks(player, ticks);
                if (ticks >= 600) { // 600 ticks = 30 seconds (20 tps)
                    GrowthStorage.setAliveTicks(player, 0);
                    GrowthStorage.addGrowthPoints(player, 1);
                    GrowthNetwork.syncToClient(player);
                }
            }
        }
    }
}
