package com.growthmod.screen;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import com.growthmod.ClientGrowthState;
import com.growthmod.GrowthStorage;

public class GrowthScreen extends Screen {
    protected GrowthScreen() {
        super(Text.of("Growth Info"));
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        // background
        this.renderBackground(matrices);

        int w = this.width;
        int h = this.height;

        int boxW = 200;
        int boxH = 120;
        int x = (w - boxW) / 2;
        int y = (h - boxH) / 2;

        fill(matrices, x - 2, y - 2, x + boxW + 2, y + boxH + 2, 0xFF000000);
        fill(matrices, x, y, x + boxW, y + boxH, 0xFF202020);

        int points = ClientGrowthState.INSTANCE.getPoints();
        double height = GrowthStorage.computeHeightFromPoints(points);
        double weight = GrowthStorage.computeWeightFromPoints(points);
        int level = GrowthStorage.getLevelFromPoints(points);
        int toNext = GrowthStorage.pointsForNextLevel(points);

        textRenderer.draw(matrices, "Pontos: " + points, x + 10, y + 10, 0xFFFFFF);
        textRenderer.draw(matrices, String.format("Altura: %.2fm", height), x + 10, y + 25, 0xFFFFFF);
        textRenderer.draw(matrices, String.format("Peso: %.1fkg", weight), x + 10, y + 40, 0xFFFFFF);
        textRenderer.draw(matrices, "Nível: " + level, x + 10, y + 55, 0xFFFFFF);
        textRenderer.draw(matrices, "Para próximo nível: " + toNext, x + 10, y + 70, 0xFFFFFF);

        // Progress bar
        int barX = x + 10;
        int barY = y + 90;
        int barW = boxW - 20;
        int progressForLevel = 10; // per-level threshold
        int progress = points % progressForLevel;
        int fill = (int) ((progress / (float) progressForLevel) * barW);
        fill(matrices, barX, barY, barX + barW, barY + 10, 0xFF404040);
        fill(matrices, barX, barY, barX + fill, barY + 10, 0xFF00FF00);
        super.render(matrices, mouseX, mouseY, delta);
    }
}
