package com.hatchandsoar.singlelayer;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import java.util.List;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * The settings as a command for operators: "/name settings" shows them,
 * "/name set option value" changes one and "/name reset" restores the defaults.
 */
final class SettingsCommand {
    private final ModConfigSpec spec;
    private final List<ModConfigSpec.ConfigValue<?>> options;
    /** Section of the settings file, and what to tell the player when one of its options changes. */
    private final String lateSection;
    private final String lateNote;

    SettingsCommand(ModConfigSpec spec, List<ModConfigSpec.ConfigValue<?>> options, String lateSection,
            String lateNote) {
        this.spec = spec;
        this.options = options;
        this.lateSection = lateSection;
        this.lateNote = lateNote;
    }

    LiteralArgumentBuilder<CommandSourceStack> build(String name) {
        LiteralArgumentBuilder<CommandSourceStack> set = Commands.literal("set");
        for (ModConfigSpec.ConfigValue<?> option : options) {
            set.then(change(option));
        }
        return Commands.literal(name).requires(source -> source.hasPermission(2))
                .then(Commands.literal("settings").executes(context -> show(context.getSource())))
                .then(set)
                .then(Commands.literal("reset").executes(context -> reset(context.getSource())));
    }

    @SuppressWarnings("unchecked")
    private LiteralArgumentBuilder<CommandSourceStack> change(ModConfigSpec.ConfigValue<?> option) {
        LiteralArgumentBuilder<CommandSourceStack> node = Commands.literal(name(option));
        Object standard = option.getDefault();
        if (standard instanceof Enum<?> value) {
            for (Object constant : value.getDeclaringClass().getEnumConstants()) {
                node.then(Commands.literal(((Enum<?>) constant).name()).executes(context ->
                        apply(context.getSource(), (ModConfigSpec.ConfigValue<Object>) option, constant)));
            }
            return node;
        }
        ArgumentType<?> type;
        if (standard instanceof Boolean) {
            type = BoolArgumentType.bool();
        } else {
            ModConfigSpec.ValueSpec valueSpec = spec.getSpec().get(option.getPath());
            ModConfigSpec.Range<Integer> range = valueSpec.getRange();
            type = IntegerArgumentType.integer(range.getMin(), range.getMax());
        }
        return node.then(Commands.argument("value", type).executes(context ->
                apply(context.getSource(), (ModConfigSpec.ConfigValue<Object>) option,
                        context.getArgument("value", standard.getClass()))));
    }

    private int show(CommandSourceStack source) {
        for (ModConfigSpec.ConfigValue<?> option : options) {
            boolean standard = option.get().equals(option.getDefault());
            source.sendSuccess(() -> Component.literal(name(option) + ": " + option.get()
                    + (standard ? "" : " (default: " + option.getDefault() + ")")), false);
        }
        return options.size();
    }

    private int apply(CommandSourceStack source, ModConfigSpec.ConfigValue<Object> option, Object value) {
        option.set(value);
        option.save();
        String note = option.getPath().getFirst().equals(lateSection) ? " " + lateNote : "";
        source.sendSuccess(() -> Component.literal(name(option) + " is now " + value + "." + note), true);
        return 1;
    }

    @SuppressWarnings("unchecked")
    private int reset(CommandSourceStack source) {
        for (ModConfigSpec.ConfigValue<?> option : options) {
            ((ModConfigSpec.ConfigValue<Object>) option).set(option.getDefault());
        }
        spec.save();
        source.sendSuccess(() -> Component.literal("All settings are back to their defaults. " + lateNote), true);
        return 1;
    }

    private static String name(ModConfigSpec.ConfigValue<?> option) {
        return option.getPath().getLast();
    }
}
