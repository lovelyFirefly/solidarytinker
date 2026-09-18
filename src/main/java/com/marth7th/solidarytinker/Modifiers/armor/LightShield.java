package com.marth7th.solidarytinker.Modifiers.armor;

import com.marth7th.solidarytinker.Solidarytinker;
import com.marth7th.solidarytinker.register.SolidarytinkerSound;
import com.marth7th.solidarytinker.Util.Method.ModifierLevel;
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
import slimeknights.tconstruct.library.modifiers.hook.armor.EquipmentChangeModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.armor.OnAttackedModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.display.TooltipModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.EquipmentChangeContext;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;

public class LightShield extends Modifier implements ModifyDamageModifierHook, OnAttackedModifierHook, InventoryTickModifierHook, TooltipModifierHook , EquipmentChangeModifierHook {
    private static final ResourceLocation MARI_SHIELD_AMOUNT = Solidarytinker.getResource("mari_shield_amount");
    private static final ResourceLocation COMPACT_TIME = Solidarytinker.getResource("mari_ab_cooldown");

    @Override
    public int getPriority() {
        return 20;
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MODIFY_DAMAGE, ModifierHooks.ON_ATTACKED, ModifierHooks.INVENTORY_TICK, ModifierHooks.TOOLTIP,ModifierHooks.EQUIPMENT_CHANGE);
    }

    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifierEntry, EquipmentContext equipmentContext, EquipmentSlot equipmentSlot, DamageSource damageSource, float amount, boolean isDirectDamage) {
        var living = equipmentContext.getEntity();
        var sourceID=damageSource.getMsgId();
        if(sourceID.equals("dementor")||sourceID.equals("dispell"))return amount;
        var totalLevel= ModifierLevel.getTotalArmorModifierlevel(living,this.getId());

        if(damageSource.isBypassInvul()&&totalLevel<9){
            return amount;
        }
        if (canProtect(tool)) {
            float lastAmount = getShieldAmount(tool);
            float currentAmount = amount;
            if (damageSource.isMagic() || damageSource.isExplosion()) {
                currentAmount /= 2;
            }
            if (currentAmount > lastAmount) {
                setShieldAmount(tool, 0);
                living.level.playSound(null, living.getOnPos(), SoundEvents.BEACON_DEACTIVATE, SoundSource.AMBIENT, 1, 1.0f);
            } else {
                setShieldAmount(tool, lastAmount - currentAmount);
            }
            return 0;
        }
        return amount;
    }
    @Override
    public void onEquip(IToolStackView tool, ModifierEntry modifier, EquipmentChangeContext context) {
        var entity=context.getEntity();
        if(entity.getLevel().isClientSide)return;
        if(context.getChangedSlot()==EquipmentSlot.MAINHAND)return;
        boolean shouldPlay=false;
        var orTool=context.getOriginalTool();
        if(orTool==null){
            shouldPlay=true;
        }
        else if(!(orTool.getModifierLevel(this.getId())>0)){
            shouldPlay=true;
        }
        if(shouldPlay){
            entity.level.playSound(null,entity.getOnPos(),  SolidarytinkerSound.full_charged.get(), SoundSource.AMBIENT,0.7f,1);
        }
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
            if (getShieldAmount(iToolStackView) == 0) {
                level.playSound(null, livingEntity.getOnPos(), SoundEvents.BEACON_ACTIVATE, SoundSource.AMBIENT, 0.8f, 1.0f);
                setShieldAmount(iToolStackView, livingEntity.getMaxHealth() * 0.7f * modifierLevel);
            } else if (getShieldAmount(iToolStackView) < getMaxShieldAmount(livingEntity, modifierLevel)) {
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
        return view.getPersistentData().getFloat(MARI_SHIELD_AMOUNT);
    }

    private float getMaxShieldAmount(LivingEntity living, int modifierLevel) {
        return living.getMaxHealth() * modifierLevel * 0.7f;

    }

    private void setShieldAmount(IToolStackView view, float amount) {
        view.getPersistentData().putFloat(MARI_SHIELD_AMOUNT, amount);
    }

    private boolean canProtect(IToolStackView view) {
        return getShieldAmount(view) > 0;
    }

    @Override
    public void addTooltip(IToolStackView iToolStackView, ModifierEntry modifierEntry, @Nullable Player player, List<Component> list, TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
        if (player == null) return;
        float amount = getShieldAmount(iToolStackView);
        var stringAmount = String.format("%.2f", amount);
        list.add(Component.literal("圣光护盾剩余量:" + stringAmount).withStyle(style -> style.withColor(0xffba81)));
    }
}
