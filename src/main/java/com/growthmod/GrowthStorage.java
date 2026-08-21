package com.growthmod;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.attribute.EntityAttributeInstance;

import java.util.UUID;

public class GrowthStorage {
    private static final String KEY = "growthmod:data";
    private static final UUID HEALTH_MOD_UUID = UUID.fromString("672af7d6-7a74-4a15-8c1c-1f879d1b0001");
    private static final UUID ATTACK_MOD_UUID = UUID.fromString("672af7d6-7a74-4a15-8c1c-1f879d1b0002");
    private static final UUID ARMOR_MOD_UUID = UUID.fromString("672af7d6-7a74-4a15-8c1c-1f879d1b0003");

    public static int getGrowthPoints(ServerPlayerEntity player) {
        NbtCompound root = player.getPersistentData();
        NbtCompound mod = root.getCompound(KEY);
        if (mod == null) return 0;
        if (!mod.contains("points")) return 0;
        return mod.getInt("points");
    }

    public static void setGrowthPoints(ServerPlayerEntity player, int pts) {
        NbtCompound root = player.getPersistentData();
        NbtCompound mod = root.getCompound(KEY);
        mod.putInt("points", pts);
        root.put(KEY, mod);
        applyAttributes(player, pts);
    }

    public static void addGrowthPoints(ServerPlayerEntity player, int add) {
        int now = getGrowthPoints(player) + add;
        setGrowthPoints(player, now);
    }

    public static int getAliveTicks(ServerPlayerEntity player) {
        NbtCompound root = player.getPersistentData();
        NbtCompound mod = root.getCompound(KEY);
        if (mod == null) return 0;
        if (!mod.contains("aliveTicks")) return 0;
        return mod.getInt("aliveTicks");
    }

    public static void setAliveTicks(ServerPlayerEntity player, int ticks) {
        NbtCompound root = player.getPersistentData();
        NbtCompound mod = root.getCompound(KEY);
        mod.putInt("aliveTicks", ticks);
        root.put(KEY, mod);
    }

    // Apply attribute modifiers according to points. Called whenever points change.
    private static void applyAttributes(ServerPlayerEntity player, int points) {
        // Compute new values:
        // Base health: 2 (1 heart) + points * 2 (each point gives +1 heart)
        double newMaxHealth = 2.0 + points * 2.0;
        double newAttack = 0.5 + points * 0.5; // low base, increases slowly
        double newArmor = 0.0 + points * 0.2;

        // Max Health
        EntityAttributeInstance healthInst = player.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
        if (healthInst != null) {
            // Remove old modifier if present
            try {
                healthInst.removeModifier(HEALTH_MOD_UUID);
            } catch (Exception ignored) {}
            EntityAttributeModifier healthMod = new EntityAttributeModifier(HEALTH_MOD_UUID, "growthmod:health", newMaxHealth - 20.0, EntityAttributeModifier.Operation.ADDITION);
            // Note: default player base is 20. We compute modifier to reach newMaxHealth.
            healthInst.addPersistentModifier(healthMod);
            // Set current health to new max if increased
            player.setHealth((float) Math.min(player.getHealth(), (float)newMaxHealth));
        }

        // Attack
        EntityAttributeInstance attackInst = player.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);
        if (attackInst != null) {
            try {
                attackInst.removeModifier(ATTACK_MOD_UUID);
            } catch (Exception ignored) {}
            EntityAttributeModifier attackMod = new EntityAttributeModifier(ATTACK_MOD_UUID, "growthmod:attack", newAttack - 1.0, EntityAttributeModifier.Operation.ADDITION);
            attackInst.addPersistentModifier(attackMod);
        }

        // Armor
        EntityAttributeInstance armorInst = player.getAttributeInstance(EntityAttributes.GENERIC_ARMOR);
        if (armorInst != null) {
            try {
                armorInst.removeModifier(ARMOR_MOD_UUID);
            } catch (Exception ignored) {}
            EntityAttributeModifier armorMod = new EntityAttributeModifier(ARMOR_MOD_UUID, "growthmod:armor", newArmor, EntityAttributeModifier.Operation.ADDITION);
            armorInst.addPersistentModifier(armorMod);
        }
    }

    // Client-side helpers (called from client networking) — compute visual scale, height, weight, level info
    public static float computeScaleFromPoints(int points) {
        // Start extremely small (0.1), grow with diminishing returns
        return 0.1f + (points * 0.05f);
    }

    public static double computeHeightFromPoints(int points) {
        // base height meters (example): 0.2 m start, +0.1 m per point
        return 0.2 + points * 0.1;
    }

    public static double computeWeightFromPoints(int points) {
        // base weight kg: 2.0 kg start, +0.5 kg per point
        return 2.0 + points * 0.5;
    }

    public static int getLevelFromPoints(int points) {
        // Example: each 10 points is a level
        return (points / 10) + 1;
    }

    public static int pointsForNextLevel(int points) {
        int level = getLevelFromPoints(points);
        int nextLevelThreshold = level * 10;
        return Math.max(0, nextLevelThreshold - points);
    }
}
