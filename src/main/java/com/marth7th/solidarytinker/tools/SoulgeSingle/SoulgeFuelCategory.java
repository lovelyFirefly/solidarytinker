package com.marth7th.solidarytinker.tools.SoulgeSingle;

import com.marth7th.solidarytinker.Plugin.JEIPlugin;
import com.marth7th.solidarytinker.register.SolidarytinkerItem;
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
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class SoulgeFuelCategory implements IRecipeCategory<SoulgeFuelRecipe> {
    public static final ResourceLocation UID = new ResourceLocation(Solidarytinker.MOD_ID, "soulge_fuel");
    private final IDrawable background;
    private final IDrawable icon;
    private final String localizedName;

    public SoulgeFuelCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(120, 25);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(SolidarytinkerItem.soulge.get()));
        this.localizedName = Component.translatable("jei.solidarytinker.soulge_fuel").getString();
    }

    @Override
    public RecipeType<SoulgeFuelRecipe> getRecipeType() {
        return JEIPlugin.SOULGE_FUEL_TYPE;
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
    public void setRecipe(IRecipeLayoutBuilder iRecipeLayoutBuilder, SoulgeFuelRecipe soulgeFuelRecipe, IFocusGroup iFocusGroup) {
        iRecipeLayoutBuilder.addSlot(RecipeIngredientRole.INPUT, 5, 4)
                .setFluidRenderer(1000, false, 16, 16)
                .addFluidStack(soulgeFuelRecipe.fluid(), 1000);
    }

    @Override
    public void draw(SoulgeFuelRecipe recipe, IRecipeSlotsView recipeSlotsView, PoseStack stack, double mouseX, double mouseY) {
        Minecraft minecraft = Minecraft.getInstance();
        int color = 0xFFad8e6e;
        if (recipe.scale() >= 3.0f) color = 0xFF3be1fa;
        else if (recipe.scale() >= 2.0f) color = 0xFFe16c18;
        String text = Component.translatable("text.solidarytinker.soulgefuelcategory.burn_multiplier_x").getString() + recipe.scale();
        minecraft.font.draw(stack, text, 30, 8, color);
    }
}
