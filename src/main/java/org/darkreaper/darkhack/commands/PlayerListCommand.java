package org.darkreaper.darkhack.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import meteordevelopment.meteorclient.commands.Command;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.command.CommandSource;
import org.darkreaper.darkhack.utils.FileMang;

import static com.mojang.brigadier.Command.SINGLE_SUCCESS;
import static meteordevelopment.meteorclient.MeteorClient.mc;

public class PlayerListCommand extends Command {

    // Constructor

    public PlayerListCommand() {
        super("playerlist", "Makes an html file with all players.", "players");
    }

    @Override
    public void build(LiteralArgumentBuilder<CommandSource> builder) {
        builder.executes(context -> {

            StringBuilder stringBuilder = new StringBuilder();
            for (PlayerListEntry player : mc.player.networkHandler.getPlayerList()) {
                stringBuilder.append("<li class=\"player\">" + player.getProfile().getName() + "</li>\n");
            }

            if (FileMang.fileExists("playerlist.html")) FileMang.deleteFile("playerlist.html");

            FileMang.createEmptyFile("playerlist.html");
            FileMang.appendFile("playerlist.html", stringBuilder.toString());

            ChatUtils.info("Saved player list as: playerlist.html");

            return SINGLE_SUCCESS;
        });
    }
}
