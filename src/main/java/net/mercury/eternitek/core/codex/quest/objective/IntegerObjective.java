package net.mercury.eternitek.core.codex.quest.objective;

import com.mojang.serialization.Codec;

public interface IntegerObjective extends Objective<Integer> {

    @Override
    default Codec<Integer> progressCodec() {
        return Codec.INT;
    }

    @Override
    default Integer initial() {
        return 0;
    }

    @Override
    default boolean isComplete(Integer progress) {
        return progress >= goal();
    }

}
