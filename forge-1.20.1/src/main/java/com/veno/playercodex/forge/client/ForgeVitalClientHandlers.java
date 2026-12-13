package com.veno.playercodex.forge.client;

import com.veno.playercodex.client.state.ClientVitalCache;
import com.veno.playercodex.network.VitalNetworkPayloads;

/**
 * Isolated Forge 1.20.1 client packet dispatcher invoked via DistExecutor.unsafeRunWhenOn(Dist.CLIENT, ...).
 */
public final class ForgeVitalClientHandlers {
    private ForgeVitalClientHandlers() {}

    public static void onSync(VitalNetworkPayloads.S2CSyncVitalPayload payload) {
        ClientVitalCache.handleSync(payload);
    }

    public static void onToast(VitalNetworkPayloads.S2CLevelUpToastPayload payload) {
        ClientVitalCache.handleLevelUpToast(payload);
    }

    public static void onCritSpark(VitalNetworkPayloads.S2CCritSparkPayload payload) {
        ClientVitalCache.handleCritSpark(payload);
    }
}
