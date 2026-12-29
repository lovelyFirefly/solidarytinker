package com.marth7th.solidarytinker.Modifiers.armor;

import com.marth7th.solidarytinker.Util.Method.DefenseUtil;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;


public class ExperienceProtect extends Modifier implements ModifyDamageModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MODIFY_HURT);
    }

    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        if (!(context.getEntity() instanceof Player player) || player.experienceLevel <= 0) return amount;
        int level = DefenseUtil.combinedLevel(context, slotType, this);
        if (level == 0) return amount;
        float block = player.experienceLevel * 0.08F * level * DefenseUtil.efficiency(source, 5);
        return Math.max(0F, amount - Math.min(500F, block));
    }
}
