package com.veno.playercodex.persistence;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.veno.playercodex.core.model.PlayerVitalData;

import java.util.Map;

public final class PlayerVitalDataCodec {
    private PlayerVitalDataCodec() {}

    public static final Codec<PlayerVitalData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("schema_version", PlayerVitalData.CURRENT_SCHEMA_VERSION).forGetter(PlayerVitalData::schemaVersion),
            Codec.INT.optionalFieldOf("rpg_level", 0).forGetter(PlayerVitalData::rpgLevel),
            Codec.INT.optionalFieldOf("unspent_points", 0).forGetter(PlayerVitalData::unspentPoints),
            Codec.INT.optionalFieldOf("refund_points", 0).forGetter(PlayerVitalData::refundPoints),
            Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("stats", Map.of()).forGetter(PlayerVitalData::statLevels)
    ).apply(instance, PlayerVitalData::new));
}
