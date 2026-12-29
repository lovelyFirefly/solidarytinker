package com.marth7th.solidarytinker.Modifiers.battle.mme;

import com.hoshino.cti.util.Damage.DamageReductionUtil;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import com.marth7th.solidarytinker.Solidarytinker;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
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

public class MagicShield extends Modifier implements ModifyDamageModifierHook, OnAttackedModifierHook, InventoryTickModifierHook, TooltipModifierHook {
    private static final int SHIELD_LEVEL = 4;
    private static final ResourceLocation LLK_SHIELD_AMOUNT = Solidarytinker.getResource("llk_shield_amount");
    private static final ResourceLocation COMPACT_TIME = Solidarytinker.getResource("llk_ab_cooldown");

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MODIFY_DAMAGE, ModifierHooks.ON_ATTACKED, ModifierHooks.INVENTORY_TICK, ModifierHooks.TOOLTIP);
    }

    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifierEntry, EquipmentContext equipmentContext, EquipmentSlot equipmentSlot, DamageSource damageSource, float amount, boolean isDirectDamage) {
        float shield = getShieldAmount(tool);
        if (shield <= 0 || amount <= 0) return amount;

        int damageLevel = DamageSourceUtil.getDamageLevel(damageSource);
        float efficiency = DamageReductionUtil.getEfficiency(damageLevel, SHIELD_LEVEL);
        if (efficiency <= 0F) return amount;

        // 穿透只增加盾量消耗，破盾的这一击仍然完全吸收。
        float absorption = damageSource.isMagic() ? 2.5F : 1F;
        float cost = amount / (absorption * efficiency);
        setShieldAmount(tool, Math.max(0F, shield - cost));
        if (cost >= shield) {
            var living = equipmentContext.getEntity();
            living.level.playSound(null, living.getOnPos(), SoundEvents.ITEM_BREAK, SoundSource.AMBIENT, 1, 1.5f);
        }
        return 0F;
    }

    @Override
    public void onAttacked(IToolStackView iToolStackView, ModifierEntry modifierEntry, EquipmentContext equipmentContext, EquipmentSlot equipmentSlot, DamageSource damageSource, float v, boolean b) {
        setCooldown(iToolStackView, 15);
    }

    @Override
    public void onInventoryTick(IToolStackView iToolStackView, ModifierEntry modifierEntry, Level level, LivingEntity livingEntity, int i, boolean b, boolean b1, ItemStack itemStack) {
        if (livingEntity.tickCount % 20 != 0) return;
        var modifierLevel = modifierEntry.getLevel();
        int cooldown = getCooldown(iToolStackView);
        if (cooldown > 0) {
            setCooldown(iToolStackView, cooldown - 1);
        } else {
            if (getShieldAmount(iToolStackView) < getMaxShieldAmount(livingEntity, modifierLevel)) {
                setShieldAmount(iToolStackView, livingEntity.getMaxHealth() * 0.7f * modifierLevel);
            }
        }
    }

    private int getCooldown(IToolStackView view) {
        return view.getPersistentData().getInt(COMPACT_TIME);
    }

    private void setCooldown(IToolStackView view, int amount) {
        view.getPersistentData().putInt(COMPACT_TIME, amount);
    }

    private float getShieldAmount(IToolStackView view) {
        return view.getPersistentData().getFloat(LLK_SHIELD_AMOUNT);
    }

    private float getMaxShieldAmount(LivingEntity living, int modifierLevel) {
        return living.getMaxHealth() * modifierLevel * 0.7f;
    }

    private void setShieldAmount(IToolStackView view, float amount) {
        view.getPersistentData().putFloat(LLK_SHIELD_AMOUNT, amount);
    }

    @Override
    public void addTooltip(IToolStackView iToolStackView, ModifierEntry modifierEntry, @Nullable Player player, List<Component> list, TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
        if (player == null) return;
        float amount = getShieldAmount(iToolStackView);
        var stringAmount = String.format("%.2f", amount);
        list.add(Component.translatable("text.solidarytinker.magicshield.magic_shield_remaining", stringAmount).withStyle(style -> style.withColor(0xd682ff)));
    }
}
