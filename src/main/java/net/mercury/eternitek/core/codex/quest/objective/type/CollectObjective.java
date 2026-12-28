package net.mercury.eternitek.core.codex.quest.objective.type;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mercury.eternitek.core.codex.quest.objective.IntegerObjective;
import net.mercury.eternitek.core.registry.EternitekObjectives;
import net.minecraft.advancements.criterion.ItemPredicate;

public record CollectObjective(int amount, ItemPredicate predicate) implements IntegerObjective {

    public static final MapCodec<CollectObjective> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("amount").forGetter(CollectObjective::amount),
            ItemPredicate.CODEC.fieldOf("predicate").forGetter(CollectObjective::predicate)
    ).apply(instance, CollectObjective::new));

    @Override
    public Type<?> type() {
        return EternitekObjectives.COLLECT;
    }

    @Override
    public Integer goal() {
        return amount;
    }

    @Override
    public Integer fire(Integer current, Event event) {
        return 0;
    }

}
