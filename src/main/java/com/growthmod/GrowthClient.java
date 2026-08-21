package com.growthmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class GrowthClient implements ClientModInitializer {
    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        // Keybinding: default G
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.growthmod.open_gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.growthmod"
        ));

        // HUD render
        HudRenderCallback.EVENT.register((matrices, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player != null) {
                int points = ClientGrowthState.INSTANCE.getPoints();
                float scale = GrowthStorage.computeScaleFromPoints(points);
                double height = GrowthStorage.computeHeightFromPoints(points);
                double weight = GrowthStorage.computeWeightFromPoints(points);
                // Draw minimal text top-left
                int x = 10;
                int y = 10;
                client.textRenderer.draw(matrices, "Crescimento: " + points, x, y, 0xFFFFFF);
                client.textRenderer.draw(matrices, String.format("Altura: %.2fm", height), x, y + 10, 0xFFFFFF);
                client.textRenderer.draw(matrices, String.format("Peso: %.1fkg", weight), x, y + 20, 0xFFFFFF);
            }
        });

        // Tick: check key press to open GUI
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new com.growthmod.screen.GrowthScreen());
                }
            }
        });

        // Register network receiver
        GrowthNetwork.registerClientReceiver();
    }
}
