package com.destinedtowander.hestia.common.items;

import com.destinedtowander.hestia.common.claims.ChunkClaim;
import com.destinedtowander.hestia.common.claims.ClaimManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;

import java.util.Objects;

public class ClaimTesterItem extends Item {
    public ClaimTesterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return super.useOn(context);
        if (context.getLevel().isClientSide()) return InteractionResult.SUCCESS;
        ServerLevel server = (ServerLevel) context.getLevel();
        ChunkPos chunk = new ChunkPos(context.getClickedPos());
        ResourceLocation dimension = server.dimension().location();

        ClaimManager manager = ClaimManager.get(server);
        ChunkClaim claim = manager.getClaim(dimension, chunk);

        player.sendSystemMessage(Component.literal(dimension.toString()));
        player.sendSystemMessage(
            Component.literal("Coords ").append(
                Component.literal(chunk.toString()).withStyle(ChatFormatting.GRAY)
            )
        );
        if (claim != null) {
            player.sendSystemMessage(Component.literal("Claimed: ").withStyle(ChatFormatting.GREEN)
                .append(Objects.requireNonNull(manager.getFaction(claim.faction)).name));
            player.sendSystemMessage(Component.literal("Health [").withColor(0x24f061)
                .append(String.valueOf(claim.health)).withStyle(ChatFormatting.GREEN)
                .append("/").withColor(0x24f061)
                .append(String.valueOf(claim.maxHealth)).withStyle(ChatFormatting.DARK_GREEN)
                .append("]").withColor(0x24f061));
        } else player.sendSystemMessage(Component.literal("Unclaimed").withStyle(ChatFormatting.GREEN));
        return InteractionResult.SUCCESS;
    }
}
