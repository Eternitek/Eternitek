package net.mercury.eternitek.core.registry;

import net.mercury.eternitek.core.EternitekCore;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public class EternitekSounds {

    public static final SoundEvent BUTTON_PRESS = registerSound("button_press");

    public static void register() {

    }

    public static SoundEvent registerSound(String name) {
        Identifier id = EternitekCore.id(name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

}
