package net.mercury.eternitek.core.codex.quest.objective;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import net.mercury.eternitek.core.EternitekCore;
import net.mercury.eternitek.core.registry.EternitekRegistries;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

import javax.swing.text.html.HTML;
import java.util.Optional;

public interface Objective<T> {

    Codec<Objective<?>> CODEC = EternitekRegistries.OBJECTIVE.byNameCodec()
            .dispatch("objective", Objective::type, Type::codec);

    Type<?> type();
    Codec<T> progressCodec();

    T initial();
    T goal();

    T fire(T current, Objective.Event event);

    boolean isComplete(T progress);
    default boolean isComplete(@Nullable Dynamic<?> saved) {
        return isComplete(read(saved));
    }

    default T read(@Nullable Dynamic<?> saved) {
        if (saved == null) return initial();
        return progressCodec().parse(saved).result().orElseGet(this::initial);
    }

    default Optional<Dynamic<?>> advance(@Nullable Dynamic<?> saved, Event event, DynamicOps<Tag> ops) {
        T original = read(saved);
        if (isComplete(original)) return Optional.empty();
        T modified = fire(original, event);
        if (modified.equals(original)) return Optional.empty();
        return progressCodec().encodeStart(ops, modified)
                .resultOrPartial(EternitekCore.LOGGER::error)
                .map(tag -> new Dynamic<>(ops, tag));
    }

    record Type<T extends Objective<?>>(MapCodec<T> codec) {}

    interface Event {}

}
