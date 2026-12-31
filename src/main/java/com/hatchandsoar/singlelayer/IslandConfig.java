package com.hatchandsoar.singlelayer;

import java.util.List;
import java.util.Locale;

import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.TranslatableEnum;

/**
 * All settings. They can be changed in the mod list, in
 * config/single_layer_islands-common.toml and with the command
 * /singlelayerislands.
 */
public final class IslandConfig {
    /** How much of the world is land. The number is added to the island noise, land is where the sum is above 0. */
    public enum Amount implements TranslatableEnum {
        VERY_FEW(-0.425), FEW(-0.3), NORMAL(-0.2), MANY(-0.1), VERY_MANY(0.0);

        final double offset;

        Amount(double offset) {
            this.offset = offset;
        }

        @Override
        public Component getTranslatedName() {
            return label("amount", this);
        }
    }

    /** How large one island is. A larger noise scale makes smaller islands. */
    public enum Size implements TranslatableEnum {
        SMALL(1.3), NORMAL(0.85), LARGE(0.6), VERY_LARGE(0.4);

        final double scale;

        Size(double scale) {
            this.scale = scale;
        }

        @Override
        public Component getTranslatedName() {
            return label("size", this);
        }
    }

    /** Which of the layers 2 to 5 of Aetherial Islands are used, from low to high. */
    public enum Heights implements TranslatableEnum {
        MIXED(2, 3, 4, 5), LOW(2, 3), HIGH(4, 5), ALL_THE_SAME(3);

        final int[] layers;

        Heights(int... layers) {
            this.layers = layers;
        }

        @Override
        public Component getTranslatedName() {
            return label("heights", this);
        }
    }

    public static final ModConfigSpec.EnumValue<Amount> ISLAND_AMOUNT;
    public static final ModConfigSpec.EnumValue<Size> ISLAND_SIZE;
    public static final ModConfigSpec.EnumValue<Heights> ISLAND_HEIGHTS;

    public static final ModConfigSpec.BooleanValue MINESHAFTS;
    public static final ModConfigSpec.BooleanValue SHIPWRECKS;
    public static final ModConfigSpec.BooleanValue TRIAL_CHAMBERS;

    public static final ModConfigSpec SPEC;

    /** In the order of the file. The command lists them like this too. */
    public static final List<ModConfigSpec.ConfigValue<?>> ALL;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        section(builder, "newWorlds", "These only apply to worlds you create from now on.",
                "Every world remembers its own values in serverconfig/single_layer_islands-world.properties.");
        ISLAND_AMOUNT = option(builder, "islandAmount", "How many islands there are, and how close together.",
                "VERY_FEW is the amount of the original Aetherial Islands.")
                .defineEnum("islandAmount", Amount.NORMAL);
        ISLAND_SIZE = option(builder, "islandSize", "How large the islands and the gaps between them are.")
                .defineEnum("islandSize", Size.NORMAL);
        ISLAND_HEIGHTS = option(builder, "islandHeights", "At which heights islands float.",
                "MIXED: changes from region to region. LOW: about Y 50 to 100. HIGH: about Y 140 to 190.",
                "ALL_THE_SAME: everywhere about Y 100. Ocean islands always stay at sea level, Y 63.")
                .defineEnum("islandHeights", Heights.MIXED);
        builder.pop();

        section(builder, "structures", "These apply the next time a world is opened, to areas nobody has visited yet.");
        MINESHAFTS = option(builder, "mineshafts", "Generate mineshafts. They often hang halfway into the void.")
                .define("mineshafts", false);
        SHIPWRECKS = option(builder, "shipwrecks", "Generate shipwrecks. They often hang halfway into the void.")
                .define("shipwrecks", false);
        TRIAL_CHAMBERS = option(builder, "trialChambers",
                "Generate trial chambers inside the islands. Large ones can stick out, wrapped in rock.")
                .define("trialChambers", true);
        builder.pop();

        SPEC = builder.build();
        ALL = List.of(ISLAND_AMOUNT, ISLAND_SIZE, ISLAND_HEIGHTS, MINESHAFTS, SHIPWRECKS, TRIAL_CHAMBERS);
    }

    private IslandConfig() {
    }

    private static Component label(String option, Enum<?> value) {
        return Component.translatable(SingleLayerIslands.MOD_ID + "." + option + "."
                + value.name().toLowerCase(Locale.ROOT));
    }

    private static void section(ModConfigSpec.Builder builder, String name, String... comment) {
        builder.comment(comment).translation(SingleLayerIslands.MOD_ID + ".configuration." + name).push(name);
    }

    private static ModConfigSpec.Builder option(ModConfigSpec.Builder builder, String name, String... comment) {
        return builder.comment(comment).translation(SingleLayerIslands.MOD_ID + ".configuration." + name);
    }
}
