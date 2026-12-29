package com.marth7th.solidarytinker.Modifiers.armor;

import com.marth7th.solidarytinker.Util.Method.DefenseUtil;
import com.marth7th.solidarytinker.Solidarytinker;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.armor.OnAttackedModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.display.TooltipModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;

public class DeepDiving extends Modifier implements ModifyDamageModifierHook, OnAttackedModifierHook , InventoryTickModifierHook , TooltipModifierHook {
    public static ResourceLocation charge = new ResourceLocation(Solidarytinker.MOD_ID, "emp_cd");

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MODIFY_HURT, ModifierHooks.ON_ATTACKED,ModifierHooks.INVENTORY_TICK,ModifierHooks.TOOLTIP);
    }

    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        int level = DefenseUtil.combinedLevel(context, slotType, this);
        if (level == 0) return amount;
        float reduction = context.getEntity().isInWater() ? 0.4F : Math.min(level, 3) * 0.18F;
        return amount * (1F - reduction * DefenseUtil.efficiency(source, 3));
    }

    @Override
    public void onAttacked(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        var attacker = source.getEntity();
        if (!(attacker instanceof Mob mob)) return;
        if (mob.getMaxHealth() < 6000) return;
        var data = mob.getPersistentData();
        var toolData = tool.getPersistentData();
        if (data.getInt("emp_cd") > 0) return;
        if (toolData.getInt(charge) > 0) return;
        data.putInt("emp",120);
        data.putInt("emp_cd",10);
        toolData.putInt(charge,12);
    }

    @Override
    public void addTooltip(IToolStackView tool, ModifierEntry modifier, @Nullable Player player, List<Component> tooltip, TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
        var waitSecond=tool.getPersistentData().getInt(charge);
        if(waitSecond==0){
            tooltip.add(Component.translatable("text.solidarytinker.deepdiving.electric_field_ready").withStyle(style -> style.withColor(this.getColor())));
        }else {
            tooltip.add(Component.translatable("text.solidarytinker.deepdiving.electric_field_cooldown", waitSecond).withStyle(style -> style.withColor(this.getColor())));
        }
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if(holder.tickCount%20!=0)return;
        var waitSecond=tool.getPersistentData().getInt(charge);
        if(waitSecond==0)return;
        tool.getPersistentData().putInt(charge,waitSecond-1);
    }
}

