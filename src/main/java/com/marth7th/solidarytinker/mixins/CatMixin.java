package com.marth7th.solidarytinker.mixins;

import com.marth7th.solidarytinker.util.method.ModifierLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.animal.Cat;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.modifiers.ModifierId;

@Mixin(Cat.CatAvoidEntityGoal.class)
public abstract class CatMixin<T extends LivingEntity> extends AvoidEntityGoal<T> {
    @Shadow
    @Final
    private Cat cat;

    public CatMixin(PathfinderMob pMob, Class<T> pEntityClassToAvoid, float pMaxDistance, double pWalkSpeedModifier, double pSprintSpeedModifier) {
        super(pMob, pEntityClassToAvoid, pMaxDistance, pWalkSpeedModifier, pSprintSpeedModifier);
    }

    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    public void canUse(CallbackInfoReturnable<Boolean> cir) {
        Cat cat = this.cat;
        var potentialTarget = cat.level.getNearestPlayer(mob, 20);
        if (potentialTarget != null && potentialTarget.isAlive() && ModifierLevel.EquipHasModifierlevel(potentialTarget, new ModifierId("solidarytinker:littlecat"))){
            cir.setReturnValue(false);
        }
    }
}