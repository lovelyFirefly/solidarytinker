package com.marth7th.solidarytinker.client.Hud;

import com.marth7th.solidarytinker.shelf.energy.Cache.BlockAmountData;
import com.marth7th.solidarytinker.shelf.energy.Cache.ClientEnergyData;
import com.marth7th.solidarytinker.Solidarytinker;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
public class HoshinoNumberBlockOverlay {
    public static final ResourceLocation GEM_ICONS = new ResourceLocation(Solidarytinker.MOD_ID, "textures/hud/gem_icon_full.png");

    private static final float[][] COLOR_LEVELS = new float[][] {
            {0.431F, 0.803F, 1.00F, 1.0F},
            {1.00F, 0.65F, 0.22F, 1.0F},
            {1.00F, 1.00F, 0.00F, 1.0F},
            {1.00F, 0.66F, 1.00F, 1.0F},
            {0.00F, 0.00F, 1.00F, 1.0F},
            {0.50F, 0.00F, 1.00F, 1.0F}
    };

    public static final IGuiOverlay GemHealthHud = ((gui, poseStack, partialTick, screenWidth, screenHeight) -> {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.player.isCreative()) {
            return;
        }
        Font font = minecraft.font;

        int currentTotalAmount = BlockAmountData.getPlayerBlockNumber();
        if (currentTotalAmount == 0) return;

        int x = screenWidth / 2 - 91;
        int y = screenHeight - gui.leftHeight + 2;
        if (ClientEnergyData.getPlayerEnergyLevel() > 0) {
            y -= 10;
        }

        gui.leftHeight += 10;
        String levelString = String.valueOf(currentTotalAmount);
        int textX = x - font.width(levelString) - 2;
        int textY = y + 4 - (font.lineHeight / 2);
        poseStack.pushPose();
        poseStack.translate(textX, textY, 0);
        font.drawShadow(poseStack, levelString, 0, 0, 0xDFAAFF);
        poseStack.popPose();

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, GEM_ICONS);

        int currentLevel = currentTotalAmount / 20;
        int healthInTopLevel = currentTotalAmount % 20;

        if (healthInTopLevel == 0 && currentTotalAmount > 0) {
            currentLevel -= 1;
            healthInTopLevel = 20;
        }
        if (currentLevel > 0) {
            int bgColorIndex = Math.min(currentLevel - 1, COLOR_LEVELS.length - 1);
            float[] bgColor = COLOR_LEVELS[bgColorIndex];
            RenderSystem.setShaderColor(bgColor[0], bgColor[1], bgColor[2], bgColor[3]);

            for (int i = 0; i < 10; i++) {
                int iconX = x + (i * 8);
                GuiComponent.blit(poseStack, iconX, y, 0, 0, 4, 8, 8, 8);
                GuiComponent.blit(poseStack, iconX + 4, y, 4, 0, 4, 8, 8, 8);
            }
        }
        int topColorIndex = Math.min(currentLevel, COLOR_LEVELS.length - 1);
        float[] topColor = COLOR_LEVELS[topColorIndex];
        RenderSystem.setShaderColor(topColor[0], topColor[1], topColor[2], topColor[3]);

        for (int i = 0; i < 10; i++) {
            int iconX = x + (i * 8);
            int requiredHealthLeft = i * 2;
            int requiredHealthRight = i * 2 + 1;

            if (healthInTopLevel > requiredHealthLeft) {
                GuiComponent.blit(poseStack, iconX, y, 0, 0, 4, 8, 8, 8);
            }
            if (healthInTopLevel > requiredHealthRight) {
                GuiComponent.blit(poseStack, iconX + 4, y, 4, 0, 4, 8, 8, 8);
            }
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    });
}
