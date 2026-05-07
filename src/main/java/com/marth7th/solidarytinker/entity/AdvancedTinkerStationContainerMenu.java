package com.marth7th.solidarytinker.entity;

import com.marth7th.solidarytinker.Items.TinkerToolPatternItem;
import com.marth7th.solidarytinker.register.SolidarytinkerMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.layout.LayoutSlot;
import slimeknights.tconstruct.library.tools.layout.StationSlotLayout;
import slimeknights.tconstruct.tables.menu.TabbedContainerMenu;
import slimeknights.tconstruct.tables.menu.slot.LazyResultSlot;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.tools.layout.LayoutSlot;
import slimeknights.tconstruct.library.tools.layout.StationSlotLayout;
import slimeknights.tconstruct.tables.menu.TabbedContainerMenu;



import java.util.ArrayList;
import java.util.List;

public class AdvancedTinkerStationContainerMenu extends TabbedContainerMenu<com.marth7th.solidarytinker.entity.AdvancedTinkerStationBlockEntity> {
    public Slot toolSlot;
    public List<Slot> inputSlots = new ArrayList<>();
    public Slot patternSlot;
    public Slot resultSlot;

    public AdvancedTinkerStationContainerMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, getTileEntityFromBuf(buf, AdvancedTinkerStationBlockEntity.class));
    }

    public AdvancedTinkerStationContainerMenu(int id, Inventory inv, AdvancedTinkerStationBlockEntity tile) {
        super(SolidarytinkerMenu.advancedTinkerStationContainer.get(), id, inv, tile);

        if (tile != null) {
            tile.setItemName("");
            tile.syncRecipe(inv.player);
            this.toolSlot = this.addSlot(new AdvancedTinkerStationSlot(tile, AdvancedTinkerStationBlockEntity.TINKER_SLOT, 0, 0));
            int inputCount = tile.getInputCount();
            for (int i = 0; i < inputCount; i++) {
                Slot slot = new AdvancedTinkerStationSlot(tile, AdvancedTinkerStationBlockEntity.INPUT_SLOT_START + i, 0, 0);
                this.inputSlots.add(this.addSlot(slot));
            }

            this.resultSlot = this.addSlot(new LazyResultSlot(tile.getCraftingResult(), 144, 33));

            this.patternSlot = this.addSlot(new Slot(tile, tile.getPatternSlotIndex(), 144, 11));
        }

        this.addInventorySlots(inv, 8, 92);
    }

    protected void addInventorySlots(Inventory inv, int xStart, int yStart) {
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(inv, col + row * 9 + 9, xStart + col * 18, yStart + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(inv, col, xStart + col * 18, yStart + 58));
        }
    }

    public void setToolSelection(StationSlotLayout layout) {
        if (this.tile == null || layout == null) return;
        LayoutSlot toolLayout = layout.getSlot(0);
        this.toolSlot.x = toolLayout.getX();
        this.toolSlot.y = toolLayout.getY();
        if (this.toolSlot instanceof AdvancedTinkerStationSlot atss) {
            atss.activate(toolLayout);
        }
        for (int i = 0; i < inputSlots.size(); i++) {
            Slot slot = inputSlots.get(i);
            LayoutSlot inputLayout = layout.getSlot(i + 1);
            if (slot instanceof AdvancedTinkerStationSlot atss) {
                if (inputLayout.isHidden()) {
                    atss.deactivate();
                    slot.x = -10000;
                } else {
                    atss.activate(inputLayout);
                    slot.x = inputLayout.getX();
                    slot.y = inputLayout.getY();
                }
            }
        }
        this.patternSlot.x = 144;
        this.patternSlot.y = 11;
    }

    @Override
    public @NotNull ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();

            int inputCount = tile.getInputCount();
            int resultSlotIdx = inputCount + 1;
            int patternSlotIdx = inputCount + 2;
            int playerInvStart = patternSlotIdx + 1;
            if (index <= patternSlotIdx) {
                if (!this.moveItemStackTo(stack, playerInvStart, playerInvStart + 36, true)) {
                    return ItemStack.EMPTY;
                }
                if (index == resultSlotIdx) {
                    slot.onQuickCraft(stack, result);
                }
            }
            else {
                if (stack.is(TinkerTags.Items.PATTERNS)) {
                    if (!this.moveItemStackTo(stack, patternSlotIdx, patternSlotIdx + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                else if (stack.getItem() instanceof IModifiable) {
                    if (!this.moveItemStackTo(stack, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                else if (!this.moveItemStackTo(stack, 1, resultSlotIdx, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (stack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (stack.getCount() == result.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, stack);
        }
        return result;
    }
}