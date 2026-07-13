package com.destinedtowander.hestia.common.index;

import com.destinedtowander.hestia.Hestia;
import com.destinedtowander.hestia.common.blocks.entity.HearthBlockEntity;
import com.destinedtowander.hestia.common.blocks.entity.PylonBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlockEntityTypes {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Hestia.MODID);

    public static final Supplier<BlockEntityType<HearthBlockEntity>> HEARTH_BLOCK_ENTITY = BLOCK_ENTITY_TYPES.register(
        "hearth_block_entity",
        // The block entity type.
        () -> BlockEntityType.Builder.of(
            HearthBlockEntity::new,
            ModBlocks.HEARTH.get()
        ).build(null)
    );

    public static final Supplier<BlockEntityType<PylonBlockEntity>> PYLON_BLOCK_ENTITY = BLOCK_ENTITY_TYPES.register(
        "pylon_block_entity",
        // The block entity type.
        () -> BlockEntityType.Builder.of(
            PylonBlockEntity::new,
            ModBlocks.PYLON_BONFIRE.get()
        ).build(null)
    );
}
