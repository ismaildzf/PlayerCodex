package com.veno.playercodex.platform;

import com.veno.playercodex.core.model.PlayerVitalData;
import com.veno.playercodex.network.VitalNetworkPayloads;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.Objects;

/**
 * Loader-agnostic SPI bridge implemented by Fabric, NeoForge, and Forge adapters.
 */
public final class VitalPlatformServices {
    private static PersistenceAdapter persistence;
    private static NetworkAdapter network = new NoOpNetworkAdapter();

    private VitalPlatformServices() {}

    public interface PersistenceAdapter {
        PlayerVitalData getData(ServerPlayer player);
        void setData(ServerPlayer player, PlayerVitalData data);
    }

    public interface NetworkAdapter {
        void sendSync(ServerPlayer player, VitalNetworkPayloads.S2CSyncVitalPayload payload);
        void sendLevelUpToast(ServerPlayer player, VitalNetworkPayloads.S2CLevelUpToastPayload payload);
        void sendCritSpark(ServerPlayer attacker, Entity target, VitalNetworkPayloads.S2CCritSparkPayload payload);
    }

    private static final class NoOpNetworkAdapter implements NetworkAdapter {
        @Override
        public void sendSync(ServerPlayer player, VitalNetworkPayloads.S2CSyncVitalPayload payload) {}

        @Override
        public void sendLevelUpToast(ServerPlayer player, VitalNetworkPayloads.S2CLevelUpToastPayload payload) {}

        @Override
        public void sendCritSpark(ServerPlayer attacker, Entity target, VitalNetworkPayloads.S2CCritSparkPayload payload) {}
    }

    public static void registerPersistence(PersistenceAdapter adapter) {
        persistence = Objects.requireNonNull(adapter, "adapter");
    }

    public static void registerNetwork(NetworkAdapter adapter) {
        network = Objects.requireNonNull(adapter, "adapter");
    }

    public static PersistenceAdapter persistence() {
        if (persistence == null) {
            throw new IllegalStateException("PlayerCodex PersistenceAdapter not registered yet");
        }
        return persistence;
    }

    public static NetworkAdapter network() {
        return network;
    }
}
