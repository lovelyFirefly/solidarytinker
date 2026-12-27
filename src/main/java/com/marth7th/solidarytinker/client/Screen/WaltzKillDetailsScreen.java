package com.marth7th.solidarytinker.client.Screen;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class WaltzKillDetailsScreen extends Screen {
    private final ItemStack stack;
    private final CompoundTag killsTag;
    private KillList killList;
    private final Screen lastScreen;

    public WaltzKillDetailsScreen(ItemStack stack, CompoundTag killsTag, Screen lastScreen) {
        super(Component.translatable("text.solidarytinker.waltzkilldetailsscreen.rapier_kill_details"));
        this.stack = stack;
        this.killsTag = killsTag;
        this.lastScreen = lastScreen;
    }

    @Override
    protected void init() {
        this.killList = new KillList(this.minecraft, this.width, this.height, 40, this.height - 40, 20);
        this.addWidget(this.killList);
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        this.killList.render(poseStack, mouseX, mouseY, partialTick);
        drawCenteredString(poseStack, this.font, this.title, this.width / 2, 15, 0xFFAA00);
        super.render(poseStack, mouseX, mouseY, partialTick);
    }
    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(null);
        }
    }

    @OnlyIn(Dist.CLIENT)
    class KillList extends ObjectSelectionList<KillList.Entry> {
        public KillList(Minecraft mc, int width, int height, int top, int bottom, int itemHeight) {
            super(mc, width, height, top, bottom, itemHeight);

            List<KillEntryData> dataList = new ArrayList<>();
            for (String key : killsTag.getAllKeys()) {
                dataList.add(new KillEntryData(key, killsTag.getInt(key)));
            }
            dataList.sort(Comparator.comparingInt(KillEntryData::count).reversed());
            for (KillEntryData data : dataList) {
                this.addEntry(new Entry(data));
            }
        }

        @Override
        protected int getScrollbarPosition() {
            return this.width / 2 + 125;
        }

        @Override
        public int getRowWidth() {
            return 180;
        }

        @OnlyIn(Dist.CLIENT)
        class Entry extends ObjectSelectionList.Entry<Entry> {
            private final KillEntryData data;

            public Entry(KillEntryData data) {
                this.data = data;
            }

            @Override
            public void render(PoseStack poseStack, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean isMouseOver, float partialTick) {
                String nameKey = "entity." + data.name.replace(":", ".");
                Component nameComp = Component.translatable(nameKey);
                String nameText = nameComp.getString();
                if (nameText.equals(nameKey)) nameText = data.name;
                font.draw(poseStack, nameText, left + 2, top + 5, 0xFFFFFF);
                String countText = String.valueOf(data.count);
                int countWidth = font.width(countText);
                font.draw(poseStack, countText, left + width - countWidth - 10, top + 5, 0x55FF55);
                int lineStart = left + font.width(nameText) + 5;
                int lineEnd = left + width - countWidth - 15;
                if (lineEnd > lineStart) {
                    String dots = ".".repeat((lineEnd - lineStart) / font.width("."));
                    font.draw(poseStack, dots, lineStart, top + 5, 0x333333);
                }
            }

            @Override
            public Component getNarration() {
                return Component.literal(data.name);
            }
        }
    }

    private record KillEntryData(String name, int count) {}
}
