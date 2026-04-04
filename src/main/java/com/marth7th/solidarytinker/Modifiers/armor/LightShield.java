package com.marth7th.solidarytinker.Modifiers.armor;

import com.marth7th.solidarytinker.solidarytinker;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class LightShield extends NoLevelsModifier implements ModifyDamageModifierHook , InventoryTickModifierHook {
    private static final ResourceLocation AB_AMOUNT = solidarytinker.getResource("mari_ab_amount");
    private static final ResourceLocation AB_COOLDOWN = solidarytinker.getResource("mari_ab_cooldown");

    private float getDamageAB(IToolStackView view) {
        return view.getPersistentData().getFloat(AB_AMOUNT);
    }

    private void setDamageAbAmount(IToolStackView view, float amount) {
        view.getPersistentData().putFloat(AB_AMOUNT, amount);
    }

    private boolean hasShield(IToolStackView view) {
        return getDamageAB(view) > 0;
    }

    private int getCooldown(IToolStackView view) {
        return view.getPersistentData().getInt(AB_COOLDOWN);
    }

    private void setCooldown(IToolStackView view, int amount) {
        view.getPersistentData().putInt(AB_COOLDOWN, amount);
    }
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MODIFY_DAMAGE,ModifierHooks.INVENTORY_TICK);
    }

    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        var living = context.getEntity();
        var world = living.level;
        setCooldown(tool, 30);
        if (hasShield(tool)) {
            if(!(getDamageAB(tool)>0))return amount;
            if(source.isMagic()){
                amount/=2;
            }
            if(amount>=getDamageAB(tool)){
                setDamageAbAmount(tool,0);
                world.playSound(null,living.getOnPos(), SoundEvents.GLASS_BREAK, SoundSource.AMBIENT,1,1);
            }
            else {
                setDamageAbAmount(tool, getDamageAB(tool) - amount);
            }
            return 0;
        }
        return amount;
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if (world.isClientSide || !isCorrectSlot) return;
        if (holder.tickCount % 20 != 0) return;

        float maxShield = holder.getMaxHealth() * 0.4f;
        float currentShield = getDamageAB(tool);
        int cooldown = getCooldown(tool);

        if (cooldown > 0) {
            setCooldown(tool, cooldown - 1);
        }
        else if (currentShield < maxShield) {
            world.playSound(null, holder.getX(), holder.getY(), holder.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.0f, 1.2f);
            setDamageAbAmount(tool, maxShield);
        }
    }
}
