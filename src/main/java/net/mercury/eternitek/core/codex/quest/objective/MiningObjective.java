package net.mercury.eternitek.core.codex.quest.objective;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mercury.eternitek.core.registry.EternitekObjectives;
import net.minecraft.advancements.criterion.BlockPredicate;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;

public record MiningObjective(int amount, BlockPredicate predicate) implements IntegerObjective {

    public static final MapCodec<MiningObjective> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("amount").forGetter(MiningObjective::amount),
            BlockPredicate.CODEC.fieldOf("predicate").forGetter(MiningObjective::predicate)
    ).apply(instance, MiningObjective::new));

    @Override
    public Integer getGoal() {
        return this.amount;
    }

    @Override
    public Type<?> getType() {
        return EternitekObjectives.MINING;
    }

    @Override
    public boolean isValid(ObjectiveContext context) {
        BlockInWorld block = context.block();
        return block != null && predicate.matches(block);
    }

}