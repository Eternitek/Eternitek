package net.mercury.eternitek.core.codex.quest.objective;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.mercury.eternitek.core.registry.EternitekRegistries;

public interface Objective<T> {

    Codec<Objective<?>> CODEC = EternitekRegistries.OBJECTIVE.byNameCodec()
            .dispatch("objective", Objective::getType, Type::codec);

    T getGoal();
    Type<?> getType();
    boolean isValid(ObjectiveContext context);

    record Type<T extends Objective<?>>(MapCodec<T> codec) {}

    interface Progress<T> {
        Objective<T> getObjective();
        boolean isCompleted();
        void advance();
    }

}
