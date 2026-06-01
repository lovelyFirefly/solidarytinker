package com.marth7th.solidarytinker.event.client;

import com.marth7th.solidarytinker.client.Hud.BarOverlayImpl;
import com.marth7th.solidarytinker.client.Hud.HoshinoStagnationHUD;
import com.marth7th.solidarytinker.client.Hud.HoshinoNumberBlockOverlay;
import com.marth7th.solidarytinker.client.KeyBinding;
import com.marth7th.solidarytinker.client.Model.PlayerShieldLayer;
import com.marth7th.solidarytinker.client.Model.ShieldModel;
import com.marth7th.solidarytinker.client.Particle.ParticleProvider.MikaStarExplosionParticleProvider;
import com.marth7th.solidarytinker.client.Particle.ParticleType.ExtraDummyParticle;
import com.marth7th.solidarytinker.client.Particle.ParticleType.MikaStarParticleProvider;
import com.marth7th.solidarytinker.entity.AdvancedTinkerStationScreen;
import com.marth7th.solidarytinker.register.SolidarytinkerMenu;
import com.marth7th.solidarytinker.register.SolidarytinkerModelLayers;
import com.marth7th.solidarytinker.register.SolidarytinkerParticle;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class BusClientEvent {
    @SubscribeEvent
    public static void onKeyRegister(RegisterKeyMappingsEvent event) {
        event.register(KeyBinding.DIGGING_SPEED_KEY);
        event.register(KeyBinding.SOULGE_CONFIG);
        event.register(KeyBinding.WALTZ_KILL_DETAIL);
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
        event.register(SolidarytinkerParticle.MIKA_STAR1.get(), MikaStarParticleProvider::new);
        event.register(SolidarytinkerParticle.MIKA_STAR2.get(), MikaStarParticleProvider::new);
        event.register(SolidarytinkerParticle.MIKA_STAR3.get(), MikaStarParticleProvider::new);
        event.register(SolidarytinkerParticle.EXTRA_DUMMY_PARTICLE.get(), ExtraDummyParticle.Factory::new);
    }
    @SubscribeEvent
    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SolidarytinkerModelLayers.SHIELD_LAYER, ShieldModel::createLayer);
    }
    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        addLayerToPlayer(event, "default");
        addLayerToPlayer(event, "slim");
    }

    private static void addLayerToPlayer(EntityRenderersEvent.AddLayers event, String skinType) {
        EntityRenderer<? extends Player> renderer = event.getSkin(skinType);
        if (renderer instanceof PlayerRenderer pl) {
            pl.addLayer(new PlayerShieldLayer<>(pl, event.getEntityModels()));
        }
    }
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(SolidarytinkerMenu.advancedTinkerStationContainer.get(), AdvancedTinkerStationScreen::new);
        });
    }
}
