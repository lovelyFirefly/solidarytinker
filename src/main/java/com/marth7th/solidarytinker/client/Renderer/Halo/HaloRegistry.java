package com.marth7th.solidarytinker.client.Renderer.Halo;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class HaloRegistry {

    private static final Set<HaloRendererUtil> ALL_HALOS = ConcurrentHashMap.newKeySet();
    private static boolean initialized = false;

    public static void initInternal() {
        if (!initialized) {
            ALL_HALOS.addAll(Arrays.asList(HaloRendererEnum.values()));
            initialized = true;
        }
    }

    public static void registerHalo(HaloRendererUtil... halos) {
        Collections.addAll(ALL_HALOS, halos);
    }

    public static Set<HaloRendererUtil> getAllHalos() {
        if (!initialized) initInternal();
        return Collections.unmodifiableSet(ALL_HALOS);
    }
}
