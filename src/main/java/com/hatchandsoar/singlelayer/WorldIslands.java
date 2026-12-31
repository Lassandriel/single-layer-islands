package com.hatchandsoar.singlelayer;

import com.mojang.logging.LogUtils;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

/**
 * The shape of the islands in the open world. A new world copies it from the
 * settings and keeps it, so a later change of the settings never cuts through
 * the islands of an old world. A world from before version 0.12.0 has no such
 * file and gets the values that were fixed until then.
 */
record WorldIslands(IslandConfig.Amount amount, IslandConfig.Size size, IslandConfig.Heights heights) {
    private static final WorldIslands DEFAULT = new WorldIslands(IslandConfig.Amount.NORMAL,
            IslandConfig.Size.NORMAL, IslandConfig.Heights.MIXED);
    private static final String FILE = "serverconfig/single_layer_islands-world.properties";

    private static volatile WorldIslands current = DEFAULT;

    static WorldIslands get() {
        return current;
    }

    /** Runs before the levels of the world exist, so before anything generates. */
    static void onServerAboutToStart(ServerAboutToStartEvent event) {
        MinecraftServer server = event.getServer();
        Path file = server.getWorldPath(LevelResource.ROOT).resolve(FILE);
        if (Files.exists(file)) {
            Properties values = new Properties();
            try (Reader reader = Files.newBufferedReader(file)) {
                values.load(reader);
            } catch (IOException | IllegalArgumentException e) {
                LogUtils.getLogger().error("Single Layer Islands cannot read {}, using the default islands", file, e);
            }
            current = new WorldIslands(value(values, "islandAmount", DEFAULT.amount),
                    value(values, "islandSize", DEFAULT.size), value(values, "islandHeights", DEFAULT.heights));
            return;
        }
        boolean newWorld = !server.getWorldData().overworldData().isInitialized();
        current = newWorld ? new WorldIslands(IslandConfig.ISLAND_AMOUNT.get(), IslandConfig.ISLAND_SIZE.get(),
                IslandConfig.ISLAND_HEIGHTS.get()) : DEFAULT;
        Properties values = new Properties();
        values.setProperty("islandAmount", current.amount.name());
        values.setProperty("islandSize", current.size.name());
        values.setProperty("islandHeights", current.heights.name());
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                values.store(writer, "The islands of this world. A change here cuts through islands at the border.");
            }
        } catch (IOException e) {
            LogUtils.getLogger().error("Single Layer Islands cannot write {}", file, e);
        }
    }

    private static <E extends Enum<E>> E value(Properties values, String name, E fallback) {
        try {
            return Enum.valueOf(fallback.getDeclaringClass(),
                    values.getProperty(name, fallback.name()).trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}
