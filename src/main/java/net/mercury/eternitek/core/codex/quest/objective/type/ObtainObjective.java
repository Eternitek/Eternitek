package net.mercury.eternitek.core.codex.quest.objective.type;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mercury.eternitek.core.codex.quest.objective.IntegerObjective;
import net.mercury.eternitek.core.codex.quest.objective.event.ItemCollected;
import net.mercury.eternitek.core.registry.EternitekObjectives;
import net.minecraft.advancements.criterion.ItemPredicate;

public record ObtainObjective(int amount, ItemPredicate predicate) implements IntegerObjective {

    public static final MapCodec<ObtainObjective> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("amount").forGetter(ObtainObjective::amount),
            ItemPredicate.CODEC.fieldOf("predicate").forGetter(ObtainObjective::predicate)
    ).apply(instance, ObtainObjective::new));

    @Override
    public Type<?> type() {
        return EternitekObjectives.OBTAIN;
    }

    @Override
    public Integer goal() {
        return amount;
    }

    @Override
    public Integer fire(Integer current, Event event) {
        return event instanceof ItemCollected(var stack) && predicate.test(stack) ? current + 1 : current;
    }

}
