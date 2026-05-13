package com.destinedtowander.hestia.common.factions;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static java.util.UUID.randomUUID;

public class Faction {
    @NotNull
    public BlockPos hearth;
    private String name;
    private final UUID id;

    // World
    public final Set<BlockPos> pylons = new HashSet<>();

    // Player Management
    public final Map<UUID, Role> roles = new HashMap<>();
    public final Map<UUID, UUID> players = new HashMap<>();

    public int upkeepBuffer;
    public int upkeepCost;

    public Faction(String name, @NotNull BlockPos hearth) {
        this(randomUUID(), name, hearth);
    }

    public Faction(UUID factionID, String name, @NotNull BlockPos hearth) {
        this.id = factionID;
        this.name = name;
        this.hearth = hearth;
    }

    public UUID getId(){
        return id;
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

        public enum PERMISSION_FLAG {
            INVITE(1),
            KICK(1 << 1),
            BAN(1 << 2),
            RENAME(1 << 3);

            PERMISSION_FLAG(int i) {
                bit = i;
            }

            public final int bit;
        }

        public Role(String name){
            this.name = name;
        }

        public void add(PERMISSION_FLAG flag) {
            permissions |= (1 << flag.bit);
        }

        public void remove(PERMISSION_FLAG flag) {
            permissions &= ~(1 << flag.bit);
        }

        public boolean has(PERMISSION_FLAG flag) {
            return (permissions & (1 << flag.bit)) != 0;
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
    }
}
