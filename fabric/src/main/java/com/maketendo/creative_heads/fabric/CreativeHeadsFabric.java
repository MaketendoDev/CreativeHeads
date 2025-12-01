package com.maketendo.creative_heads.fabric;

import net.fabricmc.api.ModInitializer;

import com.maketendo.creative_heads.CreativeHeads;

public final class CreativeHeadsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        CreativeHeads.init();
    }
}
