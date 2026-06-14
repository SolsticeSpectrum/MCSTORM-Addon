package org.darkreaper.darkhack.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import meteordevelopment.meteorclient.commands.Command;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import net.minecraft.command.CommandSource;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import org.darkreaper.darkhack.utils.FileMang;

import static com.mojang.brigadier.Command.SINGLE_SUCCESS;

public class ItemListCommand extends Command {

    // Constructor

    public ItemListCommand() {
        super("itemlist", "Makes a txt file with all item IDs.", "ids");
    }

    @Override
    public void build(LiteralArgumentBuilder<CommandSource> builder) {
        builder.executes(context -> {

            StringBuilder stringBuilder = new StringBuilder();
            for (Item item : Registries.ITEM) {
                stringBuilder.append(Registries.ITEM.getId(item).getPath());
                stringBuilder.append('\n');
            }

            if (FileMang.fileExists("itemlist.txt")) FileMang.deleteFile("itemlist.txt");

            FileMang.createEmptyFile("itemlist.txt");
            FileMang.appendFile("itemlist.txt", stringBuilder.toString());

            ChatUtils.info("Saved item list as: itemlist.txt");

            return SINGLE_SUCCESS;
        });
    }
}
