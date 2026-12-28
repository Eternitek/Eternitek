package net.mercury.eternitek.core.data.eternitek;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricCodecDataProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.mercury.eternitek.core.codex.quest.Quest;
import net.mercury.eternitek.core.codex.quest.objective.Objective;
import net.mercury.eternitek.core.registry.EternitekRegistries;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public abstract class QuestProvider extends FabricDynamicRegistryProvider {

    private final Map<Identifier, Quest> toRegister;

    protected QuestProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
        this.toRegister = new HashMap<>();
    }

    @Override
    protected void configure(HolderLookup.Provider registries, Entries entries) {
        QuestBuilder builder = new QuestBuilder(this);
        generateQuests(builder, registries);
        for (Identifier id : toRegister.keySet()) {
            entries.add(ResourceKey.create(EternitekRegistries.QUEST_KEY, id), toRegister.get(id));
        }
    }

    protected void register(Identifier id, Quest quest) {
        this.toRegister.put(id, quest);
    }

    protected abstract void generateQuests(QuestBuilder builder, HolderLookup.Provider registries);

    protected static class QuestBuilder {

        private Identifier id;
        private Component name;
        private List<Component> description;
        private Map<Identifier, Objective<?>> objectives;

        private final QuestProvider parent;

        public QuestBuilder(QuestProvider parent) {
            this.parent = parent;
            this.description = new ArrayList<>();
            this.objectives = new HashMap<>();
        }

        public QuestBuilder id(Identifier id) {
            this.id = id;
            return this;
        }

        public QuestBuilder id(String id) {
            this.id = Identifier.parse(id);
            return this;
        }

        public QuestBuilder name(Component name) {
            this.name = name;
            return this;
        }

        public QuestBuilder name(String name) {
            this.name = Component.literal(name);
            return this;
        }

        public QuestBuilder description(List<Component> description) {
            this.description = description;
            return this;
        }

        public QuestBuilder description(Component line) {
            this.description.add(line);
            return this;
        }

        public QuestBuilder objective(Identifier id, Objective<?> objective) {
            this.objectives.put(id, objective);
            return this;
        }

        public QuestBuilder build() {
            Quest result = new Quest(this.id, this.name, this.description, this.objectives);
            this.parent.register(this.id, result);
            this.id = null;
            this.name = null;
            this.description = new ArrayList<>();
            this.objectives = new HashMap<>();
            return this;
        }

    }

}
