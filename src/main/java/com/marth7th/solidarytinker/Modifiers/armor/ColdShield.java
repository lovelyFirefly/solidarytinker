package com.marth7th.solidarytinker.Modifiers.armor;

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
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class ColdShield extends Modifier implements InventoryTickModifierHook, ModifyDamageModifierHook {
    private static final int SHIELD_LEVEL = 4;
    public static final ResourceLocation ICE_SHIELD_COUNT = Solidarytinker.getResource("ice_shield_count");

    @Override
    public int getPriority() {
        return 25601440;
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.INVENTORY_TICK, ModifierHooks.MODIFY_DAMAGE);
    }

    @Override
    public @NotNull Component getDisplayName(IToolStackView tool, ModifierEntry entry) {
        return  Component.translatable(getTranslationKey()).append(Component.translatable("text.solidarytinker.coldshield.frost_shield_charges", getShieldCount(tool))).withStyle(style -> style.withColor(getTextColor()));
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if (!isCorrectSlot) return;
        if (!world.isClientSide && holder instanceof Player player) {
            if (player.tickCount % 200 == 0) {
                int currentShields = getShieldCount(tool);
                if (currentShields < 2 * modifier.getLevel()) {
                    setShieldCount(tool, Math.min(2*modifier.getLevel(),getShieldCount(tool)+2));
                    world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.STONE_PLACE, SoundSource.PLAYERS, 0.3F, 1.0F);
                }
            }
        }
    }

    private int getShieldCount(IToolStackView view) {
        return view.getPersistentData().getInt(ICE_SHIELD_COUNT);
    }

    private void setShieldCount(IToolStackView view, int count) {
        view.getPersistentData().putInt(ICE_SHIELD_COUNT, count);
    }

    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        int shields = getShieldCount(tool);
        if (amount <= 0 || shields <= 0) {
            return amount;
        }
        float efficiency = DamageReductionUtil.getEfficiency(DamageSourceUtil.getDamageLevel(source), SHIELD_LEVEL);
        if (efficiency <= 0F) return amount;

        LivingEntity entity = context.getEntity();
        Level world = entity.level;
        if (amount > entity.getMaxHealth() * 0.2f) {
            int cost = (int) Math.ceil(1F / efficiency);
            setShieldCount(tool, Math.max(0, shields - cost));

            if (!world.isClientSide) {
                world.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F, 0.8F);
            }
        } else {
            if (!world.isClientSide) {
                world.playSound(null, entity.getX(), entity.getY(), entity.getZ(), SoundEvents.STONE_HIT, SoundSource.PLAYERS, 0.4F, 1.5F);
            }
        }
        return 0;
    }
}
