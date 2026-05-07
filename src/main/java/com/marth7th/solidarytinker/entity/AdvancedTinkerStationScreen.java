package com.marth7th.solidarytinker.entity;

import com.marth7th.solidarytinker.shelf.Network.Packet.ADTinkerStationSelectionPacket;
import com.marth7th.solidarytinker.shelf.Network.STChannel;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import lombok.Getter;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.NotNull;
import slimeknights.mantle.client.screen.ElementScreen;
import slimeknights.mantle.client.screen.ModuleScreen;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.network.TinkerNetwork;
import slimeknights.tconstruct.library.tools.layout.LayoutSlot;
import slimeknights.tconstruct.library.tools.layout.StationSlotLayout;
import slimeknights.tconstruct.library.tools.layout.StationSlotLayoutLoader;
import slimeknights.tconstruct.tables.client.inventory.BaseTabbedScreen;
import slimeknights.tconstruct.tables.client.inventory.module.InfoPanelScreen;
import slimeknights.tconstruct.tables.client.inventory.widget.TinkerStationButtonsWidget;
import slimeknights.tconstruct.tables.network.TinkerStationSelectionPacket;

import java.util.ArrayList;
import java.util.List;


public class AdvancedTinkerStationScreen extends BaseTabbedScreen<AdvancedTinkerStationBlockEntity, AdvancedTinkerStationContainerMenu> {
    @Getter
    private StationSlotLayout defaultLayout;
    @Getter
    private StationSlotLayout currentLayout;
    private final int maxInputs;

    private static final ResourceLocation TINKER_STATION_TEXTURE = TConstruct.getResource("textures/gui/tinker_station.png");
    private static final ElementScreen SLOT_BACKGROUND = new ElementScreen(176, 0, 18, 18);
    private static final ElementScreen SLOT_BORDER = new ElementScreen(194, 0, 18, 18);

    protected AdvancedTinkerStationButtonsWidget buttonsScreen;
    protected InfoPanelScreen tinkerInfo;
    protected InfoPanelScreen modifierInfo;
    protected EditBox textField;

    public AdvancedTinkerStationScreen(AdvancedTinkerStationContainerMenu container, Inventory playerInventory, Component title) {
        super(container, playerInventory, title);

        AdvancedTinkerStationBlockEntity te = container.getTile();
        this.maxInputs = te != null ? te.getInputCount() : 5;

        if (te == null) {
            this.defaultLayout = StationSlotLayout.EMPTY;
        } else {
            this.defaultLayout = StationSlotLayoutLoader.getInstance().get(Registry.BLOCK.getKey(te.getBlockState().getBlock()));
        }
        this.currentLayout = this.defaultLayout;

        this.tinkerInfo = new InfoPanelScreen(this, container, playerInventory, title);
        this.modifierInfo = new InfoPanelScreen(this, container, playerInventory, title);
        this.addModule(this.tinkerInfo);
        this.addModule(this.modifierInfo);

        this.imageHeight = 174;
    }

    @Override
    public void init() {
        this.topPos += 4;
        this.cornerY += 4;

        this.tinkerInfo.xOffset = 2;
        this.tinkerInfo.yOffset = 5;
        this.modifierInfo.xOffset = this.tinkerInfo.xOffset;
        this.modifierInfo.yOffset = this.tinkerInfo.yOffset + this.tinkerInfo.imageHeight + 4;

        super.init();

        for (ModuleScreen<?,?> module : this.modules) {
            module.topPos += 4;
        }
        if (this.defaultLayout == null) {
            this.defaultLayout = StationSlotLayoutLoader.getInstance().get(new ResourceLocation("tconstruct", "tinker_station"));
        }

        int buttonsStyle = this.maxInputs > 3 ? TinkerStationButtonsWidget.METAL_STYLE : TinkerStationButtonsWidget.WOOD_STYLE;
        List<StationSlotLayout> layouts = new ArrayList<>();
        layouts.add(this.defaultLayout);
        layouts.addAll(StationSlotLayoutLoader.getInstance().getSortedSlots().stream()
                .filter(layout -> layout.getInputSlots().size() <= this.maxInputs).toList());

        int buttonX = this.cornerX - AdvancedTinkerStationButtonsWidget.width(AdvancedTinkerStationButtonsWidget.COLUMN_COUNT) - 2;

        this.buttonsScreen = new AdvancedTinkerStationButtonsWidget(
                this,
                buttonX,
                this.cornerY,
                layouts,
                buttonsStyle
        );
        this.updateLayout();
    }

    public void updateLayout() {
        AdvancedTinkerStationContainerMenu menu = this.getMenu();
        StationSlotLayout layout = this.currentLayout;
        if (layout == null || menu == null) return;

        LayoutSlot toolLayout = layout.getSlot(0);
        updateSlot(menu.toolSlot, toolLayout);
        menu.setToolSelection(layout);

        int inputCount = menu.inputSlots.size();
        for (int i = 0; i < inputCount; i++) {
            Slot physicalSlot = menu.inputSlots.get(i);
            LayoutSlot layoutInfo = layout.getSlot(i + 1);
            updateSlot(physicalSlot, layoutInfo);
        }
        menu.patternSlot.x = 144;
        menu.patternSlot.y = 11;
    }
    private void updateSlot(Slot slot, LayoutSlot layout) {
        if (layout.isHidden()) {
            slot.x = -10000;
            slot.y = -10000;
        } else {
            slot.x = layout.getX();
            slot.y = layout.getY();
        }
    }

    @Override
    protected void renderBg(@NotNull PoseStack matrices, float partialTicks, int mouseX, int mouseY) {
        this.drawBackground(matrices, TINKER_STATION_TEXTURE);
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        for (Slot slot : getMenu().slots) {
            if (isSlotActive(slot)) {
                RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 0.28f);
                SLOT_BACKGROUND.draw(matrices, this.cornerX + slot.x - 1, this.cornerY + slot.y - 1);
                RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
                SLOT_BORDER.draw(matrices, this.cornerX + slot.x - 1, this.cornerY + slot.y - 1);
            }
        }
        super.renderBg(matrices, partialTicks, mouseX, mouseY);
    }

    private boolean isSlotActive(Slot slot) {
        if (slot.container instanceof Inventory) {
            return false;
        }
        return slot.x > 0 && slot.y > 0;
    }

    @Override
    public void render(PoseStack matrices, int mouseX, int mouseY, float partialTicks) {
        super.render(matrices, mouseX, mouseY, partialTicks);
        this.buttonsScreen.render(matrices, mouseX, mouseY, partialTicks);
        this.renderTooltip(matrices, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
        if (this.buttonsScreen.handleMouseClicked(mouseX, mouseY, mouseButton)) {
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    public void onToolSelection(StationSlotLayout layout) {
        this.currentLayout = layout;
        this.updateLayout();
        STChannel.SendToServer(new ADTinkerStationSelectionPacket(layout.getName()));
    }
}