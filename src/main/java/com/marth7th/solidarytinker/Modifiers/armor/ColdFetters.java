package com.marth7th.solidarytinker.Modifiers.armor;

import com.marth7th.solidarytinker.solidarytinker;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.armor.ProtectionModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class ColdFetters extends NoLevelsModifier implements InventoryTickModifierHook , ModifyDamageModifierHook {
    public static ResourceLocation ICE_SHIELD = solidarytinker.getResource("ice_shield");
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.INVENTORY_TICK,ModifierHooks.MODIFY_HURT);
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if(!isCorrectSlot)return;
        if(holder instanceof Player player){
            if(player.tickCount%60==0){
                if(!hasShield(tool)){
                    setShield(tool,true);
                    player.level.playSound(null,player.getOnPos(), SoundEvents.GLASS_PLACE, SoundSource.AMBIENT,1,1);
                }
            }
        }
    }
    private boolean hasShield(IToolStackView view){
        return view.getPersistentData().getBoolean(ICE_SHIELD);
    }
    private void setShield(IToolStackView view,boolean result){
         view.getPersistentData().putBoolean(ICE_SHIELD,result);
    }

    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        var entity=context.getEntity();
        if(hasShield(tool)){
            if(amount>entity.getMaxHealth() * 0.2f){
                setShield(tool,false);
                entity.level.playSound(null,entity.getOnPos(), SoundEvents.GLASS_BREAK, SoundSource.AMBIENT,1,1);
                return amount * 0.01f;
            }
            return 0;
        }
        return amount;
    }
}
