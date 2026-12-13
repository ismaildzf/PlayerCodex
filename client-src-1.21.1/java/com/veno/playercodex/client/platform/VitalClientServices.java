package com.veno.playercodex.client.platform;

import java.util.Objects;

/**
 * Loader-agnostic client network bridge so VitalCodexScreen and client widgets
 * compile identically across Fabric and NeoForge without loader-specific imports.
 */
public final class VitalClientServices {
    private static ClientNetworkSender network = new NoOpSender();

    private VitalClientServices() {}

    public interface ClientNetworkSender {
        void requestSync();
        void sendLevelUp();
        void sendAllocate(String statId);
        void sendRefund(String statId);
    }

    private static final class NoOpSender implements ClientNetworkSender {
        @Override
        public void requestSync() {}

        @Override
        public void sendLevelUp() {}

        @Override
        public void sendAllocate(String statId) {}

        @Override
        public void sendRefund(String statId) {}
    }

    public static void registerNetwork(ClientNetworkSender sender) {
        network = Objects.requireNonNull(sender, "sender");
    }

    public static ClientNetworkSender network() {
        return network;
    }
}
