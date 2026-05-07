package com.marth7th.solidarytinker.entity;

import lombok.Setter;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import slimeknights.mantle.recipe.container.ISingleStackContainer;
import slimeknights.tconstruct.library.recipe.TinkerRecipeTypes;
import slimeknights.tconstruct.library.recipe.material.MaterialRecipe;
import slimeknights.tconstruct.library.recipe.tinkerstation.IMutableTinkerStationContainer;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import javax.annotation.Nullable;
import java.util.Optional;

public class AdvancedTinkerStationContainerWrapper implements IMutableTinkerStationContainer {
    private final AdvancedTinkerStationBlockEntity station;
    private MaterialRecipe[] materials;
    private boolean[] searchedMaterial;

    @Nullable
    private ToolStack tool;
    private MaterialRecipe lastMaterialRecipe;
    @Nullable @Setter
    private Player player;

    public AdvancedTinkerStationContainerWrapper(AdvancedTinkerStationBlockEntity station) {
        this.station = station;
        int count = station.getInputCount();
        this.materials = new MaterialRecipe[count];
        this.searchedMaterial = new boolean[count];
    }


    public void refreshInput(int slot) {
        if (slot == AdvancedTinkerStationBlockEntity.TINKER_SLOT) {
            tool = null;
        } else {
            int materialIndex = slot - AdvancedTinkerStationBlockEntity.INPUT_SLOT_START;
            if (materialIndex >= 0 && materialIndex < materials.length) {
                this.materials[materialIndex] = null;
                this.searchedMaterial[materialIndex] = false;
            }
        }
    }

    public void resize() {
        int count = station.getInputCount();
        if (count != materials.length) {
            this.materials = new MaterialRecipe[count];
            this.searchedMaterial = new boolean[count];
        }
    }

    @Override
    public @NotNull ItemStack getTinkerableStack() {
        return this.station.getItem(AdvancedTinkerStationBlockEntity.TINKER_SLOT);
    }

    @Override
    public @NotNull ToolStack getTinkerable() {
        if (tool == null) {
            tool = ToolStack.from(getTinkerableStack());
        }
        return tool;
    }

    @Override
    public @NotNull ItemStack getInput(int index) {
        if (index < 0 || index >= station.getInputCount()) {
            return ItemStack.EMPTY;
        }
        return this.station.getItem(index + AdvancedTinkerStationBlockEntity.INPUT_SLOT_START);
    }

    @Override
    public int getInputCount() {
        return station.getInputCount();
    }

    @Nullable
    @Override
    public MaterialRecipe getInputMaterial(int index) {
        if (index < 0 || index >= station.getInputCount()) {
            return null;
        }
        if (!searchedMaterial[index]) {
            materials[index] = findMaterialRecipe(getInput(index));
            searchedMaterial[index] = true;
        }
        return materials[index];
    }

    @Nullable
    private MaterialRecipe findMaterialRecipe(ItemStack stack) {
        Level world = station.getLevel();
        if (world == null || stack.isEmpty()) return null;

        ISingleStackContainer inv = () -> stack;
        if (lastMaterialRecipe != null && lastMaterialRecipe.matches(inv, world)) {
            return lastMaterialRecipe;
        }
        Optional<MaterialRecipe> newRecipe = world.getRecipeManager().getRecipeFor(TinkerRecipeTypes.MATERIAL.get(), inv, world);
        if (newRecipe.isPresent()) {
            lastMaterialRecipe = newRecipe.get();
            return lastMaterialRecipe;
        }
        return null;
    }

    @Override
    public void setInput(int index, @NotNull ItemStack stack) {
        if (index >= 0 && index < station.getInputCount()) {
            this.station.setItem(index + AdvancedTinkerStationBlockEntity.INPUT_SLOT_START, stack);
        }
    }

    @Override
    public void giveItem(@NotNull ItemStack stack) {
        if (player != null && !stack.isEmpty()) {
            player.getInventory().placeItemBackInInventory(stack);
        }
    }
}