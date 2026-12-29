package com.marth7th.solidarytinker.Modifiers.armor;

import com.hoshino.cti.util.Damage.DamageReductionUtil;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import com.marth7th.solidarytinker.register.SolidarytinkerSound;
import com.marth7th.solidarytinker.register.SolidarytinkerEffects;
import com.marth7th.solidarytinker.Util.MathUtil;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.EquipmentChangeModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.behavior.AttributesModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.EquipmentChangeContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.function.BiConsumer;

public class LurkAction extends NoLevelsModifier implements InventoryTickModifierHook , EquipmentChangeModifierHook , AttributesModifierHook {
    private static final int REDUCTION_LEVEL = 3;

    public LurkAction() {
        MinecraftForge.EVENT_BUS.addListener(this::onLivingHurt);
    }

    private void onLivingHurt(LivingHurtEvent event) {
        if (event.getAmount() <= 0 || !event.getEntity().hasEffect(SolidarytinkerEffects.lurk.get())) return;

        var source = event.getSource();
        float efficiency = DamageReductionUtil.getEfficiency(DamageSourceUtil.getDamageLevel(source), REDUCTION_LEVEL);
        if (efficiency <= 0F) return;

        float reduction = source.isMagic() ? 0.5F : 0.35F;
        event.setAmount(event.getAmount() * (1F - reduction * efficiency));
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.INVENTORY_TICK,ModifierHooks.EQUIPMENT_CHANGE,ModifierHooks.ATTRIBUTES);
    }
    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if(!isCorrectSlot)return;
        if(holder.tickCount%20!=0)return;
        holder.addEffect(new MobEffectInstance(SolidarytinkerEffects.lurk.get(),400,0,false,false,true));
    }

    @Override
    public void onEquip(IToolStackView tool, ModifierEntry modifier, EquipmentChangeContext context) {
        var entity=context.getEntity();
        if(entity.getLevel().isClientSide)return;
        boolean shouldPlay=false;
        var orTool=context.getOriginalTool();
        if(orTool==null){
            shouldPlay=true;
        }
        else if(!(orTool.getModifierLevel(this.getId())>0)){
            shouldPlay=true;
        }
        if(shouldPlay){
            entity.level.playSound(null,entity.getOnPos(), SolidarytinkerSound.lurk.get(), SoundSource.AMBIENT,1,1);
        }
    }

    @Override
    public void addAttributes(IToolStackView tool, ModifierEntry modifier, EquipmentSlot slot, BiConsumer<Attribute, AttributeModifier> consumer) {
        var attModifier=new AttributeModifier(MathUtil.UUIDFromSlot(slot,this.getId()), Attributes.MOVEMENT_SPEED.getDescriptionId(), 0.15f, AttributeModifier.Operation.MULTIPLY_BASE);
        consumer.accept(Attributes.MOVEMENT_SPEED,attModifier);
    }
}
