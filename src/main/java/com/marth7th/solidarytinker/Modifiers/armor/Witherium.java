package com.marth7th.solidarytinker.Modifiers.armor;

import com.marth7th.solidarytinker.Util.Method.DefenseUtil;
import com.marth7th.solidarytinker.Util.MathUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.DamageBlockModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.behavior.AttributesModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import java.util.function.BiConsumer;

public class Witherium extends Modifier implements InventoryTickModifierHook, ModifyDamageModifierHook , ToolStatsModifierHook , DamageBlockModifierHook , AttributesModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MODIFY_HURT,ModifierHooks.INVENTORY_TICK,ModifierHooks.TOOL_STATS,ModifierHooks.DAMAGE_BLOCK,ModifierHooks.ATTRIBUTES);
    }

    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        var entity=context.getEntity();
        if(entity.getHealth()/entity.getMaxHealth()<=0.5f){
            return amount * (1F - 0.33F * DefenseUtil.efficiency(source, 4));
        }
        return amount;
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        var level=modifier.getLevel();
        ToolStats.ARMOR.multiply(builder,1+0.3f * level);
        ToolStats.ARMOR_TOUGHNESS.multiply(builder,1+0.3f * level);
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if(!isCorrectSlot)return;
        if(!(holder instanceof ServerPlayer serverPlayer))return;
        if(serverPlayer.hasEffect(MobEffects.WITHER)){
            serverPlayer.removeEffect(MobEffects.WITHER);
        }
        if(serverPlayer.tickCount%20!=0)return;
        serverPlayer.heal(serverPlayer.getMaxHealth() * 0.02f);
    }

    @Override
    public boolean isDamageBlocked(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount) {
        var entity=context.getEntity();
        if(entity.getHealth()/entity.getMaxHealth()<=0.5) {
            return source.isProjectile() || source.isExplosion();
        }
        return false;
    }

    @Override
    public void addAttributes(IToolStackView tool, ModifierEntry modifier, EquipmentSlot slot, BiConsumer<Attribute, AttributeModifier> consumer) {
        var attModifier=new AttributeModifier(MathUtil.UUIDFromSlot(slot,this.getId()), Attributes.MAX_HEALTH.getDescriptionId(), 0.4f * modifier.getLevel(), AttributeModifier.Operation.MULTIPLY_BASE);
        consumer.accept(Attributes.MAX_HEALTH,attModifier);
    }
}
