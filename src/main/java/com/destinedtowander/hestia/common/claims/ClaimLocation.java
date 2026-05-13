package com.destinedtowander.hestia.common.claims;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;

public record ClaimLocation(ResourceLocation dimension, int chunkX, int chunkZ) {

    public ClaimLocation(ResourceLocation dimension, ChunkPos pos) {
        this(dimension, pos.x, pos.z);
    }

    public static ClaimLocation locationFromChunkPos(ResourceLocation dimension, ChunkPos pos) {
        return new ClaimLocation(dimension, pos);
    }
}
