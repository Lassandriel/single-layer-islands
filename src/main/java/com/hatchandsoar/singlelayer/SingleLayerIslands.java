package com.hatchandsoar.singlelayer;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Turns the stacked layers of Aetherial Islands into one open layer. Most of it
 * is world generation data in the jar's data folder. The code only makes the
 * islands adjustable, see {@link IslandLayer}, and switches structures off with
 * the small data packs in the folder "packs".
 */
@Mod(SingleLayerIslands.MOD_ID)
public final class SingleLayerIslands {
    public static final String MOD_ID = "single_layer_islands";

    private static final DeferredRegister<MapCodec<? extends DensityFunction>> DENSITY_FUNCTIONS =
            DeferredRegister.create(Registries.DENSITY_FUNCTION_TYPE, MOD_ID);

    static {
        DENSITY_FUNCTIONS.register("island_layer", () -> IslandLayer.CODEC);
    }

    public SingleLayerIslands(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, IslandConfig.SPEC);
        DENSITY_FUNCTIONS.register(modBus);
        modBus.addListener(SingleLayerIslands::onAddPacks);
        NeoForge.EVENT_BUS.addListener(WorldIslands::onServerAboutToStart);
        NeoForge.EVENT_BUS.addListener(SingleLayerIslands::onRegisterCommands);
    }

    private static void onAddPacks(AddPackFindersEvent event) {
        if (event.getPackType() == PackType.SERVER_DATA) {
            addPackUnless(event, IslandConfig.MINESHAFTS, "no_mineshafts", "Single Layer Islands: no mineshafts");
            addPackUnless(event, IslandConfig.SHIPWRECKS, "no_shipwrecks", "Single Layer Islands: no shipwrecks");
            addPackUnless(event, IslandConfig.TRIAL_CHAMBERS, "no_trial_chambers",
                    "Single Layer Islands: no trial chambers");
        }
    }

    private static void addPackUnless(AddPackFindersEvent event, ModConfigSpec.BooleanValue wanted, String pack,
            String title) {
        if (!wanted.get()) {
            event.addPackFinders(ResourceLocation.fromNamespaceAndPath(MOD_ID, "packs/" + pack),
                    PackType.SERVER_DATA, Component.literal(title), PackSource.BUILT_IN, true, Pack.Position.TOP);
        }
    }

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(new SettingsCommand(IslandConfig.SPEC, IslandConfig.ALL, "newWorlds",
                "The options islandAmount, islandSize and islandHeights only apply to new worlds.")
                .build("singlelayerislands"));
    }
}
