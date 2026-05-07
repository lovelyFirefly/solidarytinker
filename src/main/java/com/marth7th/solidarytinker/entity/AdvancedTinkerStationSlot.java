package com.marth7th.solidarytinker.entity;

import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.tools.layout.LayoutSlot;
import slimeknights.tconstruct.tables.block.entity.inventory.LazyResultContainer;

import javax.annotation.Nullable;

public class AdvancedTinkerStationSlot extends Slot {
    private final LazyResultContainer craftResult;
    private LayoutSlot layout = null;

    public AdvancedTinkerStationSlot(AdvancedTinkerStationBlockEntity tile, int index, int xPosition, int yPosition) {
        super(tile, index, xPosition, yPosition);
        this.craftResult = tile.getCraftingResult();
    }


    public void activate(LayoutSlot layout) {
        this.layout = layout;
    }

    public void deactivate() {
        this.layout = null;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return stack.isEmpty() || (layout != null && layout.isValid(stack));
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (this.container instanceof AdvancedTinkerStationBlockEntity te) {
            te.getCraftingResult().clearContent();
        }
    }
}
