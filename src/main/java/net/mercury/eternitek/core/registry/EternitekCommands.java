package net.mercury.eternitek.core.registry;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.mercury.eternitek.core.command.QuestCommand;

public class EternitekCommands {

    public static void register() {

        CommandRegistrationCallback.EVENT.register(QuestCommand::register);

    }

}
