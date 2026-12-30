package net.mercury.eternitek.core.data;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.mercury.eternitek.core.EternitekCore;
import net.mercury.eternitek.core.codex.quest.objective.type.MiningObjective;
import net.mercury.eternitek.core.codex.quest.objective.type.ObtainObjective;
import net.mercury.eternitek.core.data.eternitek.QuestProvider;
import net.minecraft.advancements.criterion.BlockPredicate;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

public class EternitekQuestProvider extends QuestProvider {

    public EternitekQuestProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void generateQuests(QuestBuilder builder, HolderLookup.Provider registries) {

        builder.name("Small Forge")
                .id(EternitekCore.id("small_forge"))
                .objective(EternitekCore.id("mine_iron"), new MiningObjective(
                        150,
                        BlockPredicate.Builder
                                .block()
                                .of(registries.lookupOrThrow(Registries.BLOCK), BlockTags.IRON_ORES)
                                .build()
                ))
                .objective(EternitekCore.id("smelt_metals"), new ObtainObjective(
                        80,
                        ItemPredicate.Builder
                                .item()
                                .of(registries.lookupOrThrow(Registries.ITEM), Items.IRON_INGOT)
                                .build()
                ))
                .build();

    }

    @Override
    public String getName() {
        return "Quest Provider";
    }
}
