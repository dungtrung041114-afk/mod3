package com.bloxfruits.lightv2.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public class LightSkillHud implements HudRenderCallback {
    @Override
    public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
        if (!ClientLightState.hasFruit) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        TextRenderer tr = client.textRenderer;
        int screenHeight = client.getWindow().getScaledHeight();
        int x = 10;
        int y = screenHeight / 2 - 55;

        String[] lines = {
                "§6§l[Light V2 - Blox Fruits]",
                formatSkill("M1", "Light Spear", ClientLightState.cdM1),
                formatSkill("Z", "Divine Arrow", ClientLightState.cdZ),
                formatSkill("X", "Hand of Emperor", ClientLightState.cdX),
                formatSkill("C", "Lightspeed Dest.", ClientLightState.cdC),
                formatSkill("V", "Wrath of God", ClientLightState.cdV),
                ClientLightState.isFlying
                        ? "§e[F] Shining Flight: §bĐANG BAY"
                        : formatSkill("F", "Shining Flight", ClientLightState.cdF)
        };

        int boxWidth = 148;
        int boxHeight = lines.length * 12 + 8;
        context.fill(x - 4, y - 4, x + boxWidth, y + boxHeight, 0x88000000);

        for (int i = 0; i < lines.length; i++) {
            context.drawTextWithShadow(tr, lines[i], x, y + i * 12, 0xFFFFFF);
        }
    }

    private String formatSkill(String key, String name, int cdTicks) {
        if (cdTicks <= 0) {
            return "§e[" + key + "] §f" + name + ": §aSẵn sàng";
        } else {
            double sec = Math.ceil(cdTicks / 2.0) / 10.0;
            return "§7[" + key + "] " + name + ": §c" + sec + "s";
        }
    }
}
