package com.marth7th.solidarytinker.tools;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import slimeknights.mantle.recipe.helper.RecipeHelper;
import slimeknights.tconstruct.library.materials.IMaterialRegistry;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.IMaterial;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.recipe.TinkerRecipeTypes;
import slimeknights.tconstruct.library.recipe.casting.material.MaterialCastingLookup;
import slimeknights.tconstruct.library.recipe.material.MaterialRecipe;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class MaterialScoreWrapper {
    private final MaterialScoreEnum materialScoreEnum;
    private final IMaterial material;
    private static final IMaterialRegistry REGISTRY = MaterialRegistry.getInstance();

    public MaterialScoreWrapper(MaterialScoreEnum materialScoreEnum) {
        this.materialScoreEnum = materialScoreEnum;
        this.material = REGISTRY.getMaterial(new MaterialId(materialScoreEnum.getMaterialID()));
    }

    public MaterialScoreEnum getMaterial() {
        return materialScoreEnum;
    }

    public List<ItemStack> getInputs() {
        if (material == null) {
            return Collections.emptyList();
        }
        Level world = Minecraft.getInstance().level;
        if (world == null) {
            return Collections.emptyList();
        } else {
            MaterialVariantId variantId = MaterialVariantId.parse(this.material.getIdentifier().toString());
            List<ItemStack> repairStacks = RecipeHelper.getUIRecipes(
                    world.getRecipeManager(),
                    TinkerRecipeTypes.MATERIAL.get(),
                    MaterialRecipe.class,
                    (recipe) -> variantId.matchesVariant(recipe.getMaterial())
            ).stream().flatMap((recipe) -> Arrays.stream(recipe.getIngredient().getItems())).toList();
            return repairStacks;
        }
    }

    public FluidStack getFluidStack() {
        if (material == null) {
            return FluidStack.EMPTY;
        }
        return MaterialCastingLookup.getCastingFluids(this.material.getIdentifier())
                .stream()
                .flatMap((recipe) -> recipe.getFluids().stream())
                .findFirst()
                .orElse(FluidStack.EMPTY);
    }
}
