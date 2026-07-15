package com.marth7th.solidarytinker.mixins;

import com.marth7th.solidarytinker.extend.interfaces.IPreciseHitArrow;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.Iterator;
import java.util.Optional;
import java.util.function.Predicate;

@Mixin(ProjectileUtil.class)
public class ProjectileUtilMixin {
    @Inject(
            method = "getEntityHitResult(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;F)Lnet/minecraft/world/phys/EntityHitResult;",
            at = @At("RETURN")
    )
    private static void onGetEntityHitResultReturn(Level pLevel, Entity pProjectile, Vec3 pStartVec, Vec3 pEndVec, AABB pBoundingBox, Predicate<Entity> pFilter, float pInflationAmount, CallbackInfoReturnable<EntityHitResult> cir) {
        EntityHitResult hitResult = cir.getReturnValue();
        if (hitResult != null && pProjectile instanceof IPreciseHitArrow preciseArrow) {
            Entity hitEntity = hitResult.getEntity();
            AABB entityAabb = hitEntity.getBoundingBox().inflate(pInflationAmount);
            Optional<Vec3> clipResult = entityAabb.clip(pStartVec, pEndVec);
            clipResult.ifPresent(preciseArrow::setRealHitPos);
        }
    }
}
