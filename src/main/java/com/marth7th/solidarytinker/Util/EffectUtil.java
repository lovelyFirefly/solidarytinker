package com.marth7th.solidarytinker.Util;

import com.marth7th.solidarytinker.mixins.Invoker.LivingEntityEffectAccessor;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public class EffectUtil {
    public static void directAddMobEffect(LivingEntity livingEntity, MobEffectInstance instance) {
        MobEffectInstance mobeffectinstance = livingEntity.getActiveEffectsMap().get(instance.getEffect());
        LivingEntityEffectAccessor accessor=(LivingEntityEffectAccessor) livingEntity;
        if (mobeffectinstance == null) {
            livingEntity.getActiveEffectsMap().put(instance.getEffect(), instance);
            accessor.onEffectAdded(instance, null);
        } else if (mobeffectinstance.update(instance)) {
            accessor.onEffectUpdated(mobeffectinstance, true, null);
        }
    }
}
