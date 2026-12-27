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
    /** 由魂戈身上的词条决定的模式解锁状态 */
    private final boolean hasSingle;
    private final boolean hasSmog;
    private final boolean hasTorrent;

    public SoulgeSettingScreen(IToolStackView tool) {
        super(Component.translatable("text.solidarytinker.soulgesettingscreen.soul_glaive_settings"));
        this.tool = tool;
        this.hasSingle = tool != null && SoulgeHelper.hasSingleModeUnlock(tool);
        this.hasSmog = tool != null && SoulgeHelper.hasSmogUnlock(tool);
        this.hasTorrent = tool != null && SoulgeHelper.hasTorrentUnlock(tool);
        this.mode = SoulgeHelper.getMode(tool);
        this.isSmogMode = SoulgeHelper.isSmogMode(tool);
        this.extraBurnScale = SoulgeHelper.getExtraBurnScale(tool);
        // 当前保存的模式如果没有对应词条，回退到始终可用的多头模式并同步给服务端
        if (!this.isModeAvailable(this.mode)) {
            this.mode = SoulGe.MODE_MULTIPLE;
            sendConfigToServer();
        }
    }

    private boolean isModeAvailable(int mode) {
        return switch (mode) {
            case SoulGe.MODE_SINGLE -> this.hasSingle;
            case SoulGe.MODE_TORRENT -> this.hasTorrent;
            default -> true;
        };
    }

    private int availableModeCount() {
        int count = 1;
        if (this.hasSingle) count++;
        if (this.hasTorrent) count++;
        return count;
    }

    private Component getButtonText() {
        MutableComponent component = Component.translatable("text.solidarytinker.soulgesettingscreen.mode");
        return switch (this.mode) {
            case SoulGe.MODE_SINGLE -> component.append(Component.translatable("text.solidarytinker.soulgesettingscreen.single").withStyle(style -> style.withColor(0xff8c40)));
            case SoulGe.MODE_TORRENT -> component.append(Component.translatable("text.solidarytinker.soulgesettingscreen.torrent").withStyle(style -> style.withColor(0x35c6ff)));
            default -> component.append(Component.translatable("text.solidarytinker.soulgesettingscreen.multi").withStyle(style -> style.withColor(0x7398ff)));
        };
    }

    /**
     * 只在已解锁的模式之间循环
     */
    private void cycleMode() {
        int next = this.mode;
        for (int i = 0; i < 3; i++) {
            next = (next + 1) % 3;
            if (this.isModeAvailable(next)) {
                this.mode = next;
                return;
            }
        }
    }

    private Component getSmogButtonText() {
        MutableComponent component = Component.translatable("text.solidarytinker.soulgesettingscreen.black_mist_charging");
        if (this.isSmogMode) {
            return component.append(Component.translatable("text.solidarytinker.soulgesettingscreen.on").withStyle(style -> style.withColor(0x34bc9a)));
        } else {
            return component.append(Component.translatable("text.solidarytinker.soulgesettingscreen.off").withStyle(style -> style.withColor(0xbcac83)));
        }
    }
    private Component getSliderText() {
        return Component.translatable("text.solidarytinker.soulgesettingscreen.burn_multiplier", Math.max(this.extraBurnScale, 1)).withStyle(style -> style.withColor(0xffaaff));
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
        boolean showModeButton = this.availableModeCount() > 1;

        int totalWidgets = 1; // 关闭按钮
        if (showModeButton) totalWidgets++;
        if (this.hasSmog) totalWidgets++;
        if (hasSlider) totalWidgets++;

        int step = 40;
        int yOffset = -((totalWidgets - 1) * step) / 2;

        if (showModeButton) {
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
        }

        if (this.hasSmog) {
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
