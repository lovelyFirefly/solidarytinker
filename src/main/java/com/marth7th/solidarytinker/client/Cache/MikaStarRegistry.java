package com.marth7th.solidarytinker.client.Cache;

import com.marth7th.solidarytinker.util.MikaSwordContext;
import net.minecraft.world.entity.Entity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MikaStarRegistry {
    public static final Map<UUID, MikaSwordContext> SERVER_TICK_MAP = new ConcurrentHashMap<>();
    public static final Map<Integer, Long> CLIENT_RENDER_MAP = new ConcurrentHashMap<>();

    public static void stopAndClear(Entity entity) {
        if (entity == null) return;
        SERVER_TICK_MAP.remove(entity.getUUID());
        CLIENT_RENDER_MAP.remove(entity.getId());
    }

}
