package com.marth7th.solidarytinker.Modifiers.battle.mme;

import com.marth7th.solidarytinker.solidarytinker;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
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
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class MagicShield extends Modifier implements ModifyDamageModifierHook, InventoryTickModifierHook {
    private static final ResourceLocation DAMAGE_AB_AMOUNT = solidarytinker.getResource("llk_damage_ab_amount");
    private static final ResourceLocation AB_COOLDOWN = solidarytinker.getResource("llk_ab_cooldown");

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MODIFY_DAMAGE, ModifierHooks.INVENTORY_TICK);
    }

    @Override
    public int getPriority() {
        return 120;
    }

    private float getDamageAB(IToolStackView view) {
        return view.getPersistentData().getFloat(DAMAGE_AB_AMOUNT);
    }

    private void setDamageAbAmount(IToolStackView view, float amount) {
        view.getPersistentData().putFloat(DAMAGE_AB_AMOUNT, amount);
    }

    private boolean canProtect(IToolStackView view, LivingEntity living) {
        return !(getDamageAB(view) >= living.getMaxHealth() * 1.2f);
    }

    private int getCooldown(IToolStackView view) {
        return view.getPersistentData().getInt(AB_COOLDOWN);
    }

    private void setCooldown(IToolStackView view, int amount) {
        view.getPersistentData().putInt(AB_COOLDOWN, amount);
    }

    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        var living = context.getEntity();
        var world = living.level;
        setCooldown(tool, 10);
        if (canProtect(tool, living)) {
            setDamageAbAmount(tool, getDamageAB(tool) + amount * 0.9f);
            if (!world.isClientSide && world instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.WITCH, living.getX(), living.getY(0.5), living.getZ(), 10, 0.3, 0.5, 0.3, 0.05);
                return amount * 0.1f;
            }
            return amount;
        }
        return amount;
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if (world.isClientSide) return;
        if (holder.tickCount % 20 != 0) return;
        int cooldown = getCooldown(tool);
        if (cooldown > 0) {
            setCooldown(tool, cooldown - 1);
        } else {
            if (getDamageAB(tool) > 0) {
                setDamageAbAmount(tool, 0);
            }
        }
    }
}
