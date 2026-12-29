package com.marth7th.solidarytinker.Modifiers.battle.mme;

import com.marth7th.solidarytinker.Util.Method.DefenseUtil;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.DamageBlockModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class MikaArmor extends Modifier implements DamageBlockModifierHook, ModifyDamageModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.DAMAGE_BLOCK, ModifierHooks.MODIFY_HURT);
    }

    @Override
    public boolean isDamageBlocked(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount) {
        if (DefenseUtil.combinedLevel(context, slotType, this) == 0) return false;
        var living = context.getEntity();
        float chance = 0.25F * Math.min(1F, living.getHealth() / living.getMaxHealth());
        return living.getRandom().nextFloat() < chance;
    }

    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        int level = DefenseUtil.combinedLevel(context, slotType, this);
        if (level == 0) return amount;
        float reduction = 0.13F * Math.min(4, level);
        return amount * (1F - reduction * DefenseUtil.efficiency(source, 5));
    }
}
