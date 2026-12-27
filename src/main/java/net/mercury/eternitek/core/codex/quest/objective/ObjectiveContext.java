package net.mercury.eternitek.core.codex.quest.objective;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;

public record ObjectiveContext(@Nullable ItemStack item, @Nullable BlockInWorld block, @Nullable Entity entity) {}