package com.marth7th.solidarytinker.Modifiers.battle.common;

import net.minecraft.world.phys.Vec3;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.hook.armor.OnAttackedModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class NikoPlay extends NoLevelsModifier implements MeleeDamageModifierHook{
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_DAMAGE);
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {
        var target = context.getLivingTarget();
        var attacker = context.getAttacker();
        boolean hasMajor=tool.getModifierLevel(new ModifierId("solidarytinker:cologne_major"))>0;
        if (target == null) return damage;
        Vec3 attackerLook = attacker.getLookAngle().multiply(1, 0, 1).normalize();
        Vec3 targetLook = target.getLookAngle().multiply(1, 0, 1).normalize();
        double dotProduct = attackerLook.dot(targetLook);
        if (dotProduct > 0.5f&&!hasMajor) {
            if (attacker.getRandom().nextFloat() < 0.66f) {
                return damage * 0.25f;
            }
        } else {
            var extra=0.3f;
            if(hasMajor){
                extra=0.6f;
            }
            float bonusMultiplier = 1.0f + (modifier.getLevel() * extra);
            damage *= bonusMultiplier;
        }
        return damage;
    }
}
