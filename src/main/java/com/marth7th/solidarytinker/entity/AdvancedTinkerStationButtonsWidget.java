package com.marth7th.solidarytinker.entity;

import net.minecraft.client.gui.components.Button;
import slimeknights.tconstruct.library.client.Icons;
import slimeknights.tconstruct.library.tools.layout.StationSlotLayout;
import slimeknights.tconstruct.tables.client.inventory.widget.SideButtonsWidget;
import slimeknights.tconstruct.tables.client.inventory.widget.SlotButtonItem;

import java.util.List;

public class AdvancedTinkerStationButtonsWidget extends SideButtonsWidget<SlotButtonItem> {

    public static final int COLUMN_COUNT = 5;

    public AdvancedTinkerStationButtonsWidget(AdvancedTinkerStationScreen parent, int leftPos, int topPos, List<StationSlotLayout> layouts, int style) {
        super(parent, leftPos, topPos, COLUMN_COUNT, rowsForCount(COLUMN_COUNT, layouts.size()),
                SlotButtonItem.WIDTH, SlotButtonItem.HEIGHT);

        Button.OnPress onButtonPressed = self -> {
            for (SlotButtonItem button : this.buttons) {
                button.pressed = false;
            }
            if (self instanceof SlotButtonItem slotInformationButton) {
                slotInformationButton.pressed = true;
                parent.onToolSelection(slotInformationButton.getLayout());
            }
        };

        for (int index = 0; index < layouts.size(); index++) {
            StationSlotLayout layout = layouts.get(index);

            SlotButtonItem slotButtonItem = new SlotButtonItem(index, -1, -1, layout, onButtonPressed);
            this.addInfoButton(slotButtonItem, style);
            if (layout == parent.getCurrentLayout()) {
                slotButtonItem.pressed = true;
            }
        }

        this.setButtonPositions();
    }

    private void addInfoButton(SlotButtonItem slotButtonItem, int style) {
        slotButtonItem.setGraphics(
                Icons.BUTTON.shift(0, -18 * style),
                Icons.BUTTON_HOVERED.shift(0, -18 * style),
                Icons.BUTTON_PRESSED.shift(0, -18 * style),
                Icons.ICONS);
        this.buttons.add(slotButtonItem);
    }

    public static int width(int columns) {
        return size(columns, SlotButtonItem.WIDTH);
    }
    public static int rowsForCount(int columns, int count) {
        return (count + columns - 1) / columns;
    }
}
