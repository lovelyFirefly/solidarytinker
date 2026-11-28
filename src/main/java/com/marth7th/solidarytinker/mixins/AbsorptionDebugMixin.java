package com.marth7th.solidarytinker.mixins;

import com.marth7th.solidarytinker.debug.AbsorptionDebug;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 排障用：拦截 {@code LivingEntity#setAbsorptionAmount}，把"谁改了黄心"连同调用栈打印出来。
 * 未开启 {@link AbsorptionDebug} 时只有一次 static 字段读取的开销。
 */
@Mixin(value = LivingEntity.class, priority = 10086)
public abstract class AbsorptionDebugMixin {

    @Shadow
    public abstract float getAbsorptionAmount();

    @Inject(method = "setAbsorptionAmount", at = @At("HEAD"))
    private void solidarytinker$debugSetAbsorption(float amount, CallbackInfo ci) {
        if (!AbsorptionDebug.isEnabled()) return;
        float oldValue = this.getAbsorptionAmount();
        if (Float.compare(oldValue, amount) == 0) return;
        AbsorptionDebug.onSet((LivingEntity) (Object) this, oldValue, amount, new Throwable().getStackTrace());
    }
}
