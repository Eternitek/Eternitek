package net.mercury.eternitek.core.codex.quest.objective.event;

import net.mercury.eternitek.core.codex.quest.objective.Objective;
import net.minecraft.world.item.ItemStack;

public record ItemCollected(ItemStack item) implements Objective.Event {}