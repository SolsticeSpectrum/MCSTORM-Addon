package org.darkreaper.darkhack.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import meteordevelopment.meteorclient.commands.Command;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.command.CommandSource;
import net.minecraft.util.Util;

import java.awt.*;
import java.io.File;
import java.nio.file.Paths;

import static com.mojang.brigadier.Command.SINGLE_SUCCESS;

public class FolderCommand extends Command {

    // Constructor

    public FolderCommand() {
        super("folder", "Opens MCSTORM folder.", "open");
    }

    @Override
    public void build(LiteralArgumentBuilder<CommandSource> builder) {
        builder.executes(context -> {

            ChatUtils.info("Opening MCSTORM folder...");

            if (!GraphicsEnvironment.isHeadless()) System.setProperty("java.awt.headless", "false");

            Util.getOperatingSystem().open(new File(String.valueOf(Paths.get(MinecraftClient.getInstance().runDirectory.getPath(), "/meteor-client/mcstorm/"))));

            return SINGLE_SUCCESS;
        });
    }
}
