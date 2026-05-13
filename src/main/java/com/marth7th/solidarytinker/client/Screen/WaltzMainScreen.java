package com.marth7th.solidarytinker.client.Screen;

import com.marth7th.solidarytinker.shelf.Network.Packet.WaltzInjectMagicPacket;
import com.marth7th.solidarytinker.shelf.Network.STChannel;
import com.marth7th.solidarytinker.util.RapierAffixes;
import com.marth7th.solidarytinker.util.ToolDataNBTCache;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

public class WaltzMainScreen extends Screen {
    private final ItemStack stack;
    private final CompoundTag killsTag;
    private Component feedbackMessage = Component.empty();
    private Component affixDetailMessage = Component.empty();
    private int feedbackTimer = 0;
    public int currentInjects=0;
    private Button injectButton;
    private final int maxChance;

    public WaltzMainScreen(ItemStack stack, CompoundTag killsTag) {
        super(Component.literal("刺剑配置界面"));
        this.stack = stack;
        this.killsTag = killsTag;
        var toolStack=ToolStack.from(stack);
        this.maxChance= ToolDataNBTCache.getRepairLevel(toolStack);
    }

    public void receiveResult(ResourceLocation key, float val) {
        if (key.toString().equals("solidarytinker:failed_no_items")) {
            this.feedbackMessage = Component.literal("强化失败!").withStyle(ChatFormatting.RED, ChatFormatting.BOLD);
            this.affixDetailMessage = Component.literal("需要 64个 经验颗粒").withStyle(ChatFormatting.GRAY);
            this.feedbackTimer = 60;

            if (this.minecraft != null && this.minecraft.player != null) {
                this.minecraft.player.playSound(SoundEvents.WARDEN_ANGRY, 1.0F, 1.0F);
            }
            if (this.injectButton != null) this.injectButton.active = (this.currentInjects < maxChance);
            return;
        }
        this.currentInjects++;
        if (this.injectButton != null) {
            this.injectButton.setMessage(Component.literal("强化次数 (" + currentInjects + "/" + maxChance + ")"));
            this.injectButton.active = this.currentInjects < maxChance;
        }

        RapierAffixes config = RapierAffixes.getByLocation(key);
        String displayName = config != null ? config.getBack() : key.getPath();
        String formattedValue = config != null ? config.formatValue(val) : String.format("%.2f", val);

        this.feedbackMessage = Component.literal(" 强化成功 !")
                .withStyle(style -> style.withColor(0xc1ffc6).withBold(true));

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
                Component.literal("强化次数 (" + currentInjects + "/"+maxChance+")"),
                (button) -> {
                    if (currentInjects < maxChance) {
                        STChannel.SendToServer(new WaltzInjectMagicPacket());
                        button.active = false;
                    }
                }
        );
        this.addRenderableWidget(this.injectButton);

        this.addRenderableWidget(new Button(
                centerX - (buttonWidth / 2),
                centerY - 10,
                buttonWidth,
                buttonHeight,
                Component.literal("查看击杀记录"),
                (button) -> {
                    if (this.minecraft != null) {
                        this.minecraft.setScreen(new WaltzKillDetailsScreen(this.stack, this.killsTag, this));
                    }
                }
        ));
        this.addRenderableWidget(new Button(
                centerX - (buttonWidth / 2),
                centerY + 20,
                buttonWidth,
                buttonHeight,
                Component.literal("关闭"),
                (button) -> this.onClose()
        ));
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        super.render(poseStack, mouseX, mouseY, partialTick);

        drawCenteredString(poseStack, this.font, this.title, this.width / 2, 20, 0xFFFFFF);

        if (feedbackTimer > 0) {
            float alpha = Math.min(1.0F, feedbackTimer / 20.0F);
            int alphaValue = (int) (alpha * 255);

            int baseColor = (alphaValue << 24) | 0xFFFFFF;

            drawCenteredString(poseStack, this.font, feedbackMessage, this.width / 2, this.height / 2 - 80, baseColor);

            drawCenteredString(poseStack, this.font, affixDetailMessage, this.width / 2, this.height / 2 - 65, baseColor);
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
