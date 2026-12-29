package com.marth7th.solidarytinker.Modifiers.Tool;

import com.hoshino.cti.util.Damage.DamageSourceUtil;

import com.marth7th.solidarytinker.shelf.damagesource.STDamageSource;
import com.marth7th.solidarytinker.tools.tinkeritem.Rapier.ToolDataNBTCache;
import net.minecraft.world.entity.EntityType;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class Thorough extends NoLevelsModifier implements MeleeDamageModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this,ModifierHooks.MELEE_DAMAGE);
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {
        var target=context.getLivingTarget();
        var attacker=context.getPlayerAttacker();
        if(target==null||attacker==null)return damage;

        var data=tool.getPersistentData();
        var killStat=data.getCompound(ToolDataNBTCache.kill_stats).copy();
        var entityName= EntityType.getKey(target.getType()).toString();
        var currentCount=killStat.getInt(entityName);
        var damageMultiple =Math.min(2f,currentCount * 0.002f);

        if(currentCount>=500){
            target.invulnerableTime=0;
            DamageSourceUtil.hurtWithLevel(target, STDamageSource.tinker(attacker),target.getMaxHealth() * 0.08f);
        }
        return damage * (1+damageMultiple);
    }

}
