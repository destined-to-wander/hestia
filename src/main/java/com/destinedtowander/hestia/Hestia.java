package com.destinedtowander.hestia;

import com.destinedtowander.hestia.common.claims.ChunkClaim;
import com.destinedtowander.hestia.common.claims.ClaimManager;
import com.destinedtowander.hestia.common.datagen.ModModelGenerator;
import com.destinedtowander.hestia.common.index.ModBlockEntityTypes;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

import static com.destinedtowander.hestia.common.index.ModBlocks.*;
import static com.destinedtowander.hestia.common.index.ModItems.ITEMS;

@Mod(Hestia.MODID)
public class Hestia {
    public static final String MODID = "hestia";
    public static final Logger LOGGER = LogUtils.getLogger();

    // Create a Deferred Register to hold CreativeModeTabs which will all be registered under the "hestia" namespace
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // Creates a creative tab with the id "hestia:example_tab" for the example item, that is placed after the combat tab
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> HESTIA_CREATIVE_TAB = CREATIVE_MODE_TABS.register("hestia_tab", () -> CreativeModeTab.builder()
        .title(Component.translatable("itemGroup.hestia")) //The language key for the title of your CreativeModeTab
        .withTabsBefore(CreativeModeTabs.COMBAT)
        .icon(() -> HEARTH.asItem().getDefaultInstance())
        .displayItems(
            (parameters, output) -> ITEMS.getEntries().forEach(
                (item)-> output.accept(item.get())
            )
        ).build());

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public Hestia(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        // Register the Deferred Register to the mod event bus so blocks get registered
        BLOCKS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so items get registered
        ITEMS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so tabs get registered
        CREATIVE_MODE_TABS.register(modEventBus);

        ModBlockEntityTypes.BLOCK_ENTITY_TYPES.register(modEventBus);

        NeoForge.EVENT_BUS.register(this);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("Common Setup");
    }

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(HEARTH.asItem());
        }
    }

    @SubscribeEvent
    private void addCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        // View faction stats
        dispatcher.register(
            Commands.literal("faction").requires(source -> source.hasPermission(2)).then(
                Commands.literal("view").executes(
                    context -> {
                        ServerLevel level = context.getSource().getLevel();
                        ClaimManager manager = ClaimManager.get(level);

                        ServerPlayer player = context.getSource().getPlayerOrException();
                        BlockPos pos = player.blockPosition();
                        /*

                        player.sendSystemMessage(Component.literal(dimension.toString()));
                        player.sendSystemMessage(
                            Component.literal("Coords ").append(
                                Component.literal(chunk.toString()).withStyle(ChatFormatting.GRAY)
                            )
                        );
                        if (claim != null) {
                            player.sendSystemMessage(Component.literal("Claimed").withStyle(ChatFormatting.GREEN));
                            player.sendSystemMessage(Component.literal("Health [").withColor(0x24f061)
                                .append(String.valueOf(claim.health)).withStyle(ChatFormatting.GREEN)
                                .append("/").withColor(0x24f061)
                                .append(String.valueOf(claim.maxHealth)).withStyle(ChatFormatting.DARK_GREEN)
                                .append("]").withColor(0x24f061));
                        } else player.sendSystemMessage(Component.literal("Unclaimed").withStyle(ChatFormatting.GREEN));
                         */
                        return 1;
                    }
                )
            )
        );

        dispatcher.register(
            Commands.literal("hestia").requires(source -> source.hasPermission(2)).then(
                Commands.literal("unclaim").executes(
                    context -> {
                        ServerLevel level = context.getSource().getLevel();
                        ClaimManager manager = ClaimManager.get(level);

                        ServerPlayer player = context.getSource().getPlayerOrException();
                        BlockPos pos = player.blockPosition();

                        manager.unClaim(level.dimension().location(), pos);
                        /*

                        player.sendSystemMessage(Component.literal(dimension.toString()));
                        player.sendSystemMessage(
                            Component.literal("Coords ").append(
                                Component.literal(chunk.toString()).withStyle(ChatFormatting.GRAY)
                            )
                        );
                        if (claim != null) {
                            player.sendSystemMessage(Component.literal("Claimed").withStyle(ChatFormatting.GREEN));
                            player.sendSystemMessage(Component.literal("Health [").withColor(0x24f061)
                                .append(String.valueOf(claim.health)).withStyle(ChatFormatting.GREEN)
                                .append("/").withColor(0x24f061)
                                .append(String.valueOf(claim.maxHealth)).withStyle(ChatFormatting.DARK_GREEN)
                                .append("]").withColor(0x24f061));
                        } else player.sendSystemMessage(Component.literal("Unclaimed").withStyle(ChatFormatting.GREEN));
                         */
                        return 1;
                    }
                )
            )
        );
    }

    @SubscribeEvent
    public void onBlockEvent(BlockEvent.BlockToolModificationEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            ClaimManager manager = ClaimManager.get(level);
            BlockPos pos = event.getPos();
            ChunkClaim claim = manager.getClaim(level.dimension().location(), pos);
            if (claim == null || claim.health <= 0) return;
            if (manager.playerPartOfFaction(event.getPlayer().getUUID(), claim.faction)) return;
            event.setCanceled(true);
        }

    }

    @SubscribeEvent
    public void onPlace(BlockEvent.FarmlandTrampleEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            ClaimManager manager = ClaimManager.get(level);
            BlockPos pos = event.getPos();
            ChunkClaim claim = manager.getClaim(level.dimension().location(), pos);
            if (claim == null || claim.health <= 0) return;
            Entity entity = event.getEntity();
            if (entity instanceof Player player && manager.playerPartOfFaction(player.getUUID(), claim.faction)) return;
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            ClaimManager manager = ClaimManager.get(level);
            BlockPos pos = event.getPos();
            ChunkClaim claim = manager.getClaim(level.dimension().location(), pos);
            if (claim == null || claim.health <= 0) return;
            Entity entity = event.getEntity();
            if (entity instanceof Player player && manager.playerPartOfFaction(player.getUUID(), claim.faction)) return;
            event.setCanceled(true);
        }
    }

    /*
    @SubscribeEvent
    public void onFluidPlace(BlockEvent.FluidPlaceBlockEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            ClaimManager manager = ClaimManager.get(level);
            BlockPos pos = event.getPos();
            ChunkClaim claim = manager.getClaim(level.dimension().location(), pos);
            if (claim == null || claim.health <= 0) return;
            event.setCanceled(true);
        }
    }*/

    @SubscribeEvent
    public void onBlockBroken(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel level) {
            ClaimManager manager = ClaimManager.get(level);
            BlockPos pos = event.getPos();
            ChunkClaim claim = manager.getClaim(level.dimension().location(), pos);

            if (claim == null || claim.health <= 0) return;
            Player player = event.getPlayer();
            if (manager.playerPartOfFaction(player.getUUID(), claim.faction)) return;
            event.setCanceled(true);
            claim.health -= 1;
        }
    }

    @SubscribeEvent
    public void onDetonation(ExplosionEvent.Detonate event) {
        if (event.getLevel() instanceof ServerLevel level) {
            ClaimManager manager = ClaimManager.get(level);

            Entity entity = event.getExplosion().getIndirectSourceEntity();

            event.getAffectedBlocks().removeIf(pos -> {
                ChunkClaim claim = manager.getClaim(level.dimension().location(), pos);
                if (claim == null || claim.health <= 0 || (entity instanceof Player player && manager.playerPartOfFaction(player.getUUID(), claim.faction))) return false;

                BlockState state = level.getBlockState(pos);
                if (state.getDestroySpeed(level, pos) < 0 || level.getBlockState(pos).isAir()) return false;
                claim.health -= 1;
                return true;
            });
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // Do something when the server starts
        LOGGER.info("Starting Server");
    }
}
