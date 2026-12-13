package com.veno.playercodex.fabric;

import com.veno.playercodex.PlayerCodexConstants;
import com.veno.playercodex.data.StatDataLoader;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.resources.ResourceLocation;

public final class FabricStatReloadListener extends StatDataLoader implements IdentifiableResourceReloadListener {
    private static final ResourceLocation FABRIC_ID = PlayerCodexConstants.id("stat_definitions");

    @Override
    public ResourceLocation getFabricId() {
        return FABRIC_ID;
    }
}
