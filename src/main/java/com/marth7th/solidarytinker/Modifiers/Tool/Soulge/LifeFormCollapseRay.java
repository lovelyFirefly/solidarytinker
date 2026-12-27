package com.marth7th.solidarytinker.Modifiers.Tool.Soulge;

import com.marth7th.solidarytinker.Solidarytinker;
import com.marth7th.solidarytinker.register.SolidarytinkerToolstats;
import com.marth7th.solidarytinker.tools.tinkeritem.Soulge.SoulGe;
import com.marth7th.solidarytinker.tools.tinkeritem.Soulge.SoulgeHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.display.TooltipModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;

public class LifeFormCollapseRay extends NoLevelsModifier implements MeleeDamageModifierHook , InventoryTickModifierHook , TooltipModifierHook {
    public static final ResourceLocation LFCR_ENERGY_RELOAD = Solidarytinker.getResource("lfcr_energy_reload");
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_DAMAGE,ModifierHooks.INVENTORY_TICK,ModifierHooks.TOOLTIP);
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {
        if(!(tool.getItem() instanceof SoulGe))return damage;

        boolean mode= SoulgeHelper.isSmogMode(tool);
        boolean single= SoulgeHelper.isSingleMode(tool);
        if(!mode&&!single)return damage;

        float killSca=tool.getStats().get(SolidarytinkerToolstats.KILLTHRESHOLD);
        var finalScale=1+(killSca * 2);

        var point=getPoint(tool);
        var extraScale=1+(point * 0.015f);

        return damage * finalScale * extraScale;
    }
    public static int getPoint(IToolStackView view){
        return view.getPersistentData().getInt(LFCR_ENERGY_RELOAD);
    }
    public static void setPoint(IToolStackView view,int amount){
        view.getPersistentData().putInt(LFCR_ENERGY_RELOAD,amount);
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if(holder.tickCount%20!=0)return;
        if(!(tool.getItem() instanceof SoulGe))return;
        var currentPoint=tool.getPersistentData().getInt(SoulGe.HAS_USED_TICK);
        var currentChargePoint=getPoint(tool);
        if(currentPoint>=0){
            tool.getPersistentData().putInt(SoulGe.HAS_USED_TICK,currentPoint-1);
        }
        boolean mode= SoulgeHelper.isSmogMode(tool);
        if(!mode)return;
        if(currentPoint<=0&&currentChargePoint<100){
            setPoint(tool,currentChargePoint+1);
        }
    }

    @Override
    public void addTooltip(IToolStackView tool, ModifierEntry modifier, @Nullable Player player, List<Component> tooltip, TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
        boolean mode= SoulgeHelper.isSmogMode(tool);
        if(!mode)return;
        var currentChargePoint=getPoint(tool);
        tooltip.add(Component.translatable("text.solidarytinker.lifeformcollapseray.black_mist_charge", currentChargePoint).withStyle(style -> style.withColor(0x34bc9a)));
    }
}
