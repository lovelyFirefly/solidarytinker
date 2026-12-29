package com.marth7th.solidarytinker.Modifiers.armor;

import com.marth7th.solidarytinker.Util.Method.DefenseUtil;
import com.marth7th.solidarytinker.register.SolidarytinkerModifiers;
import com.marth7th.solidarytinker.Util.Method.ModifierLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class Clean extends NoLevelsModifier implements InventoryTickModifierHook, ModifyDamageModifierHook {
    public Clean() {
        MinecraftForge.EVENT_BUS.addListener(this::WhenEffectRemove);
        MinecraftForge.EVENT_BUS.addListener(this::MobEffectEvent);
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.INVENTORY_TICK, ModifierHooks.MODIFY_DAMAGE);
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity entity, int slotIndex, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if (!isCorrectSlot) return;
        var effects = entity.getActiveEffects();
        if (effects.isEmpty()) return;
        var iterator = effects.iterator();
        int index = 0;
        while (iterator.hasNext()) {
            MobEffect effect = iterator.next().getEffect();
            index++;
            if (effect.getCategory() == MobEffectCategory.BENEFICIAL) continue;
            entity.removeEffect(effect);
            if (index >= effects.size()) return;
            iterator = effects.iterator();
            for (int i = 0; i < index; i++) iterator.next();
        }
    }

    public void MobEffectEvent(MobEffectEvent.Applicable event) {
        if (event.getEntity() == null || event.getEffectInstance().getEffect().isBeneficial()) return;
        if (ModifierLevel.equipHasModifierLevel(event.getEntity(), SolidarytinkerModifiers.CLEAN_STATIC_MODIFIER.getId())) {
            event.setResult(Event.Result.DENY);
        }
    }

    public void WhenEffectRemove(MobEffectEvent.Remove event) {
        var instance = event.getEffectInstance();
        if (instance == null || !instance.getEffect().isBeneficial()) return;
        if (ModifierLevel.equipHasModifierLevel(event.getEntity(), this.getId())) {
            event.setCanceled(true);
        }
    }

    public static float damageMultiplier(LivingEntity entity, DamageSource source) {
        int count = 0;
        for (MobEffectInstance instance : entity.getActiveEffects()) {
            if (instance.getEffect().isBeneficial()) count++;
        }
        return 1F - Math.min(0.4F, 0.06F * count * DefenseUtil.efficiency(source, 4));
    }

    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        return amount * damageMultiplier(context.getEntity(), source);
    }
}
