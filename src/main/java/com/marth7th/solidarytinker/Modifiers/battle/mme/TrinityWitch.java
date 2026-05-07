package com.marth7th.solidarytinker.Modifiers.battle.mme;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.DamageBlockModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class TrinityWitch extends Modifier implements ModifyDamageModifierHook,DamageBlockModifierHook{
    @Override
    public int getPriority() {
        return 10;
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.DAMAGE_BLOCK,ModifierHooks.MODIFY_HURT);
    }

    @Override
    public boolean isDamageBlocked(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount) {
        return source instanceof EntityDamageSource entityDamageSource && entityDamageSource.isThorns();
    }


    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        if(source.isMagic()){
            EntityDamageSource entityDamageSource=new EntityDamageSource("mika_reflect",context.getEntity());
            entityDamageSource.setThorns();
            entityDamageSource.bypassArmor().bypassMagic();
            var attacker=source.getEntity();
            if(attacker!=null){
                attacker.hurt(entityDamageSource,amount * 2f);
            }
        }
        return amount;
    }
}
