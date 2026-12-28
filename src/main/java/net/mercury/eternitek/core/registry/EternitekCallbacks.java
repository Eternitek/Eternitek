package net.mercury.eternitek.core.registry;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.PlayerPickItemEvents;
import net.mercury.eternitek.core.codex.quest.objective.event.BlockMined;
import net.mercury.eternitek.core.codex.quest.objective.event.ItemCollected;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import org.jspecify.annotations.Nullable;

public class EternitekCallbacks {

    public static void register() {
        PlayerBlockBreakEvents.BEFORE.register(EternitekCallbacks::beforeBlockBreak);
    }

    public static boolean beforeBlockBreak(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity) {
        EternitekComponents.QUESTS.get(player).fireEvent(new BlockMined(new BlockInWorld(level, pos, true)));
        return true;
    }

    public static void onItemAdded(Player player, ItemStack itemStack) {
        EternitekComponents.QUESTS.get(player).fireEvent(new ItemCollected(itemStack));
    }

}
