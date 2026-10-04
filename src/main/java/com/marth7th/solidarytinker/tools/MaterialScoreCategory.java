package com.marth7th.solidarytinker.tools;

import com.marth7th.solidarytinker.Plugin.JEIPlugin;
import com.marth7th.solidarytinker.Solidarytinker;
import com.mojang.blaze3d.vertex.PoseStack;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public class MaterialScoreCategory implements IRecipeCategory<MaterialScoreWrapper> {
    public static final ResourceLocation UID = new ResourceLocation(Solidarytinker.MOD_ID, "material_score");
    private final IDrawable background;
    private final IDrawable icon;
    private final String localizedName;

    public MaterialScoreCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(160, 92);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(Items.NETHERITE_INGOT));
        this.localizedName = Component.translatable("jei.solidarytinker.material_score").getString();
    }

    @Override
    public RecipeType<MaterialScoreWrapper> getRecipeType() {
        return JEIPlugin.MATERIAL_SCORE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.literal(localizedName);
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
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 7, 5).addItemStacks(inputs);
            builder.addInvisibleIngredients(RecipeIngredientRole.INPUT).addItemStacks(inputs);
        }
    }

    @Override
    public void draw(MaterialScoreWrapper wrapper, IRecipeSlotsView recipeSlotsView, PoseStack stack, double mouseX, double mouseY) {
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        MaterialScoreEnum m = wrapper.getMaterial();

        font.draw(stack, "§l" + m.getMaterialID(), 28, 6, 0xFF3be1fa);
        font.draw(stack, "评分: §e" + m.getComprehensiveScore(), 118, 6, 0xFFFFFFFF);

        GuiComponent.fill(stack, 6, 18, 154, 19, 0xFF333333);

        int startY = 22;
        int rowHeight = 13;

        drawStatRow(stack, font, "免伤", m.getDamageReductionScore(), 6, startY, 0xFF55FF55);
        drawStatRow(stack, font, "护盾", m.getShieldScore(), 6, startY + rowHeight, 0xFF55FFFF);
        drawStatRow(stack, font, "生命恢复", m.getHealthRegenScore(), 6, startY + rowHeight * 2, 0xFFFF5555);
        drawStatRow(stack, font, "格挡", m.getBlockScore(), 6, startY + rowHeight * 3, 0xFFFFAA00);
        drawStatRow(stack, font, "功能性", m.getFunctionalityScore(), 6, startY + rowHeight * 4, 0xFFAAAAAA);
        drawStatRow(stack, font, "免死分", m.getDeathPreventionScore(), 6, startY + rowHeight * 5, 0xFFFF55FF);

        int rightX = 84;
        drawStatRow(stack, font, "闪避", m.getMissScore(), rightX, startY, 0xFF55FFFF);
        drawStatRow(stack, font, "穿刺抗", m.getPiercingResistanceScore(), rightX, startY + rowHeight, 0xFFFFAA55);
        drawStatRow(stack, font, "造价", m.getPriceScore(), rightX, startY + rowHeight * 2, 0xFFFF5555);
        drawStatRow(stack, font, "生命增加", m.getHealthIncreaseScore(), rightX, startY + rowHeight * 3, 0xFF55FF55);
    }

    private void drawStatRow(PoseStack stack, Font font, String label, int value, int x, int y, int valColor) {
        font.draw(stack, label + ":", x, y, 0xFFBBBBBB);
        String valStr = String.valueOf(value);
        int valWidth = font.width(valStr);
        font.draw(stack, valStr, x + 72 - valWidth, y, valColor);
    }
}