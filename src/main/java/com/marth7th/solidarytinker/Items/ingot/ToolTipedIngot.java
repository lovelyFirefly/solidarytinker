package com.marth7th.solidarytinker.Items.ingot;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ToolTipedIngot extends Item {
    @Getter
    @Setter
    private int color;
    @Getter
    @Setter
    private List<Component>DefaultComponents;
    @Getter
    @Setter
    private List<Component>AltComponents;
    @Getter
    @Setter
    private List<Component>ShiftComponents;
    public ToolTipedIngot(Properties pProperties,int color,List<Component> defaultComponents,List<Component> shiftComponents,List<Component> altComponents) {
        super(pProperties);
        setColor(color);
        setDefaultComponents(defaultComponents);
        setShiftComponents(shiftComponents);
        setAltComponents(altComponents);
    }

    @Override
    public Component getName(ItemStack pStack) {
        return Component.translatable(this.getDescriptionId(pStack)).withStyle(style -> style.withColor(color));
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        if (pLevel != null && pLevel.isClientSide){
            if(Screen.hasAltDown()){
                pTooltipComponents.addAll(getAltComponents());
            }
            else if(Screen.hasShiftDown()){
                pTooltipComponents.addAll(getShiftComponents());
            }
            else pTooltipComponents.addAll(getDefaultComponents());
        }
        super.appendHoverText(pStack,pLevel,pTooltipComponents,pIsAdvanced);
    }
}
