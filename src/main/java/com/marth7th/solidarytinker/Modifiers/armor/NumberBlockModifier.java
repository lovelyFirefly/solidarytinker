package com.marth7th.solidarytinker.Modifiers.armor;

import com.marth7th.solidarytinker.Solidarytinker;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.item.armor.ModifiableArmorItem;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

public class NumberBlockModifier extends Modifier {

    public static ResourceLocation BLOCK_NUMBER = Solidarytinker.getResource("hoshino_block_number");

    /**
     * 统计玩家四件护甲上的次数盾层数。
     * 只统计当前仍带有该词条的护甲: 替换部件后词条会从工具上消失, 但层数存在 persistentData 里不会自动清,
     * 这些残留层数既不能计入总量, 也不能被当作盾消耗。
     */
    public static int getTotalBlockNumber(Player player, ModifierId modifierId) {
        var armorList = player.getInventory().armor;
        int blockAmount = 0;
        for (ItemStack stack : armorList) {
            if (stack.isEmpty() || !(stack.getItem() instanceof ModifiableArmorItem)) continue;
            var view = ToolStack.from(stack);
            if (view.getModifierLevel(modifierId) <= 0) continue;
            int eachAmount = getBlockNumber(view);
            blockAmount = blockAmount + eachAmount;
        }
        return blockAmount;
    }

    public static int getBlockNumber(IToolStackView view) {
        return view.getPersistentData().getInt(BLOCK_NUMBER);
    }

    public static void setBlockNumber(IToolStackView view, int amount) {
        view.getPersistentData().putInt(BLOCK_NUMBER, amount);
    }
}
