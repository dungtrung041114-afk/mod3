package com.bloxfruits.lightv2.network;

import com.bloxfruits.lightv2.LightV2Mod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record UseSkillPayload(String skillKey) implements CustomPayload {
    public static final CustomPayload.Id<UseSkillPayload> ID = new CustomPayload.Id<>(Identifier.of(LightV2Mod.MOD_ID, "use_skill"));

    public static final PacketCodec<RegistryByteBuf, UseSkillPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.STRING, UseSkillPayload::skillKey,
            UseSkillPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
