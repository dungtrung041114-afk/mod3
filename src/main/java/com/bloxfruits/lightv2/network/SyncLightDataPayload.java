package com.bloxfruits.lightv2.network;

import com.bloxfruits.lightv2.LightV2Mod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SyncLightDataPayload(
        boolean hasFruit,
        int cdM1,
        int cdZ,
        int cdX,
        int cdC,
        int cdV,
        int cdF,
        boolean isFlying
) implements CustomPayload {
    public static final CustomPayload.Id<SyncLightDataPayload> ID = new CustomPayload.Id<>(Identifier.of(LightV2Mod.MOD_ID, "sync_data"));

    public static final PacketCodec<RegistryByteBuf, SyncLightDataPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.BOOLEAN, SyncLightDataPayload::hasFruit,
            PacketCodecs.INTEGER, SyncLightDataPayload::cdM1,
            PacketCodecs.INTEGER, SyncLightDataPayload::cdZ,
            PacketCodecs.INTEGER, SyncLightDataPayload::cdX,
            PacketCodecs.INTEGER, SyncLightDataPayload::cdC,
            PacketCodecs.INTEGER, SyncLightDataPayload::cdV,
            PacketCodecs.INTEGER, SyncLightDataPayload::cdF,
            PacketCodecs.BOOLEAN, SyncLightDataPayload::isFlying,
            SyncLightDataPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
