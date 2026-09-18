package com.marth7th.solidarytinker.Modifiers.armor;

import com.marth7th.solidarytinker.Util.DynamicColor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class AutoHealthInject extends Modifier implements InventoryTickModifierHook{
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.INVENTORY_TICK);
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if(!isCorrectSlot)return;
        if(world.isClientSide)return;
        var level=modifier.getLevel();
        var cd=Math.max(120,480-(level * 80));
        var healAmount=(holder.getMaxHealth()-holder.getHealth())/2;
        if(holder.tickCount%cd!=0)return;
        if(healAmount<2)return;
        holder.heal(healAmount);
    }
    @Override
    public @NotNull Component getDisplayName(int level) {
        return DynamicColor.HEALTH_INJECT.buildNameComponent(getTranslationKey(),level,null, true);
    }
}
