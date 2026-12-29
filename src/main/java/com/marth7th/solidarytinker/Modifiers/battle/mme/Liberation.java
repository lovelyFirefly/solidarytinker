package com.marth7th.solidarytinker.Modifiers.battle.mme;

import com.hoshino.cti.util.Damage.DamageSourceUtil;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.MobType;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class Liberation extends NoLevelsModifier implements MeleeDamageModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_DAMAGE);
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {
        var attacker=context.getPlayerAttacker();
        var target=context.getLivingTarget();
        if(attacker==null||target==null)return damage;

        if(target.getMobType()== MobType.UNDEAD){
            boolean shouldKill=attacker.getRandom().nextInt(10)>6;
            if(shouldKill){
                target.invulnerableTime=0;
                var source = DamageSourceUtil.copyWithDamageLevel(DamageSource.playerAttack(attacker).bypassArmor().bypassMagic().bypassInvul(), DamageSourceUtil.UNMITIGATED_LEVEL);
                DamageSourceUtil.hurtWithLevel(target, source, 1000000);
                target.die(source);
                return damage;
            }
        }
        return damage * 1.15f;
    }
}
