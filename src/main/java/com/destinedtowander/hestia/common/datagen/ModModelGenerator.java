package com.destinedtowander.hestia.common.datagen;

import com.destinedtowander.hestia.Hestia;
import com.destinedtowander.hestia.common.index.ModBlocks;
import com.destinedtowander.hestia.common.index.ModItems;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.model.generators.BlockModelProvider;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = Hestia.MODID)
public class ModModelGenerator {

    @SubscribeEvent // on the mod event bus
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

        // other providers here
        generator.addProvider(
            event.includeClient(),
            new ModBlockModelProvider(output, existingFileHelper)
        );
        generator.addProvider(
            event.includeClient(),
            new ModItemModelProvider(output, existingFileHelper)
        );
    }

    public static class ModBlockModelProvider extends BlockStateProvider {
        public ModBlockModelProvider(PackOutput output, ExistingFileHelper exFileHelper) {
            super(output, Hestia.MODID, exFileHelper);
        }

        @Override
        protected void registerStatesAndModels() {
            //simpleBlock(ModBlocks.HEARTH.get());
            //simpleBlock(ModBlocks.PYLON_BONFIRE.get());

        }
    }

    public static class ModItemModelProvider extends ItemModelProvider {
        public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
            super(output, Hestia.MODID, existingFileHelper);
        }

        @Override
        protected void registerModels() {
            //simpleBlockItem(ModBlocks.HEARTH.getId());
            //simpleBlockItem(ModBlocks.PYLON_BONFIRE.getId());

            withExistingParent(ModItems.CLAIM_TESTER.getId().toString(), mcLoc("item/generated")).texture("layer0", "minecraft:item/blaze_rod");
        }
    }
}
