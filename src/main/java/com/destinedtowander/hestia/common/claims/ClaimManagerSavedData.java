package com.destinedtowander.hestia.common.claims;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class ClaimManagerSavedData extends SavedData {

    public final Map<ClaimLocation, ChunkClaim> globalClaimedChunks = new HashMap<>();
    public final Map<UUID, Set<ClaimLocation>> factionClaimsCache = new HashMap<>();
    public final Map<UUID, UUID> playerFactionCache = new HashMap<>();
    public final Map<UUID, Faction> factions = new HashMap<>();

    public static SavedData.Factory<ClaimManagerSavedData> factory() {
        return new SavedData.Factory<>(
            ClaimManagerSavedData::new,
            (tag, registries) -> load(tag),
            null
        );
    }

    @Override
    @NotNull
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag globalClaims = new ListTag();

        for (var claimEntry : this.globalClaimedChunks.entrySet()) {
            CompoundTag claim = new CompoundTag();

            claim.putString("dimension", claimEntry.getKey().dimension().toString());
            claim.putInt("x", claimEntry.getKey().chunkX());
            claim.putInt("z", claimEntry.getKey().chunkZ());
            claim.putUUID("faction", claimEntry.getValue().faction);
            claim.putInt("health", claimEntry.getValue().health);
            claim.putInt("maxHealth", claimEntry.getValue().maxHealth);

            ListTag pylons = new ListTag();
            for (var pylon : claimEntry.getValue().pylons) {
                CompoundTag pylonTag = new CompoundTag();
                pylonTag.putInt("x",pylon.getX());
                pylonTag.putInt("y",pylon.getY());
                pylonTag.putInt("z",pylon.getZ());
                pylons.add(pylonTag);
            }
            claim.put("pylons", pylons);

            globalClaims.add(claim);
        }

        tag.put("globalClaims", globalClaims);

        ListTag factions = getFactionTags();
        tag.put("factions", factions);

        return tag;
    }

    private @NotNull ListTag getFactionTags() {
        ListTag factions = new ListTag();
        for (var factionEntry: this.factions.entrySet()) {
            CompoundTag faction = new CompoundTag();
            faction.putUUID("id", factionEntry.getKey());
            faction.putUUID("owner", factionEntry.getValue().getOwner());
            faction.putString("name", factionEntry.getValue().getName());
            faction.putInt("x", factionEntry.getValue().hearth.getX());
            faction.putInt("y", factionEntry.getValue().hearth.getY());
            faction.putInt("z", factionEntry.getValue().hearth.getZ());
            ListTag roles = new ListTag();
            for (var roleEntry : factionEntry.getValue().roles.entrySet()) {
                CompoundTag role = roleEntry.getValue().save();
                role.putUUID("roleID", roleEntry.getKey());
                roles.add(role);
            }
            faction.put("roles", roles);
            ListTag players = new ListTag();
            for (var playerEntry : factionEntry.getValue().players.entrySet()) {
                CompoundTag playerTag = new CompoundTag();
                playerTag.putUUID("playerID", playerEntry.getKey());
                playerTag.putUUID("roleID", playerEntry.getValue());
                players.add(playerTag);
            }
            faction.put("players",players);
            factions.add(faction);
        }
        return factions;
    }

    public static ClaimManagerSavedData load(CompoundTag tag) {
        ClaimManagerSavedData data = new ClaimManagerSavedData();

        ListTag factions = tag.getList("factions", Tag.TAG_COMPOUND);
        for (Tag t : factions) {
            CompoundTag factionTag = (CompoundTag) t;

            Faction faction = new Faction(
                factionTag.getUUID("id"),
                factionTag.getString("name"),
                new BlockPos(
                    factionTag.getInt("x"),
                    factionTag.getInt("y"),
                    factionTag.getInt("z")
                ),
                factionTag.getUUID("owner")
            );

            for (Tag t2 : factionTag.getList("roles", Tag.TAG_COMPOUND)) {
                CompoundTag roleTag = (CompoundTag) t2;
                faction.roles.put(roleTag.getUUID("roleID"), Faction.Role.load(roleTag));
            }

            for (Tag t2 : factionTag.getList("players", Tag.TAG_COMPOUND)) {
                CompoundTag playerTag = (CompoundTag) t2;
                faction.players.put(playerTag.getUUID("playerID"),playerTag.getUUID("roleID"));
                data.playerFactionCache.put(playerTag.getUUID("playerID"), faction.getId());
            }

            data.factions.put(faction.getId(), faction);
            data.factionClaimsCache.put(faction.getId(), new HashSet<>());
        }

        ListTag globalClaims = tag.getList("globalClaims", Tag.TAG_COMPOUND);
        for (Tag t : globalClaims) {
            CompoundTag claimTag = (CompoundTag) t;

            ResourceLocation dimension = ResourceLocation.tryParse(claimTag.getString("dimension"));
            UUID factionID = claimTag.getUUID("faction");
            if (!data.factions.containsKey(factionID) || dimension == null) continue;

            ChunkClaim claim = new ChunkClaim(
                factionID,
                claimTag.getInt("health"), claimTag.getInt("maxHealth")
            );

            for (Tag t2 : claimTag.getList("pylons", Tag.TAG_COMPOUND)) {
                CompoundTag pylonTag = (CompoundTag) t2;
                claim.pylons.add(new BlockPos(
                    pylonTag.getInt("x"),
                    pylonTag.getInt("y"),
                    pylonTag.getInt("z")
                ));
            }

            ClaimLocation claimPos = new ClaimLocation(
                dimension,
                claimTag.getInt("x"), claimTag.getInt("z")
            );

            data.globalClaimedChunks.put(claimPos, claim);
            data.factionClaimsCache.get(factionID).add(claimPos);
        }

        return data;
    }
}
