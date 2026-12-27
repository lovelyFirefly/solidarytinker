package com.marth7th.solidarytinker.Modifiers.Tool.Soulge;

import com.marth7th.solidarytinker.register.SolidarytinkerToolstats;
import com.marth7th.solidarytinker.tools.tinkeritem.Soulge.SoulgeHelper;
import net.minecraft.network.chat.Component;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ModifierRemovalHook;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;

import javax.annotation.Nullable;

public class InfernoCore extends NoLevelsModifier implements ToolStatsModifierHook, ModifierRemovalHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOL_STATS, ModifierHooks.REMOVE);
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        SolidarytinkerToolstats.ATTACK_FREQUENCY.multiply(builder, 0.9f);
    }


    @Nullable
    @Override
    public Component onRemoved(IToolStackView tool, Modifier modifier) {
        SoulgeHelper.resetModeIfLocked(tool);
        return null;
    }
}
