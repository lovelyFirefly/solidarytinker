package com.marth7th.solidarytinker.entity.Any;

import com.marth7th.solidarytinker.shelf.damagesource.STDamageSource;
import lombok.Getter;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Fireball;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

@Getter
public class SpecialFireBall extends SmallFireball {
    private final float causeDamage;

    public SpecialFireBall(Level pLevel, LivingEntity pShooter, double pOffsetX, double pOffsetY, double pOffsetZ, float causeDamage) {
        super(pLevel, pShooter, pOffsetX, pOffsetY, pOffsetZ);
        this.causeDamage = causeDamage;
    }

    @Override
    protected void onHit(HitResult pResult) {
        super.onHit(pResult);
        if (!this.level.isClientSide) {
            level.playSound(null, this.getOnPos(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.6f, 1);
            if(this.getLevel() instanceof ServerLevel serverLevel){
                serverLevel.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.5f, this.getZ(), 2, 0, 0, 0, 0);
            }
            this.discard();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if(tickCount>100){
            discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult pResult) {
        super.onHitEntity(pResult);
        if (!this.level.isClientSide) {
            Entity entity = pResult.getEntity();
            Entity entity1 = this.getOwner();
            if(entity1==null)return;
            if(entity==entity1)return;
            if(!(entity1 instanceof LivingEntity living))return;
            entity.invulnerableTime=0;
            entity.hurt(STDamageSource.mikaFireBall(living), causeDamage);
        }
    }
}
