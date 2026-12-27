package com.marth7th.solidarytinker.Modifiers.Tool.Soulge;

import com.marth7th.solidarytinker.Solidarytinker;
import com.marth7th.solidarytinker.tools.tinkeritem.Soulge.SoulGe;
import com.marth7th.solidarytinker.tools.tinkeritem.Soulge.SoulgeHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.display.TooltipModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.List;

public class NeverEndWaves extends NoLevelsModifier implements MeleeDamageModifierHook , InventoryTickModifierHook , TooltipModifierHook , ModifyDamageModifierHook {
    private static final ResourceLocation WAVE_ANG=Solidarytinker.getResource("wave_ang");
    public NeverEndWaves(){
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL,this::onHeal);
    }
    private void onHeal(LivingHealEvent event){
        var entity=event.getEntity();
        if(!(entity instanceof Player player))return;
        if(!(entity.getMainHandItem().getItem() instanceof SoulGe))return;
        var stack=player.getMainHandItem();
        var view= ToolStack.from(stack);
        if(!SoulgeHelper.isTorrentMode(view))return;
        if(view.getModifierLevel(this.getId())>0){
            var current=view.getPersistentData().getInt(WAVE_ANG);
            if(current>=3)return;
            view.getPersistentData().putInt(WAVE_ANG,current+1);
        }
    }
    @Override
    public int getPriority() {
        return 96;
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_DAMAGE,ModifierHooks.INVENTORY_TICK,ModifierHooks.TOOLTIP,ModifierHooks.MODIFY_DAMAGE);
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {
        var current=tool.getPersistentData().getInt(WAVE_ANG);
        return damage *(1+ (0.14f*current));
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if(holder.tickCount%100==0){
            var current=tool.getPersistentData().getInt(WAVE_ANG);
            if(current>0){
                tool.getPersistentData().putInt(WAVE_ANG,current-1);
            }
        }
    }

    @Override
    public void addTooltip(IToolStackView tool, ModifierEntry modifier, @Nullable Player player, List<Component> tooltip, TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
        var current=tool.getPersistentData().getInt(WAVE_ANG);
        if(current>0){
            tooltip.add(Component.translatable("text.solidarytinker.neverendwaves.wrathful_soul_stacks", current).withStyle(style -> style.withColor(getColor())));
        }
    }

    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        if(!SoulgeHelper.isTorrentMode(tool))return amount;
        var current=tool.getPersistentData().getInt(WAVE_ANG);
        if(current>=3)return amount;
        tool.getPersistentData().putInt(WAVE_ANG,current+1);
        return amount;
    }
}
