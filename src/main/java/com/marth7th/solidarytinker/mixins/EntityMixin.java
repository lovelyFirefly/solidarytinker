package com.marth7th.solidarytinker.mixins;

import com.marth7th.solidarytinker.register.solidarytinkerEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "dampensVibrations()Z", at = @At("HEAD"), cancellable = true)
    private void injectedDampensVibrations(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof LivingEntity livingEntity) {
            if (livingEntity.hasEffect(solidarytinkerEffects.lurk.get())) {
                cir.setReturnValue(true);
            }
        }
    }
}
