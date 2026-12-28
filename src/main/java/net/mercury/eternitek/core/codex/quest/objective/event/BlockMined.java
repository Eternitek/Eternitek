package net.mercury.eternitek.core.codex.quest.objective.event;

import net.mercury.eternitek.core.codex.quest.objective.Objective;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;

public record BlockMined(BlockInWorld block) implements Objective.Event {}