package com.marth7th.solidarytinker.Items;

import com.marth7th.solidarytinker.register.solidarytinkerTab;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.NotNull;
import pyre.tinkerslevellingaddon.ImprovableModifier;
import pyre.tinkerslevellingaddon.util.ToolLevellingUtil;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

public class ViolaneItem extends Item {
    public ViolaneItem() {
        super(new Properties().food(new FoodProperties.Builder()
                        .alwaysEat()
                        .nutrition(6)
                        .saturationMod(2)
                        .fast()
                        .build()
                ).tab(solidarytinkerTab.MATERIALS).stacksTo(64)
        );
    }

    @Override
    public @NotNull ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = entity.eat(level, stack);
        boolean isLoaded = ModList.get().isLoaded("tinkerslevellingaddon");
        if (!isLoaded) return result;
        if (!(entity instanceof ServerPlayer serverPlayer)) return result;
        if (!level.isClientSide) {
            serverPlayer.getArmorSlots().forEach(s -> checkAndUpdate(serverPlayer, s));
            checkAndUpdate(serverPlayer, serverPlayer.getOffhandItem());
        }
        return result;
    }

    private void checkAndUpdate(ServerPlayer serverPlayer, ItemStack stack) {
        if(!stack.is(TinkerTags.Items.MODIFIABLE))return;
        ToolStack tool = ToolStack.from(stack);
        int currentLevel = tool.getPersistentData().getInt(ImprovableModifier.LEVEL_KEY);
        boolean isBroadTool = ToolLevellingUtil.isBroadTool(tool);
        int experienceNeeded = ToolLevellingUtil.getXpNeededForLevel(currentLevel + 1, isBroadTool);
        if (ModifierUtil.getModifierLevel(stack, new ModifierId("tinkerslevellingaddon:improvable")) > 0) {
            if (ToolLevellingUtil.canLevelUp(currentLevel)) {
                ToolLevellingUtil.addExperience(tool, Math.round(experienceNeeded * 0.1f), serverPlayer);
            }
        }
    }
}
