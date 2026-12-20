package com.bloxfruits.lightv2.network;

import com.bloxfruits.lightv2.skill.LightSkillManager;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class ModNetworking {
    public static void registerPayloads() {
        PayloadTypeRegistry.playC2S().register(UseSkillPayload.ID, UseSkillPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncLightDataPayload.ID, SyncLightDataPayload.CODEC);
    }

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(UseSkillPayload.ID, (payload, context) -> {
            context.server().execute(() -> {
                LightSkillManager.handleSkillInput(context.player(), payload.skillKey());
            });
        });
    }
}
