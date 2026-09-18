package com.marth7th.solidarytinker.Modifiers.Tool;

import com.marth7th.solidarytinker.Util.DynamicColor;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.modifiers.Modifier;

public class DeadlyRhythm extends Modifier {
    @Override
    public @NotNull Component getDisplayName(int level) {
        return DynamicColor.HOSHINO_REMIX.buildNameComponent(getTranslationKey(),level, null, true);
    }
}
