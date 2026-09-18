package com.marth7th.solidarytinker.Modifiers.armor;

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

    private float amountShouldCost(Player player, DamageSource source) {
        if (source.isBypassArmor() || source.isBypassMagic()) {
            return Math.max(player.getMaxHealth() * 0.2F, 4);
        }
        return Math.max(player.getMaxHealth() * 0.1F, 2);
    }

    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        var entity = context.getEntity();
        if (!(entity instanceof Player player)) return amount;
        if (ModifierLevel.getTotalArmorModifierlevel(player, this.getId()) > 0) {
            if ((source.getEntity() instanceof Player player1 && player != player1) || amount > player.getMaxHealth() * 100) {
                return amount;
            }
            float finalAmount = this.amountShouldCost(player, source);
            if (amount > player.getMaxHealth()) {
                return finalAmount * 1.5f;
            } else if (amount > player.getMaxHealth() * 0.3F) {
                return finalAmount;
            }
        }
        return amount;
    }
}
