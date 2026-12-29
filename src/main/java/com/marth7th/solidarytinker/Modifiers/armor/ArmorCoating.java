package com.marth7th.solidarytinker.Modifiers.armor;

import com.hoshino.cti.util.Damage.DamageReductionUtil;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.DamageBlockModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class ArmorCoating extends Modifier implements ModifyDamageModifierHook, DamageBlockModifierHook {
    @Override
    public int getPriority() {
        return 99;
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MODIFY_HURT,ModifierHooks.DAMAGE_BLOCK);
    }

    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        if (!(context.getEntity() instanceof Player player)) return amount;
        int damageLevel = DamageSourceUtil.getDamageLevel(source);
        float perLevel = player.getArmorValue() * 0.25F;
        float block = blockAmount(modifier.getLevel(), perLevel, damageLevel);
        if (block <= 0F) return amount;

        float remaining = player.getMaxHealth() * 0.5F;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot == slotType) break;
            IToolStackView previous = context.getToolInSlot(slot);
            if (previous == null || previous.isBroken()) continue;
            remaining -= blockAmount(previous.getModifierLevel(this), perLevel, damageLevel);
            if (remaining <= 0F) return amount;
        }
        return Math.max(0F, amount - Math.min(block, remaining));
    }

    @Override
    public boolean isDamageBlocked(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount) {
        return amount <= 1F && DamageSourceUtil.getDamageLevel(source) <= 2;
    }

    private static float blockAmount(int level, float perLevel, int damageLevel) {
        if (level <= 0) return 0F;
        return level * perLevel * DamageReductionUtil.getEfficiency(damageLevel, Math.min(3, level));
    }
}
