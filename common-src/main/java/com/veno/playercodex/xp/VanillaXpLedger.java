package com.veno.playercodex.xp;

import com.veno.playercodex.core.math.VanillaXpMath;
import net.minecraft.network.protocol.game.ClientboundSetExperiencePacket;
import net.minecraft.server.level.ServerPlayer;

/**
 * Server-authoritative Vanilla XP point ledger.
 * Reads and deducts exact XP points (never raw levels) and immediately syncs the XP bar packet.
 */
public final class VanillaXpLedger {
    private VanillaXpLedger() {}

    public static long getExactPoints(ServerPlayer player) {
        return VanillaXpMath.totalXpPoints(player.experienceLevel, player.experienceProgress);
    }

    public static boolean hasAtLeast(ServerPlayer player, long requiredPoints) {
        return getExactPoints(player) >= Math.max(0L, requiredPoints);
    }

    public static boolean tryDeductPoints(ServerPlayer player, long costPoints) {
        if (costPoints <= 0L) {
            return true;
        }
        long current = getExactPoints(player);
        if (current < costPoints) {
            return false;
        }
        setExactPoints(player, current - costPoints);
        return true;
    }

    public static void setExactPoints(ServerPlayer player, long newTotalPoints) {
        VanillaXpMath.LevelState state = VanillaXpMath.fromTotalXpPoints(newTotalPoints);
        player.experienceLevel = state.level();
        player.experienceProgress = state.progress();
        player.totalExperience = state.totalExperienceInt();
        if (player.connection != null) {
            player.connection.send(new ClientboundSetExperiencePacket(
                    player.experienceProgress,
                    player.totalExperience,
                    player.experienceLevel
            ));
        }
    }
}
