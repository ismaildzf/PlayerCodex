package com.veno.playercodex.client;

import com.veno.playercodex.PlayerCodexConstants;

public final class PlayerCodexClientInit {
    private PlayerCodexClientInit() {}

    public static void init() {
        PlayerCodexConstants.LOGGER.info("PlayerCodex client bootstrap ready.");
    }
}
