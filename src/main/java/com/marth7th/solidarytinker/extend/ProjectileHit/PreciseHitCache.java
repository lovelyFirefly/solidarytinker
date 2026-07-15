package com.marth7th.solidarytinker.extend.ProjectileHit;

import net.minecraft.world.phys.Vec3;

public class PreciseHitCache {
    private static final ThreadLocal<Vec3> HIT_POS_CACHE = ThreadLocal.withInitial(() -> Vec3.ZERO);

    public static void set(Vec3 pos) {
        HIT_POS_CACHE.set(pos);
    }

    public static Vec3 get() {
        return HIT_POS_CACHE.get();
    }

    public static void clear() {
        HIT_POS_CACHE.set(Vec3.ZERO);
    }
}
