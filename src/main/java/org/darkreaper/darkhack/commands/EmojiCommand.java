package org.darkreaper.darkhack.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import meteordevelopment.meteorclient.commands.Command;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import net.minecraft.command.CommandSource;
import org.darkreaper.darkhack.commands.arguments.EmojiArgumentType;

import static com.mojang.brigadier.Command.SINGLE_SUCCESS;

public class EmojiCommand extends Command {

    // Constructor

    public EmojiCommand() {
        super("emoji", "Sends emoji to chat.", "em");
    }

    @Override
    public void build(LiteralArgumentBuilder<CommandSource> builder) {
        builder.then(argument("emoji", EmojiArgumentType.create()).executes(context -> {

            String emoji = context.getArgument("emoji", String.class);

            if (emoji.equalsIgnoreCase("shrug")) ChatUtils.sendPlayerMsg("¯\\_(ツ)_/¯");
            if (emoji.equalsIgnoreCase("smirk")) ChatUtils.sendPlayerMsg("(´°‿ʖ´°)");
            if (emoji.equalsIgnoreCase("angry")) ChatUtils.sendPlayerMsg("(ಠ益ಠ)");
            if (emoji.equalsIgnoreCase("wtf")) ChatUtils.sendPlayerMsg("(゜-゜)");
            if (emoji.equalsIgnoreCase("bruh")) ChatUtils.sendPlayerMsg("(¬_¬)");
            if (emoji.equalsIgnoreCase("dealwithit")) ChatUtils.sendPlayerMsg("(▀ˉL▀ˉ)");
            if (emoji.equalsIgnoreCase("scared")) ChatUtils.sendPlayerMsg("(ಠ_ಠ)");
            if (emoji.equalsIgnoreCase("happy")) ChatUtils.sendPlayerMsg("(ᵔ ‿ʖ ᵔ)");
            if (emoji.equalsIgnoreCase("yay")) ChatUtils.sendPlayerMsg("(｡◕‿◕｡)");
            if (emoji.equalsIgnoreCase("blush")) ChatUtils.sendPlayerMsg("(✿◠‿◠)");
            if (emoji.equalsIgnoreCase("vibe")) ChatUtils.sendPlayerMsg("~(˘▾˘~)");
            if (emoji.equalsIgnoreCase("wink")) ChatUtils.sendPlayerMsg("(◕‿↼)");
            if (emoji.equalsIgnoreCase("doggo")) ChatUtils.sendPlayerMsg("(ᵔᴥᵔ)");
            if (emoji.equalsIgnoreCase("kitty")) ChatUtils.sendPlayerMsg("(^•ﻌ•^)");
            if (emoji.equalsIgnoreCase("kiss")) ChatUtils.sendPlayerMsg("(￣3￣)");
            if (emoji.equalsIgnoreCase("party")) ChatUtils.sendPlayerMsg("♪ ┗( ･o･)┓ ♪");
            if (emoji.equalsIgnoreCase("tableflip")) ChatUtils.sendPlayerMsg("(╯°□°）╯︵ ┻━┻");
            if (emoji.equalsIgnoreCase("angryflip")) ChatUtils.sendPlayerMsg("┻━┻ ︵ヽ(`Д´)ﾉ︵ ┻━┻");
            if (emoji.equalsIgnoreCase("dontflip")) ChatUtils.sendPlayerMsg("┳━┳ ¯\\_(ツ)");
            if (emoji.equalsIgnoreCase("unflip")) ChatUtils.sendPlayerMsg("┳━┳ ノ(°-°ノ)");
            if (emoji.equalsIgnoreCase("zombie")) ChatUtils.sendPlayerMsg("[¬°-°]¬");

            return SINGLE_SUCCESS;
        }));
    }
}
