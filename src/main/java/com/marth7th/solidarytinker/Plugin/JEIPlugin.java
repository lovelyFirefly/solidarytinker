package com.marth7th.solidarytinker.Plugin;

import com.marth7th.solidarytinker.Solidarytinker;
import com.marth7th.solidarytinker.register.SolidarytinkerItem;
import com.marth7th.solidarytinker.tools.MaterialScoreCategory;
import com.marth7th.solidarytinker.tools.MaterialScoreEnum;
import com.marth7th.solidarytinker.tools.MaterialScoreRecipe;
import com.marth7th.solidarytinker.tools.MaterialScoreWrapper;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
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

    public static RecipeType<MaterialScoreWrapper> MATERIAL_SCORE_TYPE =
            new RecipeType<>(MaterialScoreCategory.UID, MaterialScoreWrapper.class);

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new SoulgeFuelCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new MaterialScoreCategory(registration.getJeiHelpers().getGuiHelper()));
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

        List<MaterialScoreWrapper> wrappers = new ArrayList<>();
        for (MaterialScoreEnum material : MaterialScoreEnum.values()) {
            wrappers.add(new MaterialScoreWrapper(material));
        }
        registration.addRecipes(MATERIAL_SCORE_TYPE, wrappers);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(SolidarytinkerItem.soulge.get()), SOULGE_FUEL_TYPE);

        for (MaterialScoreEnum m : MaterialScoreEnum.values()) {
            ResourceLocation itemLoc = new ResourceLocation(m.getMaterialID());
            if (ForgeRegistries.ITEMS.containsKey(itemLoc)) {
                Item item = ForgeRegistries.ITEMS.getValue(itemLoc);
                if (item != null && item != Items.AIR) {
                    registration.addRecipeCatalyst(new ItemStack(item), MATERIAL_SCORE_TYPE);
                }
            }
        }
    }
}
