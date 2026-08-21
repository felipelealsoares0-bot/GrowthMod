package com.growthmod;

public class ClientGrowthState {
    public static final ClientGrowthState INSTANCE = new ClientGrowthState();
    private int points = 0;

    public void setPoints(int p) {
        this.points = p;
    }

    public int getPoints() {
        return points;
    }
}
