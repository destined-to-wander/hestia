package com.destinedtowander.hestia.common.blocks.entity;

import com.destinedtowander.hestia.common.claims.ClaimManager;
import com.destinedtowander.hestia.common.claims.Faction;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

import static com.destinedtowander.hestia.common.index.ModBlockEntityTypes.HEARTH_BLOCK_ENTITY;

public class HearthBlockEntity extends BlockEntity {
    public UUID factionID;

    public HearthBlockEntity(BlockPos pos, BlockState blockState) {
        super(HEARTH_BLOCK_ENTITY.get(), pos, blockState);
    }

    public void onPlacedBy(Player player) {
        if (this.level == null || this.level.isClientSide()) return;

        ServerLevel server = (ServerLevel) this.level;
        ClaimManager manager = ClaimManager.get(server);

        // create faction
        Faction faction = manager.createFaction("Temp Faction", worldPosition, player.getUUID());
        factionID = faction.getId();

        manager.attemptClaim(
            factionID,
            server.dimension().location(),
            new ChunkPos(worldPosition)
        );
    }

    public void onDestroyed() {
        if (this.level == null || this.level.isClientSide()) return;
        ServerLevel server = (ServerLevel) this.level;
        ClaimManager manager = ClaimManager.get(server);
        manager.deleteFaction(this.factionID);
    }
}
