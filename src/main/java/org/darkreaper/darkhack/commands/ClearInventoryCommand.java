package org.darkreaper.darkhack.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import meteordevelopment.meteorclient.commands.Command;
import net.minecraft.command.CommandSource;
import net.minecraft.screen.slot.SlotActionType;

import static com.mojang.brigadier.Command.SINGLE_SUCCESS;
import static meteordevelopment.meteorclient.MeteorClient.mc;

public class ClearInventoryCommand extends Command {

    // Constructor

    public ClearInventoryCommand() {
        super("clearinv", "Clears your inventory.", "cli");
    }

    @Override
    public void build(LiteralArgumentBuilder<CommandSource> builder) {
        builder.executes(context -> {

            for (int i = 9; i < 45; i++) {
                mc.interactionManager.clickSlot(mc.player.currentScreenHandler.syncId, i, 69, SlotActionType.SWAP, mc.player);
            }

            return SINGLE_SUCCESS;
        });
    }
}
