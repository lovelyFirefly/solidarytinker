package com.marth7th.solidarytinker.Modifiers.armor;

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

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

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
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity entity, int index, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if (!isCorrectSlot) return;
        Collection<MobEffectInstance> harmeffect = entity.getActiveEffects();
        for (int i = 0; i < harmeffect.size(); i++) {
            MobEffectInstance effect = harmeffect.stream().toList().get(i);
            MobEffect mobEffect = effect.getEffect();
            if (mobEffect.getCategory() != MobEffectCategory.BENEFICIAL) {
                entity.removeEffect(mobEffect);
            }
        }
    }


    public void MobEffectEvent(MobEffectEvent.Applicable event) {
        if (event.getEntity() != null && event.getEntity() instanceof LivingEntity) {
            if (ModifierLevel.equipHasModifierLevel(event.getEntity(), SolidarytinkerModifiers.CLEAN_STATIC_MODIFIER.getId())) {
                if (!event.getEffectInstance().getEffect().isBeneficial())
                    event.setResult(Event.Result.DENY);
            }
        }
    }

    public void WhenEffectRemove(MobEffectEvent.Remove event) {
        if (ModifierLevel.equipHasModifierLevel(event.getEntity(), this.getId())) {
            if (event.getEffectInstance() != null) {
                if (event.getEffectInstance().getEffect().isBeneficial()) {
                    event.setCanceled(true);
                }
            }
        }
    }

    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        var entity = context.getEntity();
        List<MobEffectInstance> BeneficialEffects = entity.getActiveEffects().stream().toList();
        List<MobEffect> Beneficial = new ArrayList<>();
        for (int i = 0; i < BeneficialEffects.size(); i++) {
            MobEffect effect = BeneficialEffects.stream().toList().get(i).getEffect();
            if (effect.isBeneficial()) {
                Beneficial.add(effect);
            }
        }
        return amount * Math.max(1 - 0.06F * Beneficial.size(), 0.4F);
    }
}
