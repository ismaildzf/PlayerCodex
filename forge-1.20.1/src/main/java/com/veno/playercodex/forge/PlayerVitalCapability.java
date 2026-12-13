package com.veno.playercodex.forge;

import com.veno.playercodex.core.model.PlayerVitalData;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

public final class PlayerVitalCapability implements ICapabilitySerializable<CompoundTag> {
    public static final Capability<PlayerVitalCapability> CAPABILITY =
            CapabilityManager.get(new CapabilityToken<>() {});

    private PlayerVitalData data = PlayerVitalData.empty();
    private final LazyOptional<PlayerVitalCapability> optional = LazyOptional.of(() -> this);

    public PlayerVitalData getData() {
        return data;
    }

    public void setData(PlayerVitalData data) {
        this.data = data != null ? data : PlayerVitalData.empty();
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        return cap == CAPABILITY ? optional.cast() : LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("schema_version", data.schemaVersion());
        tag.putInt("rpg_level", data.rpgLevel());
        tag.putInt("unspent_points", data.unspentPoints());
        tag.putInt("refund_points", data.refundPoints());
        CompoundTag statsTag = new CompoundTag();
        for (Map.Entry<String, Integer> e : data.statLevels().entrySet()) {
            statsTag.putInt(e.getKey(), e.getValue());
        }
        tag.put("stats", statsTag);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        if (nbt == null) {
            this.data = PlayerVitalData.empty();
            return;
        }
        int schema = nbt.contains("schema_version", Tag.TAG_INT) ? nbt.getInt("schema_version") : PlayerVitalData.CURRENT_SCHEMA_VERSION;
        int lvl = nbt.contains("rpg_level", Tag.TAG_INT) ? nbt.getInt("rpg_level") : 0;
        int unspent = nbt.contains("unspent_points", Tag.TAG_INT) ? nbt.getInt("unspent_points") : 0;
        int refunds = nbt.contains("refund_points", Tag.TAG_INT) ? nbt.getInt("refund_points") : 0;
        Map<String, Integer> map = new LinkedHashMap<>();
        if (nbt.contains("stats", Tag.TAG_COMPOUND)) {
            CompoundTag statsTag = nbt.getCompound("stats");
            for (String key : statsTag.getAllKeys()) {
                map.put(key, statsTag.getInt(key));
            }
        }
        this.data = new PlayerVitalData(schema, lvl, unspent, refunds, map);
    }

    public void invalidate() {
        optional.invalidate();
    }
}
