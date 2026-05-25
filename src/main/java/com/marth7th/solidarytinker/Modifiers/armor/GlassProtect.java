package com.marth7th.solidarytinker.Modifiers.armor;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.DamageBlockModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.ArrayList;
import java.util.List;

public class GlassProtect extends Modifier implements DamageBlockModifierHook , InventoryTickModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.DAMAGE_BLOCK,ModifierHooks.INVENTORY_TICK);
    }
    @Override
    public boolean isDamageBlocked(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount) {
        if(source.getEntity()!=null){
            return amount<4;
        }
        else if(source.isMagic())return false;
        else return amount<4;
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if(!isCorrectSlot)return;
        if(!(holder instanceof ServerPlayer serverPlayer))return;
        if((serverPlayer.tickCount%20)!=0)return;
        serverPlayer.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE,260,0,false,false,false));
        serverPlayer.setRemainingFireTicks(0);
        List<MobEffectInstance> copyList = new ArrayList<>(serverPlayer.getActiveEffects());
        for (MobEffectInstance instance : copyList) {
            if (instance.getEffect().isBeneficial()) continue;
            serverPlayer.removeEffect(instance.getEffect());break;
        }
        if(serverPlayer.tickCount%60==0){
            serverPlayer.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,260,1,false,false,false));
        }
    }
}
