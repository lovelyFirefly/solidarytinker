package com.marth7th.solidarytinker.Util;

import com.marth7th.solidarytinker.Util.Compound.DynamicComponentUtil;
import lombok.Getter;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import slimeknights.tconstruct.library.utils.RomanNumeralHelper;

import javax.annotation.Nullable;

public enum DynamicColor {
    HEALTH_INJECT(Type.BREATH, new int[]{0xa22107}, 100, 1200, 0.5f),

    MAGIC_ICE(Type.BREATH, new int[]{0x99b1ff}, 60, 1000, 0.3f),

    LEFT_DRAGON(Type.BREATH, new int[]{0x226fff}, 60, 1000, 0.6f),

    HOSHINO_REMIX(Type.REMIX, new int[]{0xffea95, 0xffaaff, 0x55c4ff}, 30, 20, 60, 1000, 0.35f);

    public enum Type {
        SCROLL, BREATH, REMIX
    }

    @Getter private final Type type;
    @Getter private final int[] colorArray;

    @Getter private final int scrollSteps;
    @Getter private final int scrollDelayMs;

    @Getter private final int breathSteps;
    @Getter private final int breathCycleMs;
    @Getter private final float minBrightness;

    DynamicColor(Type type, int[] colorArray, int scrollSteps, int scrollDelayMs) {
        this(type, colorArray, scrollSteps, scrollDelayMs, 60, 1000, 0.2f); // 呼吸部分走默认值
    }

    DynamicColor(Type type, int[] colorArray, int breathSteps, int breathCycleMs, float minBrightness) {
        this(type, colorArray, 20, 20, breathSteps, breathCycleMs, minBrightness); // 滚动部分走默认值
    }

    DynamicColor(Type type, int[] colorArray, int scrollSteps, int scrollDelayMs, int breathSteps, int breathCycleMs, float minBrightness) {
        this.type = type;
        this.colorArray = colorArray;
        this.scrollSteps = scrollSteps;
        this.scrollDelayMs = scrollDelayMs;
        this.breathSteps = breathSteps;
        this.breathCycleMs = breathCycleMs;
        this.minBrightness = minBrightness;
    }
    public Component buildNameComponent(String textKey, int romanFormatLevel, @Nullable String append, boolean isTranslatable) {
        MutableComponent baseComponent = switch (this.type) {
            case SCROLL -> DynamicComponentUtil.scrollColorfulText.getColorfulText(
                    textKey, append, this.colorArray, this.scrollSteps, this.scrollDelayMs, isTranslatable
            ).copy();
            case BREATH -> DynamicComponentUtil.BreathColorfulText.getColorfulText(
                    textKey, append, this.colorArray, this.breathSteps, this.breathCycleMs, this.minBrightness, isTranslatable
            ).copy();
            case REMIX -> DynamicComponentUtil.BreathAndScrollColorfulText.getColorfulText(
                    textKey, append, this.colorArray, this.scrollSteps, this.scrollDelayMs, this.breathSteps, this.breathCycleMs, this.minBrightness, isTranslatable
            ).copy();
        };
        if (romanFormatLevel > 0) {
            Component numeralComponent = RomanNumeralHelper.getNumeral(romanFormatLevel).copy().withStyle(style -> style.withColor(0xa1bdff));
            baseComponent.append(" ").append(numeralComponent);
        }
        return baseComponent;
    }
}
