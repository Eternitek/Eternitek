package net.mercury.eternitek.core.codex.quest;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mercury.eternitek.core.EternitekCore;
import net.mercury.eternitek.core.codex.quest.objective.Objective;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;

import java.util.List;
import java.util.Map;

public record Quest(
        Identifier id,
        Component name,
        List<Component> description,
        Map<Identifier, Objective<?>> objectives
) {

    public static final Codec<Quest> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Identifier.CODEC.fieldOf("id").forGetter(Quest::id),
            ComponentSerialization.CODEC.fieldOf("name").forGetter(Quest::name),
            ComponentSerialization.CODEC.listOf().fieldOf("description").forGetter(Quest::description),
            ExtraCodecs.strictUnboundedMap(Identifier.CODEC, Objective.CODEC).fieldOf("objectives").forGetter(Quest::objectives)
    ).apply(instance, Quest::new));

}
