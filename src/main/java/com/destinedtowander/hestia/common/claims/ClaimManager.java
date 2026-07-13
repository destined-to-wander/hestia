package com.destinedtowander.hestia.common.claims;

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
        return getClaim(locationFromChunkPos(dimension, chunkPos));
    }

    public @Nullable ChunkClaim getClaim(ClaimLocation location){
        return claimData.globalClaimedChunks.get(location);
    }

    public @Nullable ChunkClaim getClaim(ResourceLocation dimension, BlockPos blockPos){
        return getClaim(dimension, new ChunkPos(blockPos));
    }

    public @Nullable Set<ClaimLocation> getFactionClaims(UUID factionID) {
        if (!claimData.factions.containsKey(factionID)) return null;
        return Set.copyOf(claimData.factionClaimsCache.getOrDefault(factionID, Collections.emptySet()));
    }

    public boolean playerPartOfFaction(UUID playerID, UUID factionID) {
        return factionID.equals(claimData.playerFactionCache.get(playerID));
    }

    public @Nullable UUID getPlayerFaction(UUID playerID) {
        return claimData.playerFactionCache.get(playerID);
    }

    public @Nullable Faction getFaction(UUID factionID) {
        return claimData.factions.get(factionID);
    }

    public boolean hasFaction(UUID factionID) {
        return claimData.factions.containsKey(factionID);
    }

    public boolean attemptClaim(UUID factionID, ResourceLocation dimension, ChunkPos chunkPos, BlockPos pylon) {
        return attemptClaim(factionID, dimension, chunkPos, 1000, pylon);
    }

    public boolean attemptClaim(UUID factionID, ResourceLocation dimension, ChunkPos chunkPos) {
        return attemptClaim(factionID, dimension, chunkPos, 1000, null);
    }

    public boolean attemptClaim(UUID factionID, ResourceLocation dimension, ChunkPos chunkPos, int health, @Nullable BlockPos pylon) {
        ClaimLocation location = locationFromChunkPos(dimension, chunkPos);
        if (!claimData.factions.containsKey(factionID)) return false;

        if (claimData.globalClaimedChunks.containsKey(location)) {
            if (pylon == null || !claimData.globalClaimedChunks.get(location).faction.equals(factionID)) return false;
            claimData.globalClaimedChunks.get(location).pylons.add(pylon);
            claimData.setDirty();
            return true;
        }

        ChunkClaim claim = new ChunkClaim(factionID, health);
        claimData.globalClaimedChunks.put(location, claim);

        claimData.factionClaimsCache.computeIfAbsent(factionID, f -> new HashSet<>()).add(location);

        claimData.setDirty();
        return true;
    }

    public void unClaim(ClaimLocation location) {
        ChunkClaim claim = claimData.globalClaimedChunks.remove(location);
        if (claim == null) return;
        UUID factionID = claim.faction;

        if (claimData.factionClaimsCache.containsKey(factionID)) claimData.factionClaimsCache.get(factionID).remove(location);

        claimData.setDirty();
    }

    public void unClaim(ResourceLocation dimension, ChunkPos chunkPos) {
        ClaimLocation location = locationFromChunkPos(dimension, chunkPos);
        unClaim(location);
    }

    public void unClaim(ResourceLocation dimension, BlockPos blockPos) {
        unClaim(dimension, new ChunkPos(blockPos));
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

    public void removePylon(ResourceLocation dimension, ChunkPos chunkPos, BlockPos pylon) {
        removePylon(new ClaimLocation(dimension, chunkPos), pylon);
    }

    public void removePylon(ClaimLocation location, BlockPos pylon) {
        if (!claimData.globalClaimedChunks.containsKey(location)) return;
        ChunkClaim claim = claimData.globalClaimedChunks.get(location);
        if (claim == null) return;
        claim.pylons.remove(pylon);
        if (claim.pylons.isEmpty()) unClaim(location);
    }

    public boolean addPlayerToFaction(UUID factionID, UUID playerID) {
        return addPlayerToFaction(factionID, playerID, null);
    }

    public boolean addPlayerToFaction(UUID factionID, UUID playerID, @Nullable UUID role) {
        Faction faction = claimData.factions.get(factionID);
        if (faction == null || faction.players.containsKey(playerID) || claimData.playerFactionCache.containsKey(playerID)) return false;
        UUID playersRole = role == null ? faction.getDefaultRole() : role;
        if (!faction.roles.containsKey(playersRole)) return false;
        faction.players.put(playerID, playersRole);
        claimData.playerFactionCache.put(playerID,factionID);
        claimData.setDirty();
        return true;
    }

    public boolean removePlayerFromFaction(UUID playerID) {
        UUID factionID = claimData.playerFactionCache.get(playerID);
        if (factionID == null || !claimData.factions.containsKey(factionID) || claimData.factions.get(factionID).getOwner().equals(playerID)) return false;
        Faction faction = claimData.factions.get(factionID);
        faction.players.remove(playerID);
        claimData.playerFactionCache.remove(playerID);
        claimData.setDirty();
        return true;
    }

    public Faction createFaction(String name, @NotNull BlockPos hearth, @NotNull UUID owner) {
        Faction faction = new Faction(name, hearth, owner);
        claimData.factions.put(faction.getId(), faction);
        claimData.factionClaimsCache.put(faction.getId(), new HashSet<>());
        claimData.playerFactionCache.put(owner,faction.getId());
        claimData.setDirty();
        return faction;
    }

    public boolean deleteFaction(UUID factionID) {
        if (!claimData.factions.containsKey(factionID)) return false;

        if (claimData.factionClaimsCache.containsKey(factionID)) {
            for (ClaimLocation location : List.copyOf(claimData.factionClaimsCache.get(factionID))) {
                unClaim(location);
            }
            claimData.factionClaimsCache.remove(factionID);
        }

        Faction faction = claimData.factions.get(factionID);
        for (UUID playerID : faction.players.keySet()) claimData.playerFactionCache.remove(playerID);
        faction.players.clear();

        claimData.factions.remove(factionID);
        claimData.setDirty();
        return true;
    }
}
