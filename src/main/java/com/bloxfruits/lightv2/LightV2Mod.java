package com.bloxfruits.lightv2;

import com.bloxfruits.lightv2.data.LightPlayerData;
import com.bloxfruits.lightv2.item.LightFruitItem;
import com.bloxfruits.lightv2.network.ModNetworking;
import com.bloxfruits.lightv2.skill.LightSkillManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public class LightV2Mod implements ModInitializer {
    public static final String MOD_ID = "lightv2";

    public static final Identifier LIGHT_FRUIT_ID = Identifier.of(MOD_ID, "light_fruit");
    public static final RegistryKey<Item> LIGHT_FRUIT_KEY = RegistryKey.of(RegistryKeys.ITEM, LIGHT_FRUIT_ID);

    public static final Item LIGHT_FRUIT = Registry.register(
            Registries.ITEM,
            LIGHT_FRUIT_KEY,
            new LightFruitItem(new Item.Settings()
                    .registryKey(LIGHT_FRUIT_KEY)
                    .maxCount(1)
                    .rarity(Rarity.EPIC))
    );

    @Override
    public void onInitialize() {
        ModNetworking.registerPayloads();
        ModNetworking.registerServerReceivers();

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> {
            entries.add(LIGHT_FRUIT);
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();
            LightPlayerData.syncToClient(player);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                LightSkillManager.tickPlayer(player);
            }
        });
    }
}
