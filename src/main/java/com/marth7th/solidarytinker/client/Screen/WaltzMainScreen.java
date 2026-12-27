package com.marth7th.solidarytinker.client.Screen;

import com.marth7th.solidarytinker.shelf.Network.Packet.WaltzInjectMagicPacket;
import com.marth7th.solidarytinker.shelf.Network.STChannel;
import com.marth7th.solidarytinker.tools.tinkeritem.Rapier.RapierAffixes;
import com.marth7th.solidarytinker.tools.tinkeritem.Rapier.RapierInjectConsume;
import com.marth7th.solidarytinker.tools.tinkeritem.Rapier.ToolDataNBTCache;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

public class WaltzMainScreen extends Screen {
    private final ItemStack stack;
    private final CompoundTag killsTag;
    private boolean upgradeFailed;
    private Component feedbackMessage = Component.empty();
    private Component affixDetailMessage = Component.empty();
    private int feedbackTimer = 0;
    public int currentInjects = 0;
    private Button injectButton;
    private final int maxChance;

    public WaltzMainScreen(ItemStack stack, CompoundTag killsTag) {
        super(Component.translatable("text.solidarytinker.waltzmainscreen.rapier_settings"));
        this.stack = stack;
        this.killsTag = killsTag;
        var toolStack = ToolStack.from(stack);
        this.maxChance = ToolDataNBTCache.getRepairLevel(toolStack);
    }

    private Component getItemDisplayName(ResourceLocation location) {
        Item item = ForgeRegistries.ITEMS.getValue(location);
        if (item != null && item != Items.AIR) {
            return item.getDescription();
        }
        return Component.literal(location.getPath());
    }

    private Component getButtonText() {
        String baseText = Component.translatable("text.solidarytinker.waltzmainscreen.upgrades").getString() + this.currentInjects + "/" + this.maxChance + ")";
        if (this.currentInjects >= this.maxChance) {
            return Component.literal(baseText + Component.translatable("text.solidarytinker.waltzmainscreen.maxed_out").getString());
        }
        RapierInjectConsume nextTier = RapierInjectConsume.getByLevel(this.currentInjects + 1);
        if (nextTier != null) {
            Item item = ForgeRegistries.ITEMS.getValue(nextTier.getItemLocation());
            if (item != null && item != Items.AIR) {
                String itemName = item.getDescription().getString();
                return Component.literal(baseText + Component.translatable("text.solidarytinker.waltzmainscreen.cost").getString() + nextTier.getCost() + "x " + itemName + "]");
            }
        }
        return Component.literal(baseText);
    }

