package com.marth7th.solidarytinker.Modifiers.armor;

import com.marth7th.solidarytinker.Util.Method.DefenseUtil;
import com.marth7th.solidarytinker.Util.Method.ModifierLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class AngelFox extends NoLevelsModifier implements ModifyDamageModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MODIFY_DAMAGE);
    }

    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        if (!(context.getEntity() instanceof Player player)) return amount;
        float health = player.getMaxHealth();
        if (amount <= health * 0.3F || amount > health * 100F) return amount;
        if (source.getEntity() instanceof Player attacker && attacker != player) return amount;
        if (ModifierLevel.getTotalArmorModifierlevel(player, getId()) <= 0) return amount;
        if (DefenseUtil.combinedLevel(context, slotType, this) == 0) return amount;

        float cap = Math.max(health * 0.1F, 2F);
        return DefenseUtil.capDamage(source, 2, amount, amount > health ? cap * 1.5F : cap);
    }
}
