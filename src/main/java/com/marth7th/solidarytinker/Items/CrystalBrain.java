package com.marth7th.solidarytinker.Items;

import com.marth7th.solidarytinker.register.SolidarytinkerTab;
import com.marth7th.solidarytinker.Util.Compound.CrystalBrainHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import pyre.tinkerslevellingaddon.ImprovableModifier;
import pyre.tinkerslevellingaddon.util.ToolLevellingUtil;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.List;

public class CrystalBrain extends Item {
    public CrystalBrain() {
        super(new Properties().food(new FoodProperties.Builder()
                        .alwaysEat()
                        .nutrition(12)
                        .saturationMod(6)
                        .fast()
                        .build()
                ).tab(SolidarytinkerTab.MATERIALS).stacksTo(64)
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
            CrystalBrainHelper.checkAndGiveData(serverPlayer);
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
                ToolLevellingUtil.addExperience(tool, Math.round(experienceNeeded * 0.75f), serverPlayer);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        var color1 = 0xff2f21;
        var color2 = 0x4cc1ff;
        var com1 = Component.translatable("text.solidarytinker.crystalbrain.a_heavily_crystallized_brain").withStyle(style -> style.withColor(color1));
        var com2 = Component.translatable("text.solidarytinker.crystalbrain.use_to_grant_upgrade").withStyle(style -> style.withColor(color2));
        pTooltipComponents.add(com1);
        pTooltipComponents.add(com2);
    }
}
