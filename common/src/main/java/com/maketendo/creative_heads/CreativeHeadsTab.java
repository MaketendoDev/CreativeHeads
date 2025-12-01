package com.maketendo.creative_heads;

import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;

public class CreativeHeadsTab {
    public static void register() {

        if (CreativeHeadsConfig.INSTANCE.singleTab) {

            Registry.register(Registries.ITEM_GROUP,
                    Identifier.of(CreativeHeads.MOD_ID, "all_heads"),
                    ItemGroup.create(null, -1)
                            .displayName(Text.literal("Custom Heads"))
                            .icon(() -> new ItemStack(Items.PLAYER_HEAD))
                            .entries((ctx, entries) -> {
                                HeadFetcher.getCategoryHeads().values().forEach(entries::addAll);
                            })
                            .build()
            );

            return;
        }

        // Multi-tabs
        for (var entry : HeadFetcher.getCategoryHeads().entrySet()) {

            String category = entry.getKey();
            String displayName = CreativeHeadsConfig.INSTANCE
                    .customCategoryNames
                    .getOrDefault(category, category);
            List<ItemStack> stacks = entry.getValue();

            Registry.register(Registries.ITEM_GROUP,
                    Identifier.of(CreativeHeads.MOD_ID, category),
                    ItemGroup.create(null, -1)
                            .displayName(Text.literal("Heads: " + displayName))
                            .icon(() -> stacks.get(0))
                            .entries((ctx, entries) -> entries.addAll(stacks))
                            .build()
            );
        }

    }
}
