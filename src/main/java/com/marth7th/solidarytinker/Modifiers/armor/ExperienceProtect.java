package com.marth7th.solidarytinker.Modifiers.armor;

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
        float Block = 0.8f;
        int level=modifier.getLevel();
        var entity=context.getEntity();
        if(!(entity instanceof Player player))return amount;
        int a = player.experienceLevel;
        float blockAmount=Math.min(a * Block * level, 200);
        if(a>0){
            if(source.isBypassMagic()||source.isBypassArmor()){
                return Math.max(amount - blockAmount/2, 0);
            }
            else return Math.max(amount-blockAmount,0);
        }
        return amount;
    }
}
