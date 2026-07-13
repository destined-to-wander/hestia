package com.destinedtowander.hestia.common.claims;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static java.util.UUID.randomUUID;

public class Faction {
    @NotNull
    public BlockPos hearth;
    public String name;
    private final UUID id;

    // World
    public final Set<BlockPos> pylons = new HashSet<>();

    // Player Management
    public final Map<UUID, Role> roles = new HashMap<>();
    public final Map<UUID, UUID> players = new HashMap<>();

    private final UUID defaultRole;
    private UUID owner;

    // Claim Management
    public int upkeepBuffer;
    public int upkeepCost;

    public Faction(String name, @NotNull BlockPos hearth, @NotNull UUID owner) {
        this(randomUUID(), name, hearth, owner);
    }

    public Faction(UUID factionID, String name, @NotNull BlockPos hearth, @NotNull UUID owner) {
        this.id = factionID;
        this.name = name;
        this.hearth = hearth;
        this.owner = owner;
        this.defaultRole = randomUUID();

        UUID ownerID = randomUUID();
        roles.put(ownerID, Role.generateOwner());
        players.put(owner, ownerID);

        roles.put(this.defaultRole, Role.generateMember());
    }

    public UUID getId(){
        return id;
    }

    public UUID getOwner(){
        return owner;
    }

    public UUID getDefaultRole() {
        return defaultRole;
    }

    public boolean changeRoles(UUID player, UUID role) {
        if (player == owner || !roles.containsKey(role) || !players.containsKey(player)) return false;
        players.put(player, role);
        return true;
    }

    public boolean changeOwner(UUID newOwner) {
        if (!players.containsKey(newOwner)) return false;
        UUID ownerRole = players.get(owner);
        owner = newOwner;
        players.put(newOwner, ownerRole);
        return true;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public static class Role {
        public String name;
        protected int permissions;
        private final boolean immutable;

        public enum PERMISSION_FLAG {
            CLAIM(1),
            UNCLAIM(1 << 1),
            INVITE(1 << 2),
            KICK(1 << 3),
            RENAME(1 << 4),
            DISBAND(1 << 5);

            PERMISSION_FLAG(int i) {
                bit = i;
            }

            public final int bit;
        }

        public Role(String name){
            this(name, false);
        }

        private Role(String name, boolean immutable) {
            this.name = name;
            this.immutable = immutable;
        }

        public boolean add(PERMISSION_FLAG flag) {
            if (immutable) return false;
            permissions |= flag.bit;
            return true;
        }

        public boolean addAll() {
            if (immutable) return false;
            for (PERMISSION_FLAG flag : PERMISSION_FLAG.values()) permissions |= flag.bit;
            return true;
        }

        public boolean remove(PERMISSION_FLAG flag) {
            if (immutable) return false;
            permissions &= ~flag.bit;
            return true;
        }

        public boolean removeAll() {
            if (immutable) return false;
            for (PERMISSION_FLAG flag : PERMISSION_FLAG.values()) permissions &= ~flag.bit;
            return true;
        }

        public boolean has(PERMISSION_FLAG flag) {
            return (permissions & flag.bit) != 0;
        }

        public CompoundTag save() {
            CompoundTag role = new CompoundTag();
            role.putString("name", name);
            role.putInt("permissions", permissions);
            return role;
        }

        public static Role load(CompoundTag roleTag) {
            Role role = new Role(roleTag.getString("name"));
            role.permissions = roleTag.getInt("permissions");
            return role;
        }

        public static Role generateOwner() {
            Role owner = new Role("Owner", true);
            owner.addAll();
            return owner;
        }

        public static Role generateMember() {
            return new Role("Member");
        }
    }
}
