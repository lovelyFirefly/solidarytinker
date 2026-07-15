package com.marth7th.solidarytinker.Modifiers.armor;

import com.marth7th.solidarytinker.util.MathUtil;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.AttributesModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;
import java.util.function.BiConsumer;

public class HealHalo extends Modifier implements InventoryTickModifierHook , AttributesModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.INVENTORY_TICK,ModifierHooks.ATTRIBUTES);
    }
    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if (world.isClientSide || !isCorrectSlot || holder.tickCount % 30 != 0) {
            return;
        }
        int level = modifier.getLevel();
        float holderMaxHealth = holder.getMaxHealth();
        var area = holder.getBoundingBox().inflate(6);
        List<LivingEntity> targets = world.getEntitiesOfClass(LivingEntity.class, area, living -> living.isAlive()&&living!=holder);
        for (LivingEntity target : targets) {
            if (target instanceof Player player) {
                player.heal(holderMaxHealth * 0.08f * level);
            }
            else if (target instanceof Mob mob) {
                if(mob.getHealth()==mob.getMaxHealth())continue;
                if (!(mob instanceof Enemy) && !(mob instanceof NeutralMob)) {
                    mob.heal(holderMaxHealth * 0.04f * level);
                }
            }
        }
        holder.heal(holderMaxHealth * 0.08f * level);
    }

    @Override
    public void addAttributes(IToolStackView tool, ModifierEntry modifier, EquipmentSlot slot, BiConsumer<Attribute, AttributeModifier> consumer) {
        var attModifier=new AttributeModifier(
                MathUtil.UUIDFromSlot(slot,this.getId()),
                "玛丽额外血量",
                100 * modifier.getLevel(),
                AttributeModifier.Operation.ADDITION
        );
        consumer.accept(Attributes.MAX_HEALTH,attModifier);
    }
}
