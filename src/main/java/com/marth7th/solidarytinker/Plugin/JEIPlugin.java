package com.marth7th.solidarytinker.Plugin;

import com.marth7th.solidarytinker.Solidarytinker;
import com.marth7th.solidarytinker.register.SolidarytinkerItem;
import com.marth7th.solidarytinker.tools.SoulgeSingle.SoulgeFuelCategory;
import com.marth7th.solidarytinker.tools.SoulgeSingle.SoulgeFuelRecipe;
import com.marth7th.solidarytinker.tools.tinkeritem.Soulge.SoulgeFuel;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@JeiPlugin
public class JEIPlugin implements IModPlugin {

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return new ResourceLocation(Solidarytinker.MOD_ID, "jei");
    }

    public static RecipeType<SoulgeFuelRecipe> SOULGE_FUEL_TYPE =
            new RecipeType<>(SoulgeFuelCategory.UID, SoulgeFuelRecipe.class);


    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new SoulgeFuelCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        List<SoulgeFuelRecipe> fuels = new ArrayList<>();
        for (SoulgeFuel fuel : SoulgeFuel.values()) {
            if (fuel.getFluid() != null) {
                fuels.add(new SoulgeFuelRecipe(fuel.getFluid(), fuel.getScale()));
            }
        }
        registration.addRecipes(SOULGE_FUEL_TYPE, fuels);

    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(SolidarytinkerItem.soulge.get()), SOULGE_FUEL_TYPE);
    }
}
