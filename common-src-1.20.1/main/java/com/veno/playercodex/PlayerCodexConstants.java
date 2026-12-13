package com.veno.playercodex;

import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PlayerCodexConstants {
    public static final String MOD_ID = "playercodex";
    public static final Logger LOGGER = LoggerFactory.getLogger("PlayerCodex");

    private PlayerCodexConstants() {}

    @SuppressWarnings("removal")
    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
