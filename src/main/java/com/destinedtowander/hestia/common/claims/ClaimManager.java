package com.destinedtowander.hestia.common.claims;

import com.destinedtowander.hestia.common.factions.Faction;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

import static com.destinedtowander.hestia.common.claims.ClaimLocation.locationFromChunkPos;

public class ClaimManager {
    private final ClaimManagerSavedData claimData;

    public static ClaimManager get(ServerLevel level) {
        return new ClaimManager(level);
    }

    public ClaimManager(ServerLevel serverLevel) {
        this.claimData = serverLevel.getDataStorage().computeIfAbsent(
            ClaimManagerSavedData.factory(),
            "hestia_claims"
        );
    }

    public @Nullable ChunkClaim getClaim(ResourceLocation dimension, ChunkPos chunkPos){
        Map<ClaimLocation, ChunkClaim> dimMap = claimData.globalClaimedChunks;
        return dimMap.get(locationFromChunkPos(dimension, chunkPos));
    }

    public @Nullable ChunkClaim getClaim(ClaimLocation location){
        return claimData.globalClaimedChunks.get(location);
    }

    public Set<ClaimLocation> getFactionClaims(UUID factionID) {
        if (!claimData.factions.containsKey(factionID)) throw new IllegalStateException("Faction with id " + factionID + " does not exist.");
        return claimData.factionClaimsCache.getOrDefault(factionID, Collections.emptySet());
    }

    public boolean attemptClaim(Faction faction, ResourceLocation dimension, ChunkPos chunkPos) {
        ClaimLocation location = locationFromChunkPos(dimension, chunkPos);
        if (claimData.globalClaimedChunks.containsKey(location)) return false;

        ChunkClaim claim = new ChunkClaim(faction.getId());
        claimData.globalClaimedChunks.put(location, claim);

        claimData.factionClaimsCache
            .computeIfAbsent(faction.getId(), f -> new HashSet<>())
            .add(location);

        claimData.setDirty();

        return true;
    }

    public void unClaim(ResourceLocation dimension, ChunkPos chunkPos) {
        ClaimLocation location = locationFromChunkPos(dimension, chunkPos);
        ChunkClaim claim = claimData.globalClaimedChunks.remove(location);
        if (claim == null) return;
        UUID factionID = claim.faction;

        if (
            claimData.factionClaimsCache.containsKey(factionID) &&
            claimData.factionClaimsCache.get(factionID).remove(location) &&
            claimData.factionClaimsCache.get(factionID).isEmpty()
        ) {
            claimData.factionClaimsCache.remove(claim.faction);
            claimData.factions.remove(claim.faction);
        }

        claimData.setDirty();
    }

    public void updateUpkeepCosts(){
        for (var factionEntry: claimData.factions.entrySet()) {
            double totalHealth = 0;
            Set<ClaimLocation> factionClaims = getFactionClaims(factionEntry.getKey());
            if (factionClaims == null || factionClaims.isEmpty()) {
                factionEntry.getValue().upkeepCost = 0;
                continue;
            }

            double mult = 1;
            for (ClaimLocation location : factionClaims) {
                ChunkClaim claim = getClaim(location);
                if (claim == null) continue;
                mult += 0.1;
                totalHealth += claim.maxHealth;
            }
            factionEntry.getValue().upkeepCost = (int)(totalHealth * mult);
        }
    }

    public Faction createFaction(String name, @NotNull BlockPos hearth) {
        Faction faction = new Faction(name, hearth);
        claimData.factions.put(faction.getId(), faction);
        claimData.factionClaimsCache.put(faction.getId(), new HashSet<>());
        claimData.setDirty();
        return faction;
    }
}
