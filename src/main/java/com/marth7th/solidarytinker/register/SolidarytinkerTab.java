package com.marth7th.solidarytinker.register;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class SolidarytinkerTab {
    public static final CreativeModeTab MATERIALS = new CreativeModeTab("solidarytinker.materials") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(SolidarytinkerItem.takeru.get());
        }
    };
    public static final CreativeModeTab TOOL = new CreativeModeTab("solidarytinker.tool") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(SolidarytinkerItem.trident.get());
        }
    };
    public static final CreativeModeTab CASTS = new CreativeModeTab("solidarytinker.tool") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(SolidarytinkerItem.heavy_armor_steel_ingot.get());
        }
    };

}
