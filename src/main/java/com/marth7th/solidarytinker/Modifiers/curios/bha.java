package com.marth7th.solidarytinker.Modifiers.curios;

import com.marth7th.solidarytinker.util.DynamicColor;
import com.xiaoyue.tinkers_ingenuity.generic.XICModifier;
import com.xiaoyue.tinkers_ingenuity.utils.ToolUtils.Curios;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.LootingModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.LootingContext;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;

public class bha extends XICModifier implements LootingModifierHook {

    {
        MinecraftForge.EVENT_BUS.addListener(this::LivingHurtEvent);
    }

    protected void registerHooks(ModuleHookMap.Builder builder) {
        builder.addHook(this, ModifierHooks.WEAPON_LOOTING);
    }

    private void LivingHurtEvent(LivingHurtEvent event) {
        if (event.getSource().getEntity() instanceof Player player) {
            List<ItemStack> curio = Curios.getStacks(player);
            for (ItemStack curios : curio) {
                if (ModifierUtil.getModifierLevel(curios, this.getId()) > 0) {
                    int ModifierLevel = ModifierUtil.getModifierLevel(curios, this.getId());
                    int time = player.getPersistentData().getInt("ammobha");
                    if (time < 7) {
                        player.getPersistentData().putInt("ammobha", time + 1);
                    } else if (time == 7) {
                        player.getPersistentData().putInt("ammobha", time + 1);
                    } else if (time == 8) {
                        event.setAmount(event.getAmount() * 4 * ModifierLevel);
                        player.getPersistentData().putInt("ammobha", 0);
                    }
                }
            }
        }
    }
    @Override
    public int updateLooting(IToolStackView iToolStackView, ModifierEntry modifierEntry, LootingContext lootingContext, int i) {
        return i + modifierEntry.getLevel() * 2;
    }
    @Override
    public @NotNull Component getDisplayName(int level) {
        return DynamicColor.HOSHINO_REMIX.buildNameComponent(getTranslationKey(),level,null, true);
    }
}
