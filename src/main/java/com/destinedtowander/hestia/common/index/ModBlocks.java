package com.destinedtowander.hestia.common.index;

import com.destinedtowander.hestia.common.blocks.PylonBlock;
import com.destinedtowander.hestia.common.blocks.HearthBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

import static com.destinedtowander.hestia.Hestia.MODID;
import static com.destinedtowander.hestia.common.index.ModItems.ITEMS;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);

    public static final DeferredBlock<Block> HEARTH;
    public static final DeferredBlock<Block> PYLON_BONFIRE;

    static {
        HEARTH = registerBlock("hearth", () -> new HearthBlock(
            BlockBehaviour.Properties.of()
                .strength(1.5F, 1200F)
        ));
        PYLON_BONFIRE = registerBlock("pylon_bonfire", () -> new PylonBlock(
            BlockBehaviour.Properties.of()
                .strength(1.5F, 1200F)
        ));
    }

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<? extends T> properties){
        DeferredBlock<T> registeredBlock = BLOCKS.register(name, properties);
        ITEMS.register(name, () -> new BlockItem(registeredBlock.get(), new Item.Properties()));
        return registeredBlock;
    }
}
