package com.marth7th.solidarytinker.effects;

import com.marth7th.solidarytinker.shelf.damagesource.STDamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class BladeEffect extends StaticEffect{
    public BladeEffect() {
        super(MobEffectCategory.HARMFUL, 0x9e0002);
    }
    @Override
    public void applyEffectTick(LivingEntity living, int amplifier) {
        if (living.tickCount % 40 == 0) {
            if(living.getHealth()>20){
                living.hurt(STDamageSource.blade, 12 * (amplifier + 1));
            }
        }
    }
}
