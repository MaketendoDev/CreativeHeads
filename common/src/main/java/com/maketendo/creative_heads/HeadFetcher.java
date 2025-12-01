package com.maketendo.creative_heads;

import com.google.common.collect.ImmutableMultimap;
import com.google.gson.*;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.CompletableFuture;

public class HeadFetcher {

    private static final String API_URL =
            "https://minecraft-heads.com/api/heads/custom-heads?app_uuid=d7e9ffeb-1bd1-4955-9c75-a4fc89ea0860&value=true";

    private static final Map<String, List<ItemStack>> CATEGORY_HEADS = new HashMap<>();

    public static void fetchAllHeads() {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(API_URL).openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "Fabric-Mod");
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(15000);

            StringBuilder sb = new StringBuilder();
            try (Scanner sc = new Scanner(conn.getInputStream())) {
                while (sc.hasNextLine()) sb.append(sc.nextLine());
            }

            JsonElement parsed = JsonParser.parseString(sb.toString());
            JsonArray dataArray = getDataArray(parsed);
            if (dataArray == null) {
                CreativeHeads.LOGGER.error("API returned no data");
                return;
            }

            for (JsonElement el : dataArray) {
                JsonObject obj = el.getAsJsonObject();
                if (!obj.has("n") || !obj.has("u") || !obj.has("c"))
                    continue;

                String name = obj.get("n").getAsString();
                String category = obj.get("c").getAsString();
                String texture = obj.get("u").getAsString();

                ItemStack head = makeHead(name, texture, category);
                CATEGORY_HEADS.computeIfAbsent(category, k -> new ArrayList<>()).add(head);
            }

            CreativeHeads.LOGGER.info("Loaded " +
                    CATEGORY_HEADS.size() + " categories, " +
                    CATEGORY_HEADS.values().stream().mapToInt(List::size).sum() + " total heads.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    private static JsonArray getDataArray(JsonElement parsed) {
        if (parsed.isJsonObject() && parsed.getAsJsonObject().has("data"))
            return parsed.getAsJsonObject().getAsJsonArray("data");

        if (parsed.isJsonArray())
            return parsed.getAsJsonArray();

        return null;
    }



    private static ItemStack makeHead(String name, String textureId, String category) {
        ItemStack stack = new ItemStack(Items.PLAYER_HEAD);
        PropertyMap properties;

        String json = String.format(
                "{\"textures\":{\"SKIN\":{\"url\":\"https://textures.minecraft.net/texture/%s\"}}}",
                textureId
        );

        String encoded = Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
        ImmutableMultimap<String, Property> map =
                ImmutableMultimap.<String, Property>builder()
                        .put("textures", new Property("textures", encoded))
                        .build();

        properties = new PropertyMap(map);

        GameProfile profile = new GameProfile(UUID.randomUUID(), "head", properties);

        String displayName = CreativeHeadsConfig.INSTANCE
                .customCategoryNames
                .getOrDefault(category, category);

        stack.set(DataComponentTypes.PROFILE, ProfileComponent.ofStatic(profile));
        stack.set(
                DataComponentTypes.LORE,
                new LoreComponent(List.of(Text.literal("Category: " + displayName).formatted(Formatting.GRAY)))
        );


        if (name != null && !name.isEmpty()) {
            stack.set(DataComponentTypes.CUSTOM_NAME,
                    Text.literal(name.length() > 32 ? name.substring(0, 32) : name)
            );
        }

        return stack;
    }

    public static Map<String, List<ItemStack>> getCategoryHeads() {
        return CATEGORY_HEADS;
    }
}
