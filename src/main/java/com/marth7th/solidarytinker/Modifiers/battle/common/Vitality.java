package com.marth7th.solidarytinker.Modifiers.battle.common;

import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class Vitality extends NoLevelsModifier implements MeleeDamageModifierHook{
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_DAMAGE);
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {
        var target = context.getLivingTarget();
        var attacker = context.getAttacker();
        if (target == null) return damage;

        long harm = attacker.getActiveEffects().stream()
                .filter(instance -> !instance.getEffect().isBeneficial())
                .count();

        float healthRatio = attacker.getHealth() / attacker.getMaxHealth();

        float finalDamageMultiple = 1.0f + (Math.max(healthRatio - 0.3f, 0.0f) - (harm * 0.1f));

        return damage * finalDamageMultiple;
    }
}
