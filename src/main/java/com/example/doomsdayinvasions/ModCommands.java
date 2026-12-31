package com.example.doomsdayinvasions;

import com.mojang.brigadier.arguments.BoolArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationEvents;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class ModCommands {
    private ModCommands() {
    }

    public static void init() {
        CommandRegistrationEvents.COMMAND.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("doomsday")
                    .requires(source -> source.hasPermission(2))
                    .then(Commands.literal("status").executes(ctx -> {
                        boolean active = InvasionManager.hasActiveIncursions();
                        ctx.getSource().sendSuccess(() -> Component.literal(
                                "Fused: " + DoomsdayConfig.fused
                                        + " | Active incursions: " + (active ? "YES" : "none")), false);
                        return 1;
                    }))
                    .then(Commands.literal("fuse")
                            .requires(source -> source.hasPermission(2))
                            .executes(ctx -> {
                                if (!DoomsdayConfig.fused) {
                                    DoomsdayConfig.fused = true;
                                    InvasionManager.stopAllInvasions();
                                }
                                ctx.getSource().sendSuccess(() -> Component.literal(
                                        "Dimensions fused. Incursions disabled."), true);
                                return 1;
                            }))
                    .then(Commands.literal("setFused")
                            .then(Commands.argument("fused", BoolArgumentType.bool())
                                    .executes(ctx -> {
                                        DoomsdayConfig.fused = BoolArgumentType.getBool(ctx, "fused");
                                        ctx.getSource().sendSuccess(() -> Component.literal(
                                                "fused = " + DoomsdayConfig.fused), true);
                                        return 1;
                                    }))));
        });
    }
}
