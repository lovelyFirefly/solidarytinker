package com.marth7th.solidarytinker.tools.tinkeritem.Rapier;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class WaltzManager {
    private static final Map<UUID, WaltzSession> SESSIONS = new ConcurrentHashMap<>();

    public static void start(Player player, LivingEntity target, int count,int perStage) {
        SESSIONS.put(player.getUUID(), new WaltzSession(target.getUUID(), count,perStage));
    }

    public static void terminate(Player player) {
        SESSIONS.remove(player.getUUID());
    }

    public static WaltzSession getSession(Player player) {
        return SESSIONS.get(player.getUUID());
    }
}
