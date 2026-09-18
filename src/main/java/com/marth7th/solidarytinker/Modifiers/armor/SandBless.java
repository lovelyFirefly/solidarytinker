package com.marth7th.solidarytinker.Modifiers.armor;

import com.marth7th.solidarytinker.Util.DynamicColor;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;

public class SandBless extends NoLevelsModifier {
    @Override
    public @NotNull Component getDisplayName(int level) {
        return DynamicColor.HOSHINO_REMIX.buildNameComponent(getTranslationKey(),0,null, true);
    }
}
