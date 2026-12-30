package net.mercury.eternitek.core.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import net.mercury.eternitek.core.codex.quest.Quest;
import net.mercury.eternitek.core.codex.quest.objective.Objective;
import net.mercury.eternitek.core.registry.EternitekComponents;
import net.mercury.eternitek.core.registry.EternitekRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.entity.RespawnableComponent;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class QuestsComponent implements AutoSyncedComponent, RespawnableComponent<QuestsComponent> {

    private static final Codec<Map<Identifier, Map<Identifier, Dynamic<?>>>> ACTIVE_CODEC =
            Codec.unboundedMap(Identifier.CODEC, Codec.unboundedMap(Identifier.CODEC, Codec.PASSTHROUGH));
    private static final Codec<List<Identifier>> COMPLETED_CODEC = Identifier.CODEC.listOf();

    private final Map<Identifier, Map<Identifier, Dynamic<?>>> active = new HashMap<>();
    private final List<Identifier> completed = new ArrayList<>();
    private final Player player;

    public QuestsComponent(Player player) {
        this.player = player;
    }

    public void startQuest(Identifier id) {
        if (completed.contains(id) || active.containsKey(id)) return;
        active.put(id, new HashMap<>());
        EternitekComponents.QUESTS.sync(player);
    }

    public void clearActive() {
        active.clear();
    }

    public void clearCompleted() {
        completed.clear();
    }

    public Map<Identifier, Map<Identifier, Dynamic<?>>> getActive() {
        return Map.copyOf(active);
    }

    public void fireEvent(Objective.Event event) {

        DynamicOps<Tag> ops = player.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        List<Identifier> finished = new ArrayList<>();
        AtomicBoolean sync = new AtomicBoolean(false);

        for (Map.Entry<Identifier, Map<Identifier, Dynamic<?>>> entry : active.entrySet()) {

            ResourceKey<Quest> entryId = ResourceKey.create(EternitekRegistries.QUEST_KEY, entry.getKey());
            player.registryAccess().get(entryId).ifPresent(ref -> {

                Quest quest = ref.value();

                Map<Identifier, Dynamic<?>> saved = entry.getValue();

                for(Map.Entry<Identifier, Objective<?>> objective : quest.objectives().entrySet()) {
                    Optional<Dynamic<?>> next = objective.getValue().advance(saved.get(objective.getKey()), event, ops);
                    if (next.isPresent()) {
                        saved.put(objective.getKey(), next.get());
                        sync.set(true);
                    }
                }

                if (quest.objectives().entrySet().stream().allMatch(objective ->
                        objective.getValue().isComplete(saved.get(objective.getKey())))) {
                    finished.add(entry.getKey());
                }

            });

        }

        for (Identifier id : finished) {
            active.remove(id);
            completed.add(id);
            sync.set(true);
        }

        if (sync.get()) EternitekComponents.QUESTS.sync(player);

    }

    @Override
    public void readData(ValueInput input) {
        active.clear();
        completed.clear();
        input.read("active", ACTIVE_CODEC).ifPresent(map ->
                map.forEach((id, progress) -> active.put(id, new HashMap<>(progress))));
        input.read("completed", COMPLETED_CODEC).ifPresent(completed::addAll);
    }

    @Override
    public void writeData(ValueOutput output) {
        output.store("active", ACTIVE_CODEC, active);
        output.store("completed", COMPLETED_CODEC, completed);
    }

    @Override
    public boolean shouldSyncWith(ServerPlayer player) {
        return player.is(this.player);
    }

}
