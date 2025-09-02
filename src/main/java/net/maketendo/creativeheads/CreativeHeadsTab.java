package net.maketendo.creativeheads;

import net.maketendo.creativeheads.HeadFetcher;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class CreativeHeadsTab {
    public static ItemGroup CUSTOM_TAB;

    public static void register() {
        CUSTOM_TAB = Registry.register(
                Registries.ITEM_GROUP,
                Identifier.of("creativeheads", "heads_tab"),
                ItemGroup.create(null, -1)
                        .displayName(Text.literal("Custom Heads"))
                        .icon(() -> new ItemStack(Items.PLAYER_HEAD))
                        .entries((displayContext, entries) -> {
                            for (ItemStack head : HeadFetcher.getHeads()) {
                                entries.add(head);
                            }
                        })
                        .build()
        );
    }
}
