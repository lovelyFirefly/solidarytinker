package com.marth7th.solidarytinker.tools;

import com.marth7th.solidarytinker.Plugin.JEIPlugin;
import com.marth7th.solidarytinker.Solidarytinker;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Matrix4f;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.opengl.AMDVertexShaderTessellator;
import slimeknights.tconstruct.library.utils.Util;

import java.util.List;

public class MaterialScoreCategory implements IRecipeCategory<MaterialScoreWrapper> {
    public static final ResourceLocation UID = new ResourceLocation(Solidarytinker.MOD_ID, "material_score");
    private final IDrawable background;
    private final IDrawable icon;
    private final Component localizedName;

    public MaterialScoreCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(172, 150);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(Items.NETHERITE_INGOT));
        this.localizedName = Component.translatable("jei.solidarytinker.material_score");
    }

    @Override
    public RecipeType<MaterialScoreWrapper> getRecipeType() {
        return JEIPlugin.MATERIAL_SCORE_TYPE;
    }

    @Override
    public Component getTitle() {
        return localizedName;
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MaterialScoreWrapper wrapper, IFocusGroup focusGroup) {
        List<ItemStack> inputs = wrapper.getInputs();
        if (!inputs.isEmpty()) {
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 6, 6).addItemStacks(inputs);
            builder.addInvisibleIngredients(RecipeIngredientRole.INPUT).addItemStacks(inputs);
        }
    }

    @Override
    public void draw(MaterialScoreWrapper wrapper, IRecipeSlotsView recipeSlotsView, PoseStack stack, double mouseX, double mouseY) {
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        MaterialScoreEnum m = wrapper.getMaterial();

        font.draw(stack, Component.translatable(Util.makeTranslationKey("material", new ResourceLocation(wrapper.getMaterial().getMaterialID()))), 28, 8, 0xFF55faa0);
        font.draw(stack, "综合评分: " + m.getComprehensiveScore(), 105, 8, 0xa7a7fa);
        GuiComponent.fill(stack, 6, 22, 166, 23, 0xFF444444);

        int centerX = 86;
        int centerY = 88;
        int radius = 48;

        String[] labels = { "免伤", "护盾", "生命恢复", "格挡", "功能性", "免死", "闪避", "穿刺抗性", "造价", "生命增加" };
        int[] values = {
                m.getDamageReductionScore(),
                m.getShieldScore(),
                m.getHealthRegenScore(),
                m.getBlockScore(),
                m.getFunctionalityScore(),
                m.getDeathPreventionScore(),
                m.getMissScore(),
                m.getPiercingResistanceScore(),
                m.getPriceScore(),
                m.getHealthIncreaseScore()
        };

        int maxVal = 100;
        int count = labels.length;

        for (int level = 1; level <= 3; level++) {
            float rFactor = level / 3.0f;
            drawRadarPolygon(stack, centerX, centerY, radius * rFactor, count, 0xFF333333);
        }

        for (int i = 0; i < count; i++) {
            double angle = -Math.PI / 2 + i * (2 * Math.PI / count);
            int x2 = (int) (centerX + radius * Math.cos(angle));
            int y2 = (int) (centerY + radius * Math.sin(angle));
            drawLine(stack, centerX, centerY, x2, y2, 0xFF2B2B2B);

            double labelRadius = radius + 12;
            int lx = (int) (centerX + labelRadius * Math.cos(angle));
            int ly = (int) (centerY + labelRadius * Math.sin(angle));

            String label = labels[i];
            int strWidth = font.width(label);
            font.draw(stack, label, lx - strWidth / 2f, ly - 4, 0xFF37a296);
        }

        drawFilledPolygon(stack, centerX, centerY, radius, values, maxVal, count, 0x3355FFFF);
        drawDataPolygonAndPoints(stack, centerX, centerY, radius, values, maxVal, count, 0xFF55FFFF);
    }

    private void drawLine(PoseStack stack, int x1, int y1, int x2, int y2, int color) {
        Matrix4f matrix = stack.last().pose();
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        float a = (float) (color >> 24 & 255) / 255.0F;
        float r = (float) (color >> 16 & 255) / 255.0F;
        float g = (float) (color >> 8 & 255) / 255.0F;
        float b = (float) (color & 255) / 255.0F;

        bufferBuilder.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
        bufferBuilder.vertex(matrix, x1, y1, 0).color(r, g, b, a).endVertex();
        bufferBuilder.vertex(matrix, x2, y2, 0).color(r, g, b, a).endVertex();
        Tesselator.getInstance().end();

        RenderSystem.disableBlend();
    }

    private void drawRadarPolygon(PoseStack stack, int cx, int cy, float r, int count, int color) {
        for (int i = 0; i < count; i++) {
            double angle1 = -Math.PI / 2 + i * (2 * Math.PI / count);
            double angle2 = -Math.PI / 2 + (i + 1) * (2 * Math.PI / count);
            int x1 = (int) (cx + r * Math.cos(angle1));
            int y1 = (int) (cy + r * Math.sin(angle1));
            int x2 = (int) (cx + r * Math.cos(angle2));
            int y2 = (int) (cy + r * Math.sin(angle2));
            drawLine(stack, x1, y1, x2, y2, color);
        }
    }


    private void drawFilledPolygon(PoseStack stack, int cx, int cy, int radius, int[] values, int maxVal, int count, int color) {
        Matrix4f matrix = stack.last().pose();
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        float a = (float) (color >> 24 & 255) / 255.0F;
        float r = (float) (color >> 16 & 255) / 255.0F;
        float g = (float) (color >> 8 & 255) / 255.0F;
        float b = (float) (color & 255) / 255.0F;

        bufferBuilder.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
        bufferBuilder.vertex(matrix, cx, cy, 0).color(r, g, b, a).endVertex();

        int[] px = new int[count];
        int[] py = new int[count];
        for (int i = 0; i < count; i++) {
            double angle = -Math.PI / 2 + i * (2 * Math.PI / count);

            float rawRatio = (float) values[i] / maxVal;
            float ratio = Math.min(1.0f, Math.max(0.08f, rawRatio));

            px[i] = (int) (cx + radius * ratio * Math.cos(angle));
            py[i] = (int) (cy + radius * ratio * Math.sin(angle));
            bufferBuilder.vertex(matrix, px[i], py[i], 0).color(r, g, b, a).endVertex();
        }
        double angle0 = -Math.PI / 2;
        float rawRatio0 = (float) values[0] / maxVal;
        float ratio0 = Math.min(1.0f, Math.max(0.08f, rawRatio0));
        bufferBuilder.vertex(matrix, (int)(cx + radius * ratio0 * Math.cos(angle0)), (int)(cy + radius * ratio0 * Math.sin(angle0)), 0).color(r, g, b, a).endVertex();

        Tesselator.getInstance().end();
        RenderSystem.disableBlend();
    }


    private void drawDataPolygonAndPoints(PoseStack stack, int cx, int cy, int radius, int[] values, int maxVal, int count, int borderColor) {
        int[] px = new int[count];
        int[] py = new int[count];

        for (int i = 0; i < count; i++) {
            double angle = -Math.PI / 2 + i * (2 * Math.PI / count);
            float rawRatio = (float) values[i] / maxVal;
            float ratio = Math.min(1.0f, Math.max(0.08f, rawRatio));

            px[i] = (int) (cx + radius * ratio * Math.cos(angle));
            py[i] = (int) (cy + radius * ratio * Math.sin(angle));
        }

        for (int i = 0; i < count; i++) {
            int next = (i + 1) % count;
            drawLine(stack, px[i], py[i], px[next], py[next], borderColor);
            if (values[i] > 0) {
                GuiComponent.fill(stack, px[i] - 1, py[i] - 1, px[i] + 1, py[i] + 1, 0xFFFFFFFF);
            }
        }
    }
}