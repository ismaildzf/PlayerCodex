package com.veno.playercodex.neoforge.client;

import com.veno.playercodex.client.state.ClientVitalCache;
import com.veno.playercodex.network.VitalNetworkPayloads;

/**
 * Isolated client payload dispatch target so dedicated servers never load ClientVitalCache.
 */
public final class PlayerCodexNeoForgeClientPayloads {
    private PlayerCodexNeoForgeClientPayloads() {}

    public static void onSync(VitalNetworkPayloads.S2CSyncVitalPayload payload) {
        ClientVitalCache.handleSync(payload);
    }

    public static void onLevelUpToast(VitalNetworkPayloads.S2CLevelUpToastPayload payload) {
        ClientVitalCache.handleLevelUpToast(payload);
    }

    public static void onCritSpark(VitalNetworkPayloads.S2CCritSparkPayload payload) {
        ClientVitalCache.handleCritSpark(payload);
    }
}
