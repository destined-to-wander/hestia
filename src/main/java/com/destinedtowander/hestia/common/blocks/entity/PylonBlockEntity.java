package com.destinedtowander.hestia.common.blocks.entity;

import com.destinedtowander.hestia.common.claims.ClaimManager;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static com.destinedtowander.hestia.common.index.ModBlockEntityTypes.PYLON_BLOCK_ENTITY;

public class PylonBlockEntity extends BlockEntity {
    public UUID factionID;

    public int chunkRange;
    public int chunkHealth;

    private ResourceLocation dimension;
    private final Set<ChunkPos> affectedChunks = new HashSet<>();

    public PylonBlockEntity(BlockPos pos, BlockState blockState) {
        super(PYLON_BLOCK_ENTITY.get(), pos, blockState);
    }

    public void attemptClaim(UUID factionID, int range) {
        onDestroyed();
        affectedChunks.clear();

        chunkRange = range;
        this.factionID = factionID;
        if (this.level == null || this.level.isClientSide()) return;
        ServerLevel server = (ServerLevel) this.level;
        this.dimension = server.dimension().location();
        ClaimManager manager = ClaimManager.get(server);

        ChunkPos origin = new ChunkPos(worldPosition);
        int rangeSq = chunkRange * chunkRange;
        for (int x = -chunkRange; x <= chunkRange; x++) {
            for (int z = -chunkRange; z <= chunkRange; z++) {
                ChunkPos claim = new ChunkPos(x + origin.x,z + origin.z);
                if (origin.distanceSquared(claim) > rangeSq) continue;
                boolean claimed = manager.attemptClaim(
                    factionID,
                    server.dimension().location(),
                    claim
                );
                if (claimed) affectedChunks.add(claim);
            }
        }
    }

    public void onDestroyed() {
        if (this.level == null || this.level.isClientSide()) return;
        ServerLevel server = (ServerLevel) this.level;
        ClaimManager manager = ClaimManager.get(server);

        for (ChunkPos pos : affectedChunks) manager.removePylon(dimension, pos, this.worldPosition);
        affectedChunks.clear();
    }
}
