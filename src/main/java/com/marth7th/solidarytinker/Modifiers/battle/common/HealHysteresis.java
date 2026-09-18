package com.marth7th.solidarytinker.Modifiers.battle.common;

import com.marth7th.solidarytinker.register.SolidarytinkerEffects;
import com.marth7th.solidarytinker.Util.EffectUtil;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class HealHysteresis extends Modifier implements MeleeHitModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        var target = context.getLivingTarget();
        var level=modifier.getLevel();
        if (target == null)return;

        var ing=new MobEffectInstance(SolidarytinkerEffects.healhysteresis.get(),40 * 20 * level,level,false,false,true);
        var blind=new MobEffectInstance(MobEffects.BLINDNESS,40 * 20 * level,0,false,false,true);
        var weak=new MobEffectInstance(MobEffects.WEAKNESS,40 * 20 * level,0,false,false,true);
        EffectUtil.directAddMobEffect(target,ing);
        EffectUtil.directAddMobEffect(target,blind);
        EffectUtil.directAddMobEffect(target,weak);
    }
}