    public void receiveResult(ResourceLocation key, float val) {
        if (key.toString().equals("solidarytinker:failed_no_items")) {
            this.upgradeFailed = true;
            this.feedbackMessage = Component.translatable("text.solidarytinker.waltzmainscreen.upgrade_failed").withStyle(ChatFormatting.RED, ChatFormatting.BOLD);
            RapierInjectConsume nextTier = RapierInjectConsume.getByLevel(this.currentInjects + 1);

            if (nextTier != null) {
                this.affixDetailMessage = Component.translatable("text.solidarytinker.waltzmainscreen.requires")
                        .append(Component.literal(String.valueOf(nextTier.getCost())).withStyle(ChatFormatting.YELLOW))
                        .append(Component.translatable("text.solidarytinker.waltzmainscreen.unit").getString())
                        .append(getItemDisplayName(nextTier.getItemLocation()).copy().withStyle(ChatFormatting.AQUA));
            } else {
                this.affixDetailMessage = Component.translatable("text.solidarytinker.waltzmainscreen.unknown_material_cost").withStyle(ChatFormatting.GRAY);
            }

            this.feedbackTimer = 60;
            if (this.minecraft != null && this.minecraft.player != null) {
                this.minecraft.player.playSound(SoundEvents.WARDEN_ANGRY, 1.0F, 1.0F);
            }
            if (this.injectButton != null) this.injectButton.active = (this.currentInjects < maxChance);
            return;
        }
        this.currentInjects++;

        if (this.injectButton != null) {
            this.injectButton.setMessage(this.getButtonText());
            this.injectButton.active = this.currentInjects < maxChance;
        }

        RapierAffixes config = RapierAffixes.getByLocation(key);
        String displayName = config != null ? Component.translatable(config.getBack()).getString() : key.getPath();
        String formattedValue = config != null ? config.formatValue(val) : String.format("%.2f", val);

        this.upgradeFailed = false;
        this.feedbackMessage = Component.translatable("text.solidarytinker.waltzmainscreen.upgrade_successful").withStyle(style -> style.withColor(0xc1ffc6).withBold(true));
        this.affixDetailMessage = Component.literal(displayName).withStyle(style -> style.withColor(0xC5DCFF))
                .append(Component.literal(" +" + formattedValue).withStyle(style -> style.withColor(0xBBFF90)));
        this.feedbackTimer = 60;

        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.playSound(SoundEvents.PLAYER_LEVELUP, 1.0F, 2.0F);
        }
    }

    @Override
    protected void init() {
        super.init();
        int buttonWidth = 200;
        int buttonHeight = 20;
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        currentInjects = ToolStack.from(stack).getPersistentData().getInt(ToolDataNBTCache.INJECT_COUNT);
        this.injectButton = new Button(
                centerX - 100, centerY - 40, 200, 20,
                this.getButtonText(),
                (button) -> {
                    if (currentInjects < maxChance) {
                        STChannel.SendToServer(new WaltzInjectMagicPacket());
                        button.active = false;
                    }
                }
        );
        this.addRenderableWidget(this.injectButton);

        this.addRenderableWidget(new Button(
                centerX - (buttonWidth / 2), centerY - 10, buttonWidth, buttonHeight,
                Component.translatable("text.solidarytinker.waltzmainscreen.kill_history"),
                (button) -> {
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(new WaltzKillDetailsScreen(this.stack, this.killsTag, this));
                    }
                }
        ));
        this.addRenderableWidget(new Button(
                centerX - (buttonWidth / 2), centerY + 20, buttonWidth, buttonHeight,
                Component.translatable("text.solidarytinker.waltzmainscreen.close"),
                (button) -> this.onClose()
        ));
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        // 1. 绘制默认背景和控件
        this.renderBackground(poseStack);
        super.render(poseStack, mouseX, mouseY, partialTick);

        // 2. 绘制标题
        drawCenteredString(poseStack, this.font, this.title, this.width / 2, 20, 0xFFFFFF);

        // 3. 处理漂浮文字反馈
        if (feedbackTimer > 0) {
            float alpha = Math.min(1.0F, feedbackTimer / 20.0F);
            int alphaValue = (int) (alpha * 255);
            int baseColor = (alphaValue << 24) | 0xFFFFFF;

            drawCenteredString(poseStack, this.font, feedbackMessage, this.width / 2, this.height / 2 - 80, baseColor);
            drawCenteredString(poseStack, this.font, affixDetailMessage, this.width / 2, this.height / 2 - 65, baseColor);

            if (upgradeFailed) {
                RapierInjectConsume nextTier = RapierInjectConsume.getByLevel(this.currentInjects + 1);

                if (nextTier != null && this.minecraft != null) {
                    int textWidth = this.font.width(affixDetailMessage);
                    int textX = (this.width / 2) - (textWidth / 2);
                    int textY = this.height / 2 - 65;

                    if (mouseX >= textX && mouseX <= textX + textWidth &&
                            mouseY >= textY && mouseY <= textY + this.font.lineHeight) {

                        Item item = ForgeRegistries.ITEMS.getValue(nextTier.getItemLocation());
                        if (item != null && item != Items.AIR) {
                            ItemStack hoverStack = new ItemStack(item);
                            this.renderTooltip(poseStack, hoverStack, mouseX, mouseY);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(null);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.feedbackTimer > 0) {
            this.feedbackTimer--;
        }
    }
}
