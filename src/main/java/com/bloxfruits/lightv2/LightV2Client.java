package com.bloxfruits.lightv2;

import com.bloxfruits.lightv2.client.ClientLightState;
import com.bloxfruits.lightv2.client.LightSkillHud;
import com.bloxfruits.lightv2.network.SyncLightDataPayload;
import com.bloxfruits.lightv2.network.UseSkillPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class LightV2Client implements ClientModInitializer {
    private static KeyBinding keyZ;
    private static KeyBinding keyX;
    private static KeyBinding keyC;
    private static KeyBinding keyV;
    private static KeyBinding keyF;

    @Override
    public void onInitializeClient() {
        keyZ = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.lightv2.z", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_Z, KeyBinding.Category.MISC));
        keyX = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.lightv2.x", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_X, KeyBinding.Category.MISC));
        keyC = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.lightv2.c", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, KeyBinding.Category.MISC));
        keyV = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.lightv2.v", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, KeyBinding.Category.MISC));
        keyF = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.lightv2.f", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F, KeyBinding.Category.MISC));

        ClientPlayNetworking.registerGlobalReceiver(SyncLightDataPayload.ID, (payload, context) -> {
            context.client().execute(() -> {
                ClientLightState.hasFruit = payload.hasFruit();
                ClientLightState.cdM1 = payload.cdM1();
                ClientLightState.cdZ = payload.cdZ();
                ClientLightState.cdX = payload.cdX();
                ClientLightState.cdC = payload.cdC();
                ClientLightState.cdV = payload.cdV();
                ClientLightState.cdF = payload.cdF();
                ClientLightState.isFlying = payload.isFlying();
            });
        });

        HudRenderCallback.EVENT.register(new LightSkillHud());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || !ClientLightState.hasFruit) return;

            if (client.options.attackKey.wasPressed() && client.player.getMainHandStack().isEmpty()) {
                ClientPlayNetworking.send(new UseSkillPayload("M1"));
            }
            while (keyZ.wasPressed()) {
                ClientPlayNetworking.send(new UseSkillPayload("Z"));
            }
            while (keyX.wasPressed()) {
                ClientPlayNetworking.send(new UseSkillPayload("X"));
            }
            while (keyC.wasPressed()) {
                ClientPlayNetworking.send(new UseSkillPayload("C"));
            }
            while (keyV.wasPressed()) {
                ClientPlayNetworking.send(new UseSkillPayload("V"));
            }
            while (keyF.wasPressed()) {
                ClientPlayNetworking.send(new UseSkillPayload("F"));
            }
        });
    }
}
