package com.marth7th.solidarytinker.Modifiers.armor;

import com.marth7th.solidarytinker.Solidarytinker;
import com.marth7th.solidarytinker.Util.MathUtil;
import com.marth7th.solidarytinker.Util.Compound.DynamicComponentUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.AttributesModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.display.TooltipModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;
import java.util.function.BiConsumer;

public class SomatizationDemon extends Modifier implements InventoryTickModifierHook, AttributesModifierHook, TooltipModifierHook {
    public static ResourceLocation Time = Solidarytinker.getResource("demon_time");
    private int getTime(IToolStackView view){
        return view.getPersistentData().getInt(Time);
    }
    private void setTime(IToolStackView view,int time){
         view.getPersistentData().putInt(Time,time);
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.INVENTORY_TICK,ModifierHooks.ATTRIBUTES,ModifierHooks.TOOLTIP);
    }

    @Override
    public void addAttributes(IToolStackView tool, ModifierEntry modifier, EquipmentSlot slot, BiConsumer<Attribute, AttributeModifier> consumer) {
        var currentTime=getTime(tool);
        var scale=currentTime/10f;
        var attModifier=new AttributeModifier(MathUtil.UUIDFromSlot(slot,this.getId()), Attributes.MAX_HEALTH.getDescriptionId(), 500f * scale * modifier.getLevel() , AttributeModifier.Operation.ADDITION);
        consumer.accept(Attributes.MAX_HEALTH,attModifier);
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if(!isCorrectSlot)return;
        if(holder.tickCount%200==0){
            var time=getTime(tool);
            if(time<1000){
                time++;
                setTime(tool,time);
            }
        }
    }

    @Override
    public void addTooltip(IToolStackView tool, ModifierEntry modifier, @Nullable Player player, List<Component> tooltip, TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
        var current=getTime(tool);
        float scale=current/10f;
        var string=String.format("%.2f",scale);
        if(player==null)return;
        var com= DynamicComponentUtil.BreathColorfulText.getColorfulText(Component.translatable("text.solidarytinker.somatizationdemon.somatization").getString(), ":" + string+"%",new int[] {0x99b1ff},60,1000,0.3f,false);
        tooltip.add(com);
    }
}
