package net.mercury.eternitek.core.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.mercury.eternitek.core.codex.quest.Quest;
import net.mercury.eternitek.core.codex.quest.objective.Objective;
import net.mercury.eternitek.core.command.suggestion.QuestSuggestionProvider;
import net.mercury.eternitek.core.component.QuestsComponent;
import net.mercury.eternitek.core.registry.EternitekComponents;
import net.mercury.eternitek.core.registry.EternitekRegistries;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class QuestCommand {

    public static void register(
            CommandDispatcher<CommandSourceStack> dispatcher,
            CommandBuildContext registryAccess,
            Commands.CommandSelection environment
    ) {

        dispatcher.register(
                Commands.literal("quest")
                        .then(Commands.literal("list").executes(QuestCommand::list))
                        .then(Commands.literal("start")
                                .then(Commands.argument("quest", IdentifierArgument.id()).suggests(new QuestSuggestionProvider()).executes(QuestCommand::start)))
                        .then(Commands.literal("clear")
                                .then(Commands.literal("active").executes(QuestCommand::clearActive))
                                .then(Commands.literal("completed").executes(QuestCommand::clearCompleted)))
                        .then(Commands.literal("progress")
                                .then(Commands.argument("quest", IdentifierArgument.id()).suggests(new QuestSuggestionProvider()).executes(QuestCommand::progress)))
        );

    }

    public static int list(CommandContext<CommandSourceStack> context) {

        RegistryAccess registryAccess = context.getSource().registryAccess();
        Optional<Registry<Quest>> optional = registryAccess.lookup(EternitekRegistries.QUEST_KEY);
        if (optional.isEmpty()) {
            context.getSource().sendFailure(Component.literal("No quests found!"));
            return -1;
        }

        Registry<Quest> registry = optional.get();
        for (Quest quest : registry) {

            Identifier id = registry.getKey(quest);
            Component name = quest.name();
            List<Component> description = quest.description();
            Map<Identifier, Objective<?>> objectives = quest.objectives();

            Component text = name.plainCopy()
                    .append(" (" + id.toString() + ")\n")
                    .append(description.stream().reduce(Component.empty(), (a, b) -> a.plainCopy().append(Component.literal("\n")).append(b)));

            context.getSource().sendSystemMessage(text);

        }

        return 1;

    }

    public static int start(CommandContext<CommandSourceStack> context) {
        if (!context.getSource().isPlayer()) return -1;
        Identifier quest = context.getArgument("quest", Identifier.class);
        EternitekComponents.QUESTS.get(context.getSource().getPlayer()).startQuest(quest);
        return 1;
    }

    public static int clearActive(CommandContext<CommandSourceStack> context) {
        if (!context.getSource().isPlayer()) return -1;
        EternitekComponents.QUESTS.get(context.getSource().getPlayer()).clearActive();
        return 1;
    }

    public static int clearCompleted(CommandContext<CommandSourceStack> context) {
        if (!context.getSource().isPlayer()) return -1;
        EternitekComponents.QUESTS.get(context.getSource().getPlayer()).clearCompleted();
        return 1;
    }

    public static int progress(CommandContext<CommandSourceStack> context) {
        if (!context.getSource().isPlayer()) return -1;
        Identifier quest = context.getArgument("quest", Identifier.class);
        QuestsComponent component = EternitekComponents.QUESTS.get(context.getSource().getPlayer());
        if (!component.getActive().containsKey(quest)) return -1;

        

        return 1;
    }

}
