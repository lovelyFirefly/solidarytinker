package com.marth7th.solidarytinker.client.Screen;

import com.marth7th.solidarytinker.register.SolidarytinkerModifiers;
import com.marth7th.solidarytinker.shelf.Network.Packet.SoulgeConfigPacket;
import com.marth7th.solidarytinker.shelf.Network.STChannel;
import com.marth7th.solidarytinker.tools.tinkeritem.Soulge.SoulGe;
import com.marth7th.solidarytinker.tools.tinkeritem.Soulge.SoulgeHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

@OnlyIn(Dist.CLIENT)
public class SoulgeSettingScreen extends Screen {
    private int mode;
    private boolean isSmogMode;
    private int extraBurnScale;
    private final IToolStackView tool;

    public SoulgeSettingScreen(IToolStackView tool) {
        super(Component.literal("魂戈配置界面"));
        this.tool = tool;
        this.mode = SoulgeHelper.getMode(tool);
        this.isSmogMode = SoulgeHelper.isSmogMode(tool);
        this.extraBurnScale = SoulgeHelper.getExtraBurnScale(tool);
    }

    private Component getButtonText() {
        MutableComponent component = Component.literal("当前模式: ");
        return switch (this.mode) {
            case SoulGe.MODE_SINGLE -> component.append(Component.literal(" 单头 ").withStyle(style -> style.withColor(0xff8c40)));
            case SoulGe.MODE_TORRENT -> component.append(Component.literal(" 奔流 ").withStyle(style -> style.withColor(0x35c6ff)));
            default -> component.append(Component.literal(" 多头 ").withStyle(style -> style.withColor(0x7398ff)));
        };
    }

    private void cycleMode() {
        this.mode = (this.mode + 1) % 3;
    }

    private Component getSmogButtonText() {
        MutableComponent component = Component.literal("黑雾蓄能模式: ");
        if (this.isSmogMode) {
            return component.append(Component.literal(" 开启 ").withStyle(style -> style.withColor(0x34bc9a)));
        } else {
            return component.append(Component.literal(" 关闭 ").withStyle(style -> style.withColor(0xbcac83)));
        }
    }
    private Component getSliderText() {
        return Component.literal("当前燃烧倍率: " + Math.max(this.extraBurnScale, 1)).withStyle(style -> style.withColor(0xffaaff));
    }

    @Override
    protected void init() {
        super.init();
        if (tool == null) return;
        int buttonWidth = 200;
        int buttonHeight = 20;
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        boolean hasSlider = tool.getModifierLevel(SolidarytinkerModifiers.OVERLOAD_BURN_STATIC_MODIFIER.getId()) > 0;
        boolean hasSmog = tool.getModifierLevel(SolidarytinkerModifiers.LIFE_FORM_COLLAPSE_RAY_STATIC_MODIFIER.getId()) > 0;

        int totalWidgets = 2;
        if (hasSmog) totalWidgets++;
        if (hasSlider) totalWidgets++;

        int step = 40;
        int yOffset = -((totalWidgets - 1) * step) / 2;

        this.addRenderableWidget(new Button(
                centerX - (buttonWidth / 2),
                centerY + yOffset,
                buttonWidth,
                buttonHeight,
                this.getButtonText(),
                (button) -> {
                    this.cycleMode();
                    button.setMessage(this.getButtonText());
                    sendConfigToServer();
                }
        ));
        yOffset += step;

        if (hasSmog) {
            this.addRenderableWidget(new Button(
                    centerX - (buttonWidth / 2),
                    centerY + yOffset,
                    buttonWidth,
                    buttonHeight,
                    this.getSmogButtonText(),
                    (button) -> {
                        this.isSmogMode = !this.isSmogMode;
                        button.setMessage(this.getSmogButtonText());
                        sendConfigToServer();
                    }
            ));
            yOffset += step;
        }

        if (hasSlider) {
            this.addRenderableWidget(new AbstractSliderButton(
                    centerX - (buttonWidth / 2),
                    centerY + yOffset,
                    buttonWidth,
                    buttonHeight,
                    getSliderText(),
                    (double) (this.extraBurnScale - 1) / 24.0
            ){
                @Override
                protected void applyValue() {
                    SoulgeSettingScreen.this.extraBurnScale = 1 + (int) Math.round(this.value * 24.0);
                    sendConfigToServer();
                }
                @Override
                protected void updateMessage() {
                    this.setMessage(getSliderText());
                }
            });
            yOffset += step;
        }

        this.addRenderableWidget(new Button(
                centerX - (buttonWidth / 2),
                centerY + yOffset,
                buttonWidth,
                buttonHeight,
                Component.translatable("tooltip.soulge.configscreen.close"),
                (button) -> this.onClose()
        ));
    }
    @Override
    public void render(PoseStack pPoseStack, int pMouseX, int pMouseY, float pPartialTick) {
        this.renderBackground(pPoseStack);
        super.render(pPoseStack, pMouseX, pMouseY, pPartialTick);
        drawCenteredString(pPoseStack, this.font, this.title, this.width / 2, 15, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(null);
    }

    private void sendConfigToServer() {
        int clampedBurnScale = Mth.clamp(this.extraBurnScale, 1, 25);
        STChannel.SendToServer(new SoulgeConfigPacket(this.mode, isSmogMode, clampedBurnScale));
    }
}
