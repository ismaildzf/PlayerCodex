package com.veno.playercodex.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.veno.playercodex.PlayerCodexConstants;
import com.veno.playercodex.core.model.StatDefinition;
import com.veno.playercodex.core.model.StatDefinitionCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StatDataLoader extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    public static final String DIRECTORY = "playercodex_stats";

    public StatDataLoader() {
        super(GSON, DIRECTORY);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> entries, ResourceManager resourceManager, ProfilerFiller profiler) {
        List<StatDefinition> loaded = new ArrayList<>();
        for (Map.Entry<ResourceLocation, JsonElement> entry : entries.entrySet()) {
            ResourceLocation key = entry.getKey();
            JsonElement json = entry.getValue();
            if (!json.isJsonObject()) {
                PlayerCodexConstants.LOGGER.warn("Skipping non-object PlayerCodex stat file: {}", key);
                continue;
            }
            try {
                StatDefinition def = StatDefinitionCodec.fromJsonObject(json.getAsJsonObject());
                loaded.add(def);
            } catch (Exception ex) {
                PlayerCodexConstants.LOGGER.error("Failed to parse PlayerCodex stat definition {}: {}", key, ex.getMessage());
            }
        }
        StatRegistry.replaceAll(loaded);
        PlayerCodexConstants.LOGGER.info("Loaded {} PlayerCodex stat definition(s).", StatRegistry.size());
    }
}
