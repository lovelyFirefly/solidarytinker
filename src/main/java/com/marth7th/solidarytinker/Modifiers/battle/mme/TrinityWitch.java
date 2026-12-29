package com.marth7th.solidarytinker.Modifiers.battle.mme;

import com.marth7th.solidarytinker.Util.Method.DefenseUtil;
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
        return source instanceof EntityDamageSource hit && hit.isThorns()
                && DefenseUtil.efficiency(source, 5) == 1F;
    }


    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        boolean thorns = source instanceof EntityDamageSource hit && hit.isThorns();
        if (!thorns && !source.isMagic()) return amount;
        if (amount <= 0F || DefenseUtil.combinedLevel(context, slotType, this) == 0) return amount;

        float efficiency = DefenseUtil.efficiency(source, 5);
        if (thorns) return amount * (1F - efficiency);

        var attacker = source.getEntity();
        if (attacker != null) {
            EntityDamageSource reflected = new EntityDamageSource("mika_reflect", context.getEntity());
            reflected.setThorns();
            reflected.bypassArmor().bypassMagic();
            attacker.hurt(reflected, amount * 2F);
        }
        return amount * (1F - 0.9F * efficiency);
    }
}
