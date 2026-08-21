package com.growthmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.ActionResult;

public class GrowthMod implements ModInitializer {
    public static final String MODID = "growthmod";

    @Override
    public void onInitialize() {
        // Register server tick handler
        ServerTickEvents.END_SERVER_TICK.register(server -> GrowthServer.onServerTick(server));

        // Hook item use to detect eating (server-side)
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (!world.isClient && player instanceof ServerPlayerEntity serverPlayer) {
                ItemStack stack = serverPlayer.getStackInHand(hand);
                if (stack.isFood()) {
                    // Eating will be completed asynchronously; to ensure we catch only when consumed,
                    // it's simpler to add the point immediately on use finish. For simplicity we give +1 here.
                    GrowthStorage.addGrowthPoints(serverPlayer, 1);
                    GrowthNetwork.syncToClient(serverPlayer);
                }
            }
            return ActionResult.PASS;
        });
    }
}
