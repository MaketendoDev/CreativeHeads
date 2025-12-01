package com.maketendo.creative_heads.fabric.compat;

import com.maketendo.creative_heads.CreativeHeads;
import com.maketendo.creative_heads.CreativeHeadsConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.Map;

public class CreativeHeadsClothConfig {

    public static Screen getConfigScreen(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Text.of("CreativeHeads"));

        ConfigCategory general = builder.getOrCreateCategory(Text.of("General"));
        ConfigEntryBuilder entryBuilder = builder.entryBuilder();

        general.addEntry(entryBuilder.startBooleanToggle(
                        Text.literal("Singular Tab"),
                        CreativeHeadsConfig.INSTANCE.singleTab
                )
                .requireRestart()
                .setDefaultValue(false)
                .setTooltip(Text.literal("When enabled instead of having multiple tabs for each head category \n" +
                        "there is only one tab with all the player heads inside (like v1.0.0 - 1.0.2)"))
                .setSaveConsumer(newValue -> {
                    CreativeHeadsConfig.INSTANCE.singleTab = newValue;
                    CreativeHeadsConfig.save();
                    CreativeHeadsConfig.load();
                })
                .build());


        ConfigCategory categories = builder.getOrCreateCategory(Text.of("Custom Category Names"));
        for (Map.Entry<String, String> entry : CreativeHeadsConfig.INSTANCE.customCategoryNames.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();

            String displayName = CreativeHeads.CATEGORY_NAMES
                    .getOrDefault(key, key);

            categories.addEntry(entryBuilder.startStrField(
                            Text.literal("Category: " + key + " (" + displayName + ")"),
                            value
                    )
                    .requireRestart()
                    .setDefaultValue(CreativeHeads.CATEGORY_NAMES.get(key))
                    .setTooltip(Text.literal("This will change the category name (tab) to what you set here." + key))
                    .setSaveConsumer(newValue -> {
                        CreativeHeadsConfig.INSTANCE.customCategoryNames.put(key, newValue);
                        CreativeHeadsConfig.save();
                        CreativeHeadsConfig.load();
                    })
                    .build());
        }

        return builder.build();
    }

}
