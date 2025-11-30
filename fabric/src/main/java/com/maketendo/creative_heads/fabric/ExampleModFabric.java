package com.maketendo.creative_heads.fabric;

import net.fabricmc.api.ModInitializer;

import com.maketendo.creative_heads.CreativeHeads;

public final class ExampleModFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        // This code runs as soon as Minecraft is in a mod-load-ready state.
        // However, some things (like resources) may still be uninitialized.
        // Proceed with mild caution.

        // Run our common setup.
        CreativeHeads.init();
    }
}
