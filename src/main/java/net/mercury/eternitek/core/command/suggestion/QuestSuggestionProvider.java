package net.mercury.eternitek.core.command.suggestion;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.mercury.eternitek.core.codex.quest.Quest;
import net.mercury.eternitek.core.registry.EternitekRegistries;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class QuestSuggestionProvider implements SuggestionProvider<CommandSourceStack> {

    @Override
    public CompletableFuture<Suggestions> getSuggestions(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) throws CommandSyntaxException {

        RegistryAccess registryAccess = context.getSource().registryAccess();
        Optional<Registry<Quest>> optional = registryAccess.lookup(EternitekRegistries.QUEST_KEY);
        if (optional.isEmpty()) return builder.buildFuture();

        Registry<Quest> registry = optional.get();
        for (Quest quest : registry) {
            builder.suggest(registry.getKey(quest).toString());
        }

        return builder.buildFuture();

    }

}
