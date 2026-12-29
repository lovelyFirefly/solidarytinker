package com.marth7th.solidarytinker.Modifiers.battle.common;

import com.hoshino.cti.util.Damage.DamageSourceUtil;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.Random;

public class Refraction extends Modifier implements MeleeHitModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT);
    }

    @Override
    public int getPriority() {
        return 80;
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        var target=context.getLivingTarget();
        var attacker=context.getPlayerAttacker();
        if(!(target instanceof Mob mob)||attacker==null)return;
        var random=new Random();
        var modifierLevel=modifier.getLevel();
        var entityList=attacker.level.getEntitiesOfClass(Mob.class,mob.getBoundingBox().inflate(10), LivingEntity::isAlive);
        var size=entityList.size();
        if(size>=6){
            size=6;
        }
        for(int i = 0; i< size; i++){
            var currentMob=entityList.get(i);
            if(currentMob==mob)continue;
            float scale=2.5f * modifierLevel/size;
            DamageSourceUtil.hurtWithLevel(currentMob, DamageSource.indirectMagic(attacker,attacker),damageDealt * scale);
            if(attacker.getLevel() instanceof ServerLevel serverLevel){
                drawParticleBeam(mob,currentMob,random,serverLevel);
            }
        }
    }
    private void drawParticleBeam(Mob mob1, Mob mob2, Random random, ServerLevel level) {
        double d0 = mob2.getX() - mob1.getX();
        double d1 = mob2.getY() + (double) (mob2.getBbHeight() * 0.5F) - (mob1.getY() + (double) mob1.getEyeHeight() * 0.5D);
        double d2 = mob2.getZ() - mob1.getZ();
        double d3 = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
        d0 = d0 / d3;
        d1 = d1 / d3;
        d2 = d2 / d3;
        double d4 = random.nextDouble();
        while (d4 < d3) {
            d4 += 0.3D;
            level.sendParticles(ParticleTypes.FIREWORK, mob1.getX() + d0 * d4, mob1.getY() + d1 * d4 + (double) mob1.getEyeHeight() * 0.5D, mob1.getZ() + d2 * d4, 2, 0.0D, 0.0D, 0.0D, 0);
        }
    }
}
