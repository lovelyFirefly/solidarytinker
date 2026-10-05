package com.marth7th.solidarytinker.tools;

import com.marth7th.solidarytinker.Util.Compound.DynamicComponentUtil;
import lombok.Getter;
import net.minecraft.network.chat.Component;

@Getter
public enum ScoreLevel {
    D("D", 0, 20, 0xbababa),
    C("C", 20, 30, 0xae9aba),
    C_PLUS("C+", 30, 40, 0x8087ba),
    B("B", 40, 50, 0x3660ba),
    B_PLUS("B+", 50, 60, 0x4aafba),
    A("A", 60, 70, 0x11ba6b),
    A_PLUS("A+", 70, 80, 0x56f113),
    S("S", 80, 90, 0xdff136),
    SS("S", 90, 100, 0x7ce2f1),
    SSS("S", 100, Integer.MAX_VALUE, 0xffaaff);
    private final String name;
    private final int minScore;
    private final int maxScore;
    private final int color;

    ScoreLevel(String name, int minScore, int maxScore, int color) {
        this.name = name;
        this.minScore = minScore;
        this.maxScore = maxScore;
        this.color = color;
    }
    public static ScoreLevel getLevel(int score) {
        for (ScoreLevel level : values()) {
            if (score >= level.minScore && score < level.maxScore) {
                return level;
            }
        }
        return score < 0 ? D : SSS;
    }
    public Component toComponent() {
        if(this==SSS){
            return DynamicComponentUtil.scrollColorfulText.getColorfulText(this.name,null,new int[]{0xff0000,0xff9819,0x7dff37,0x3737ff,0xbe33c8},20,20,false);
        }
        return Component.literal(this.name).withStyle(style -> style.withColor(this.color));
    }
    public static Component getComponent(int score) {
        return getLevel(score).toComponent();
    }
}
