package com.marth7th.solidarytinker.tools.tinkeritem.Soulge;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TargetTracker {
    private static final ConcurrentHashMap<UUID, Integer> TARGETED_MAP = new ConcurrentHashMap<>();

    public static int getTargetedTimes(UUID uuid) {
        return TARGETED_MAP.getOrDefault(uuid, 0);
    }

    public static void setTargetedTimes(UUID uuid, int times) {
        if (times <= 0) {
            TARGETED_MAP.remove(uuid);
        } else {
            TARGETED_MAP.put(uuid, times);
        }
    }

    public static boolean isTargeted(UUID uuid) {
        return TARGETED_MAP.containsKey(uuid) && TARGETED_MAP.get(uuid) > 0;
    }

    public static void remove(UUID uuid) {
        TARGETED_MAP.remove(uuid);
    }
}