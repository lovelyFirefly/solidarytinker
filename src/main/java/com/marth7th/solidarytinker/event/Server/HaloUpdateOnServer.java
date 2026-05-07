package com.marth7th.solidarytinker.event.Server;

import com.marth7th.solidarytinker.client.Renderer.Halo.HaloRegistry;
import com.marth7th.solidarytinker.client.Renderer.Halo.HaloRendererUtil;
import com.marth7th.solidarytinker.shelf.Network.Packet.HaloUpdatePacket;
import com.marth7th.solidarytinker.shelf.Network.STChannel;
import com.marth7th.solidarytinker.solidarytinker;
import com.marth7th.solidarytinker.util.method.ModifierLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.library.modifiers.ModifierId;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = solidarytinker.MOD_ID)
public class HaloUpdateOnServer {
    private static final Map<UUID, Map<ModifierId, Boolean>> SERVER_PLAYER_HALO_CACHE = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.side == LogicalSide.SERVER) {
            if (!(event.player instanceof ServerPlayer serverPlayer)) return;
            if (serverPlayer.tickCount % 20 == 0) {
                Map<ModifierId, Boolean> haloStatesToSync = new ConcurrentHashMap<>();
                Map<ModifierId, Boolean> playerCache = SERVER_PLAYER_HALO_CACHE.computeIfAbsent(serverPlayer.getUUID(), k -> new ConcurrentHashMap<>());
                for (HaloRendererUtil halo : HaloRegistry.getAllHalos()) {
                    boolean currentHaloState = halo.checkClientRenderCondition(serverPlayer);
                    boolean previousHaloState = playerCache.getOrDefault(halo.getModifierId(), false);
                    if (currentHaloState != previousHaloState) {
                        playerCache.put(halo.getModifierId(), currentHaloState);
                        haloStatesToSync.put(halo.getModifierId(), currentHaloState);
                    }
                }
                if (!haloStatesToSync.isEmpty()) {
                    STChannel.sendToTrackingAndSelf(new HaloUpdatePacket(serverPlayer.getUUID(), haloStatesToSync), serverPlayer);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onServerPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        SERVER_PLAYER_HALO_CACHE.remove(event.getEntity().getUUID());
    }
    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {

        if (event.getTarget() instanceof ServerPlayer trackedPlayer) {
            Map<ModifierId, Boolean> allStates = new HashMap<>();
            for (HaloRendererUtil halo : HaloRegistry.getAllHalos()) {
                boolean hasHalo = halo.checkClientRenderCondition(trackedPlayer);
                if (hasHalo) {
                    allStates.put(halo.getModifierId(), true);
                }
            }
            if (!allStates.isEmpty()) {
                if(event.getEntity() instanceof ServerPlayer serverPlayer){
                    STChannel.SendToPlayer(new HaloUpdatePacket(trackedPlayer.getUUID(), allStates),serverPlayer);
                }
            }
        }
    }
}
