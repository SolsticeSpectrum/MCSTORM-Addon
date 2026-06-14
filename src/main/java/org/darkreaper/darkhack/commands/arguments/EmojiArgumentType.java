package org.darkreaper.darkhack.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.command.CommandSource;

import java.util.concurrent.CompletableFuture;

public class EmojiArgumentType implements ArgumentType<String> {

    public static final String[] emojis = new String[] {
        "shrug",
        "smirk",
        "angry",
        "wtf",
        "bruh",
        "dealwithit",
        "scared",
        "happy",
        "yay",
        "blush",
        "vibe",
        "wink",
        "doggo",
        "kitty",
        "kiss",
        "party",
        "tableflip",
        "angryflip",
        "dontflip",
        "unflip",
        "zombie",
    };

    public static EmojiArgumentType create() {
        return new EmojiArgumentType();
    }

    @Override
    public String parse(StringReader reader) throws CommandSyntaxException {
        return reader.readString();
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext context, SuggestionsBuilder builder) {
        return CommandSource.suggestMatching(emojis, builder);
    }
}
