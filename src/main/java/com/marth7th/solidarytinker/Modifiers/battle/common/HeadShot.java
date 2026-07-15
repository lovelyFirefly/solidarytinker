package com.marth7th.solidarytinker.Modifiers.battle.common;

import com.marth7th.solidarytinker.extend.ProjectileHit.PreciseHitCache;
import com.marth7th.solidarytinker.extend.interfaces.IPreciseHitArrow;
import com.marth7th.solidarytinker.register.SolidarytinkerSound;
import com.mojang.math.Vector3f;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.NamespacedNBT;

public class HeadShot extends Modifier implements ProjectileHitModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.PROJECTILE_HIT);
    }

    @Override
    public int getPriority() {
        return 10;
    }

    @Override
    public boolean onProjectileHitEntity(ModifierNBT modifiers, NamespacedNBT persistentData, ModifierEntry modifier, Projectile projectile, EntityHitResult hit, @Nullable LivingEntity attacker, @Nullable LivingEntity target) {
        if (target == null) {
            return false;
        }
        var hitPos = hit.getLocation();
        if (projectile instanceof IPreciseHitArrow preciseArrow) {
            var savedPos = preciseArrow.getRealHitPos();
            if (savedPos != Vec3.ZERO) {
                hitPos = savedPos;
            }
        }
        target.invulnerableTime=0;
        var eyePos = target.getEyePosition(1.0F);
        double xzRadius = 4;
        double yMin = eyePos.y - 0.5;
        double yMax = eyePos.y + 0.7;

        var headBox = new AABB(
                eyePos.x - xzRadius, yMin, eyePos.z - xzRadius,
                eyePos.x + xzRadius, yMax, eyePos.z + xzRadius
        );

        if (headBox.contains(hitPos)) {
            if (projectile instanceof AbstractArrow arrow) {
                target.invulnerableTime = 0;
                arrow.setBaseDamage(arrow.getBaseDamage() * (4 * modifier.getLevel()));
                var level = target.level;
                if (!level.isClientSide) {
                    level.playSound(null, hitPos.x, hitPos.y, hitPos.z, SolidarytinkerSound.head_shot.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                    var redStoneParticle = new DustParticleOptions(new Vector3f(1.0F, 0.0F, 0.0F), 1.0F);
                    if (level instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(redStoneParticle, hitPos.x, hitPos.y, hitPos.z, 10, 0.1, 0.1, 0.1, 0.2);
                    }
                }
            }
        }
        return false;
    }
}
