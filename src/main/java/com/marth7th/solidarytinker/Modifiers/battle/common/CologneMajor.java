package com.marth7th.solidarytinker.Modifiers.battle.common;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.hook.build.ValidateModifierHook;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class CologneMajor extends Modifier implements ValidateModifierHook {
    @Override
    public @Nullable Component validate(IToolStackView tool, ModifierEntry modifier) {
        if(tool.getModifierLevel(new ModifierId("solidarytinker:nikoplay"))>0)return null;
        return Component.translatable("text.solidarytinker.colognemajor.requires_the_curse_of");
    }
}
