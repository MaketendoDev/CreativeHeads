package com.maketendo.creative_heads.neoforge;

import net.neoforged.fml.common.Mod;

import com.maketendo.creative_heads.CreativeHeads;

@Mod(CreativeHeads.MOD_ID)
public final class ExampleModNeoForge {
    public ExampleModNeoForge() {
        // Run our common setup.
        CreativeHeads.init();
    }
}
