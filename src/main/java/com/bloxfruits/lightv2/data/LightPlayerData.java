package com.bloxfruits.lightv2.data;

import com.bloxfruits.lightv2.network.SyncLightDataPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class LightPlayerData {
    public static class State {
        public boolean hasLightFruit = false;
        public int cdM1 = 0;
        public int cdZ = 0;
        public int cdX = 0;
        public int cdC = 0;
        public int cdV = 0;
        public int cdF = 0;
        public boolean isFlying = false;
        public int beamTicksRemaining = 0;
    }

    private static final Map<UUID, State> PLAYER_STATES = new HashMap<>();

    public static State get(ServerPlayerEntity player) {
        return PLAYER_STATES.computeIfAbsent(player.getUuid(), k -> new State());
    }

    public static void eatLightFruit(ServerPlayerEntity player) {
        State state = get(player);
        state.hasLightFruit = true;
        state.cdM1 = 0;
        state.cdZ = 0;
        state.cdX = 0;
        state.cdC = 0;
        state.cdV = 0;
        state.cdF = 0;
        state.isFlying = false;
        state.beamTicksRemaining = 0;
        syncToClient(player);
    }

    public static void resetFruit(ServerPlayerEntity player) {
        State state = get(player);
        state.hasLightFruit = false;
        state.isFlying = false;
        state.beamTicksRemaining = 0;
        syncToClient(player);
    }

    public static void syncToClient(ServerPlayerEntity player) {
        State s = get(player);
        ServerPlayNetworking.send(player, new SyncLightDataPayload(
                s.hasLightFruit,
                s.cdM1,
                s.cdZ,
                s.cdX,
                s.cdC,
                s.cdV,
                s.cdF,
                s.isFlying
        ));
    }
}
