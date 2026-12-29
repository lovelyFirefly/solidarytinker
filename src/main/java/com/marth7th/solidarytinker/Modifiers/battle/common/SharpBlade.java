package com.marth7th.solidarytinker.Modifiers.battle.common;

import com.hoshino.cti.util.Damage.DamageSourceUtil;

import com.marth7th.solidarytinker.register.SolidarytinkerEffects;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class SharpBlade extends Modifier implements MeleeHitModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT);
    }
    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        var target = context.getLivingTarget();
        var attacker=context.getPlayerAttacker();
        var modifierLevel=modifier.getLevel();
        if (target == null||!context.isFullyCharged()||attacker==null)return;
        float c=target.getRandom().nextFloat();
        if(c>0.6f){
            target.addEffect(new MobEffectInstance(SolidarytinkerEffects.blade.get(),400 * modifierLevel,0,false,false,true));
        }
        if(target.hasEffect(SolidarytinkerEffects.blade.get())){
            target.invulnerableTime=0;
            DamageSourceUtil.hurtWithLevel(target, DamageSource.indirectMagic(attacker,attacker),attacker.getMaxHealth() * 0.4f * modifierLevel);
        }
    }
}
