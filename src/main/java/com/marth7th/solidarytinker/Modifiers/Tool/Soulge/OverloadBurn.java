package com.marth7th.solidarytinker.Modifiers.Tool.Soulge;

import com.marth7th.solidarytinker.register.SolidarytinkerModifiers;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ValidateModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class OverloadBurn extends NoLevelsModifier implements ValidateModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.VALIDATE);
    }

    @Override
    public @Nullable Component validate(IToolStackView tool, ModifierEntry modifier) {
        if(!(tool.getModifierLevel(SolidarytinkerModifiers.EXTRA_BURN_STATIC_MODIFIER.getId())>0)){
            return Component.translatable("text.solidarytinker.overloadburn.requires_afterburner");
        }else return null;
    }
}
