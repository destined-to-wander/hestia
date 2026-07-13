package com.destinedtowander.hestia.common.claims;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class ChunkClaim {
    public int health;
    public int maxHealth;

    public final UUID faction;
    public final Set<BlockPos> pylons = new HashSet<>();

    public ChunkClaim(UUID faction, int maxHealth) {
        this(faction, maxHealth, maxHealth);
    }

    public ChunkClaim(UUID faction, int health, int maxHealth) {
        this(faction);
        this.health = health;
        this.maxHealth = maxHealth;
    }

    public ChunkClaim(UUID faction) {
        this.faction = faction;
    }
}