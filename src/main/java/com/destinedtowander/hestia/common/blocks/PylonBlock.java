package com.destinedtowander.hestia.common.blocks;

import com.destinedtowander.hestia.common.blocks.entity.PylonBlockEntity;
import com.destinedtowander.hestia.common.claims.ClaimManager;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.UUID;

public class PylonBlock extends Block implements EntityBlock {
    public PylonBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PylonBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (level.isClientSide()) return;

        ClaimManager manager = ClaimManager.get((ServerLevel) level);

        PylonBlockEntity blockEntity = (PylonBlockEntity) level.getBlockEntity(pos);
        if (blockEntity == null || !(placer instanceof Player player)) return;

        blockEntity.attemptClaim(manager.getPlayerFaction(player.getUUID()),5);

        super.setPlacedBy(level, pos, state, placer, stack);
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {
        return super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        PylonBlockEntity blockEntity = (PylonBlockEntity) level.getBlockEntity(pos);
        if (blockEntity != null) blockEntity.onDestroyed();
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
