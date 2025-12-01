package com.maketendo.creative_heads;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;


public final class CreativeHeads {
    public static final String MOD_ID = "creative_heads";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Map<String, String> CATEGORY_NAMES = Map.ofEntries(
            Map.entry("1", "Alphabet"),
            Map.entry("2", "Animals"),
            Map.entry("3", "Blocks"),
            Map.entry("4", "Decoration"),
            Map.entry("5", "Food & Drinks"),
            Map.entry("6", "Humans"),
            Map.entry("7", "Humanoid"),
            Map.entry("8", "Miscellaneous"),
            Map.entry("9", "Monsters"),
            Map.entry("10", "Plants"),
            Map.entry("11", "Helmets")
    );


    public static void init() {
        CreativeHeadsConfig.load();

        HeadFetcher.fetchAllHeads();
        CreativeHeadsTab.register();

        LOGGER.info("Successfully Initialised CreativeHeads Mod!");
    }
}
