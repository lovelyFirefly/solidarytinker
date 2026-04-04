package com.marth7th.solidarytinker.Modifiers.armor;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class HealLight extends NoLevelsModifier implements InventoryTickModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.INVENTORY_TICK);
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if(isCorrectSlot){
            if (holder.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
                holder.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            }
            if (holder.hasEffect(MobEffects.CONFUSION)) {
                holder.removeEffect(MobEffects.CONFUSION);
            }
            if (holder.hasEffect(MobEffects.BLINDNESS)) {
                holder.removeEffect(MobEffects.BLINDNESS);
            }
            if (holder.hasEffect(MobEffects.LEVITATION)) {
                holder.removeEffect(MobEffects.LEVITATION);
            }
        }
    }
}
