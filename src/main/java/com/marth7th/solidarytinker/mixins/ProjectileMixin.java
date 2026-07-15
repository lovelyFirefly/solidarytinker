package com.marth7th.solidarytinker.mixins;

import com.marth7th.solidarytinker.extend.interfaces.IPreciseHitArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Projectile.class)
public abstract class ProjectileMixin implements IPreciseHitArrow {
    @Unique
    private Vec3 realHitPos = Vec3.ZERO;

    @Override
    public Vec3 getRealHitPos() { return this.realHitPos; }
    @Override
    public void setRealHitPos(Vec3 pos) { this.realHitPos = pos; }
}
