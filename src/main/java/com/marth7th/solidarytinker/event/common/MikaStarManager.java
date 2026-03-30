package com.marth7th.solidarytinker.event.common;

import com.marth7th.solidarytinker.client.Cache.MikaStarRegistry;
import com.marth7th.solidarytinker.client.Particle.ParticleType.MikastarExplosionParticleType;
import com.marth7th.solidarytinker.register.SolidarytinkerSound;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.FORGE)
public class MikaStarManager {
    @SubscribeEvent
    public static void onEntityTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level.isClientSide) return;
        UUID uuid = entity.getUUID();
        Integer remaining = MikaStarRegistry.SERVER_TICK_MAP.get(uuid);
        if (remaining != null) {
            if (remaining > 0) {
                MikaStarRegistry.SERVER_TICK_MAP.put(uuid, remaining - 1);
            } else {
                applyImpact(entity);
                MikaStarRegistry.SERVER_TICK_MAP.remove(uuid);
            }
        }
    }

    private static void applyImpact(LivingEntity target) {
        target.hurt(DamageSource.MAGIC, 1000.0F);
        target.level.playSound(null, target.getX(), target.getY(), target.getZ(), SolidarytinkerSound.mika_star_explosion.get(), SoundSource.AMBIENT, 1.0F, 1.0F);
        if (target.level instanceof ServerLevel sl) {
            var particle = new MikastarExplosionParticleType(0.1f, 0.5f, 10.0f, target.position());
            sl.sendParticles(particle, target.getX(), target.getY() + 1.25f, target.getZ(), 1, 0, 0, 0, 0.25);
        }
    }
}