package net.maketendo.creativeheads;

import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;

import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.CompletableFuture;

public class HeadFetcher {
    private static final String API_URL = "https://minecraft-heads.com/api/heads/custom-heads?app_uuid=d7e9ffeb-1bd1-4955-9c75-a4fc89ea0860&value=true"; // example
    private static final List<ItemStack> heads = new ArrayList<>();

    public static CompletableFuture<Void> fetchAllHeads() {
        return CompletableFuture.runAsync(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(API_URL).openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("User-Agent", "Fabric-Mod");
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(15000);

                StringBuilder sb = new StringBuilder();
                try (Scanner scanner = new Scanner(conn.getInputStream())) {
                    while (scanner.hasNextLine()) {
                        sb.append(scanner.nextLine());
                    }
                }
                String raw = sb.toString();

//                System.out.println("[CreativeHeads] Raw API Response: " +
//                        raw.substring(0, Math.min(300, raw.length())));

                JsonReader reader = new JsonReader(new java.io.StringReader(raw));
                reader.setLenient(true);
                JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();

                if (!root.has("data") || !root.get("data").isJsonArray()) {
                    System.err.println("[CreativeHeads] No 'data' array in API response!");
                    return;
                }

                JsonArray data = root.getAsJsonArray("data");
                for (JsonElement el : data) {
                    JsonObject obj = el.getAsJsonObject();
                    String name = obj.get("n").getAsString();
                    String texture = obj.get("u").getAsString();
                    heads.add(makeHead(name, texture));
                }

                System.out.println("[CreativeHeads] Loaded " + heads.size() + " heads from API.");
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private static ItemStack makeHead(String name, String textureId) {
        ItemStack stack = new ItemStack(Items.PLAYER_HEAD);
        stack.setCustomName(Text.literal(name != null ? name : "Head"));

        GameProfile profile = new GameProfile(UUID.randomUUID(), name != null ? name : "Head");
        String json = String.format(
                "{\"textures\":{\"SKIN\":{\"url\":\"https://textures.minecraft.net/texture/%s\"}}}",
                textureId
        );
        String encoded = Base64.getEncoder().encodeToString(json.getBytes(StandardCharsets.UTF_8));
        profile.getProperties().put("textures", new Property("textures", encoded));

        NbtCompound skullOwner = new NbtCompound();
        skullOwner.putUuid("Id", profile.getId());
        skullOwner.putString("Name", profile.getName());

        NbtCompound properties = new NbtCompound();
        NbtCompound textureEntry = new NbtCompound();
        textureEntry.putString("Value", encoded);
        properties.put("textures", new NbtList());
        ((NbtList) properties.get("textures")).add(textureEntry);
        skullOwner.put("Properties", properties);

        NbtCompound stackTag = stack.getOrCreateNbt();
        stackTag.put("SkullOwner", skullOwner);

        return stack;
    }


    public static List<ItemStack> getHeads() {
        return heads;
    }
}
