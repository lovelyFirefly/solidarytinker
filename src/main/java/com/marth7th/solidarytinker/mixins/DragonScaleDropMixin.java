package com.marth7th.solidarytinker.mixins;

import com.marth7th.solidarytinker.util.compound.DragonScaleLogic;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.tools.logic.ToolEvents;

@Mixin(value = ToolEvents.class, remap = false)
public class DragonScaleDropMixin {

    @Inject(method = "livingDamage", at = @At("HEAD"))
    private static void captureContext(LivingDamageEvent event, CallbackInfo ci) {
        DragonScaleLogic.ST_CURRENT_TARGET.remove();
        if (event.getSource().getEntity() instanceof LivingEntity living) {
            DragonScaleLogic.ST_CURRENT_TARGET.set(living);
        }
    }

    @ModifyArg(
            method = "livingDamage",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;<init>(Lnet/minecraft/world/level/ItemLike;I)V"),
            index = 1
    )
    private static int modifyCount(int originalCount) {
        return DragonScaleLogic.getModifiedCount(originalCount);
    }

    @Inject(method = "livingDamage", at = @At("RETURN"))
    private static void cleanupContext(LivingDamageEvent event, CallbackInfo ci) {
        DragonScaleLogic.ST_CURRENT_TARGET.remove();
    }
}
