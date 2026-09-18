package com.marth7th.solidarytinker.mixins.Invoker;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import javax.annotation.Nullable;

@Mixin(LivingEntity.class)
public interface LivingEntityEffectAccessor {
    @Invoker("onEffectAdded")
    void onEffectAdded(MobEffectInstance pInstance, @Nullable Entity pEntity);
    @Invoker("onEffectUpdated")
    void onEffectUpdated(MobEffectInstance pEffectInstance, boolean pForced, @Nullable Entity pEntity);
}
