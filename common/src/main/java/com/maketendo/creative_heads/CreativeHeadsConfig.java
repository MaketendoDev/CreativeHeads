package com.maketendo.creative_heads;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.HashMap;
import java.util.Map;

public class CreativeHeadsConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File FILE = new File("config/creative_heads.json");

    public boolean singleTab = false;
    public Map<String, String> customCategoryNames = new HashMap<>();

    public static CreativeHeadsConfig INSTANCE = new CreativeHeadsConfig();

    public static void load() {
        try {
            if (!FILE.exists()) {
                System.out.println("Creating default config...");
                INSTANCE.customCategoryNames.putAll(CreativeHeads.CATEGORY_NAMES);
                save();
                return;
            }

            try (FileReader reader = new FileReader(FILE)) {
                INSTANCE = GSON.fromJson(reader, CreativeHeadsConfig.class);
            }

            System.out.println("Loaded config.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        try {
            FILE.getParentFile().mkdirs();
            try (FileWriter writer = new FileWriter(FILE)) {
                GSON.toJson(INSTANCE, writer);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
