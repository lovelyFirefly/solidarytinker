package com.marth7th.solidarytinker.event.common;

import com.marth7th.solidarytinker.client.Cache.MikaStarRegistry;
import com.marth7th.solidarytinker.client.Particle.ParticleType.MikastarExplosionParticleType;
import com.marth7th.solidarytinker.register.SolidarytinkerParticle;
import com.marth7th.solidarytinker.register.SolidarytinkerSound;
import com.marth7th.solidarytinker.shelf.damagesource.STDamageSource;
import com.marth7th.solidarytinker.util.MikaSwordContext;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.FORGE)
public class MikaStarManager {
    @SubscribeEvent
    public static void onEntityTick(LivingEvent.LivingTickEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level.isClientSide) return;

        MikaSwordContext ctx = MikaStarRegistry.SERVER_TICK_MAP.get(target.getUUID());
        if (ctx != null) {
            if (ctx.remainingTicks > 0) {
                ctx.remainingTicks--;
            } else {
                applyPlayerImpact(target, ctx);
                MikaStarRegistry.SERVER_TICK_MAP.remove(target.getUUID());
            }
        }
    }

    private static void applyPlayerImpact(LivingEntity target,MikaSwordContext context ) {
        Entity attacker = null;
        if (target.level instanceof ServerLevel sl) {
            attacker = sl.getEntity(context.getAttackerUUID());
        }

        DamageSource source = (attacker instanceof Player player) ? STDamageSource.mikaSword(player) : DamageSource.MAGIC;
        source.bypassInvul().bypassArmor().bypassMagic();

        target.hurt(source,context.baseDamage);
        var otherTarget=target.level.getEntitiesOfClass(Mob.class,target.getBoundingBox().inflate(4),p->!(p instanceof TamableAnimal tamableAnimal)||tamableAnimal.isTame());
        for(Mob mob:otherTarget){
            mob.hurt(source,context.getBaseDamage() * 0.5f);
        }

        target.level.playSound(null, target.getX(), target.getY(), target.getZ(), SolidarytinkerSound.mika_star_explosion.get(), SoundSource.AMBIENT, 1.0F, 1.0F);
        if (target.level instanceof ServerLevel sl) {
            RandomSource random = target.getRandom();
            double centerX = target.getX();
            double centerY = target.getY() + 1.25;
            double centerZ = target.getZ();
            double radius = 4.0;

            for (int i = 0; i < 35; i++) {
                SimpleParticleType type =  switch (random.nextInt(3)) {
                    case 0 -> SolidarytinkerParticle.MIKA_STAR1.get();
                    case 1 -> SolidarytinkerParticle.MIKA_STAR2.get();
                    default -> SolidarytinkerParticle.MIKA_STAR3.get();

                };
                double r = radius * Math.sqrt(random.nextDouble());
                double theta = random.nextDouble() * 2.0 * Math.PI;

                double targetOffsetX = r * Math.cos(theta);
                double targetOffsetZ = r * Math.sin(theta);
                double targetOffsetY = (random.nextDouble() - 0.5) * 2.0;

                double dx = targetOffsetX / 18.0;
                double dy = targetOffsetY / 18.0;
                double dz = targetOffsetZ / 18.0;

                sl.sendParticles(type, centerX, centerY, centerZ, 0, dx, dy, dz, 1.0);
            }
            var explosionParticle = new MikastarExplosionParticleType(0.1f, 0.5f, 10f, target.position());
            sl.sendParticles(explosionParticle, target.getX(), target.getY() + 1.25f, target.getZ(), 1, 0, 0, 0, 0.25);
    }
}
}