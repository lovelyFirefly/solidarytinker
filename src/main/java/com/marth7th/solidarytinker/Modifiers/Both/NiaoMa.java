package com.marth7th.solidarytinker.Modifiers.Both;

import com.marth7th.solidarytinker.solidarytinker;
import com.marth7th.solidarytinker.util.compound.DynamicComponentUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.display.TooltipModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;

public class NiaoMa extends Modifier implements TooltipModifierHook {
    public static final ResourceLocation naima= solidarytinker.getResource("natsu_heal");
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOLTIP);
    }

    @Override
    public void addTooltip(IToolStackView tool, ModifierEntry modifier, @Nullable Player player, List<Component> tooltip, TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
        if(player==null)return;
        int[] statsColor = new int[]{0xdbffb9, 0xaffff6};
        var current=tool.getPersistentData().getInt(naima);
        var com1= DynamicComponentUtil.scrollColorfulText.getColorfulText("你目前喝过",current+"次奶妈的鸟",statsColor,20,20,false);
        var com2= DynamicComponentUtil.scrollColorfulText.getColorfulText("额外获得",current * 0.138 * 100+"%治疗效果提升",statsColor,20,20,false);
        tooltip.add(com1);
        tooltip.add(com2);

    }
}
