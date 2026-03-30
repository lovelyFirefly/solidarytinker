package com.marth7th.solidarytinker.event.client;

import com.marth7th.solidarytinker.client.Hud.BarOverlayImpl;
import com.marth7th.solidarytinker.client.Hud.HoshinoStagnationHUD;
import com.marth7th.solidarytinker.client.Hud.HoshinoNumberBlockOverlay;
import com.marth7th.solidarytinker.client.KeyBinding;
import com.marth7th.solidarytinker.client.Particle.ParticleProvider.MikaStarExplosionParticleProvider;
import com.marth7th.solidarytinker.register.SolidarytinkerParticle;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class BusClientEvent {
    @SubscribeEvent
    public static void onKeyRegister(RegisterKeyMappingsEvent event) {
        event.register(KeyBinding.DIGGING_SPEED_KEY);
        event.register(KeyBinding.SOULGE_CONFIG);
    }

    @SubscribeEvent
    public static void registerGuiOverlay(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("energy", BarOverlayImpl.EnergyHud);
        event.registerAboveAll("number_block", HoshinoNumberBlockOverlay.GemHealthHud);
        event.registerAboveAll("stagnation", HoshinoStagnationHUD.STAGNATION_WAIT_HUD);
    }
    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.register(SolidarytinkerParticle.MIKA_STAR_EXPLOSION_WAVE.get(), MikaStarExplosionParticleProvider::new);
    }

}
