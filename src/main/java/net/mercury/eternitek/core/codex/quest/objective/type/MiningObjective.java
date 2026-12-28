package net.mercury.eternitek.core.codex.quest.objective.type;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mercury.eternitek.core.EternitekCore;
import net.mercury.eternitek.core.codex.quest.objective.IntegerObjective;
import net.mercury.eternitek.core.codex.quest.objective.event.BlockMined;
import net.mercury.eternitek.core.registry.EternitekObjectives;
import net.minecraft.advancements.criterion.BlockPredicate;

public record MiningObjective(int amount, BlockPredicate predicate) implements IntegerObjective {

    public static final MapCodec<MiningObjective> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("amount").forGetter(MiningObjective::amount),
            BlockPredicate.CODEC.fieldOf("predicate").forGetter(MiningObjective::predicate)
    ).apply(instance, MiningObjective::new));

    @Override
    public Type<?> type() {
        return EternitekObjectives.MINING;
    }

    @Override
    public Integer goal() {
        return this.amount;
    }

    @Override
    public Integer fire(Integer current, Event event) {
        return event instanceof BlockMined(var block) && predicate.matches(block) ? current + 1 : current;
    }

}