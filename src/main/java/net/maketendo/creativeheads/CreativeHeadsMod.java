package net.maketendo.creativeheads;

import net.fabricmc.api.ModInitializer;

public class CreativeHeadsMod implements ModInitializer {

    public static final String MOD_ID = "minecraft_heads";

    @Override
    public void onInitialize() {
        HeadFetcher.fetchAllHeads();
        CreativeHeadsTab.register();
    }
}
