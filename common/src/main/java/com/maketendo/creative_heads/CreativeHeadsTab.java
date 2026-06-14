package com.maketendo.creative_heads;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CreativeHeadsTab {

    public static final DeferredRegister<ItemGroup> GROUPS =
            DeferredRegister.create(CreativeHeads.MOD_ID, RegistryKeys.ITEM_GROUP);

    public static final List<RegistrySupplier<ItemGroup>> REGISTERED = new ArrayList<>();

    public static void init() {
        GROUPS.register();

        Map<String, List<ItemStack>> categories = HeadFetcher.getCategoryHeads();

        if (CreativeHeadsConfig.INSTANCE.singleTab) {
            REGISTERED.add(
                    GROUPS.register("all_heads", () ->
                            ItemGroup.create(ItemGroup.Row.TOP, 0)
                                    .displayName(Text.literal("Custom Heads"))
                                    .icon(() -> new ItemStack(Items.PLAYER_HEAD))
                                    .entries((ctx, entries) ->
                                            categories.values().forEach(entries::addAll)
                                    )
                                    .build()
                    )
            );
            return;
        }

        int column = 0;

        for (var entry : categories.entrySet()) {

            String id = entry.getKey();
            List<ItemStack> stacks = entry.getValue();

            if (stacks.isEmpty()) continue;

            String displayName = CreativeHeadsConfig.INSTANCE
                    .customCategoryNames
                    .getOrDefault(id, id);

            int tabColumn = column++ % 9;

            REGISTERED.add(
                    GROUPS.register(id, () ->
                            ItemGroup.create(ItemGroup.Row.TOP, tabColumn)
                                    .displayName(Text.literal("Heads: " + displayName))
                                    .icon(() -> stacks.get(0))
                                    .entries((ctx, entries) -> entries.addAll(stacks))
                                    .build()
                    )
            );
        }
    }
}
