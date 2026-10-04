package com.marth7th.solidarytinker.tools;

import lombok.Getter;

public enum MaterialScoreEnum {
    ANTIMATTER("etshtinker:pellet_antimatter", 0, 0, 0, 0, 0, 0, -99, 0, 0, 68, 0),
    TRINITY("etshtinker:trinity_intereactive_alloy", 8, -14, 0, 0, 0, 7, 0, 0, 28, 70, 0),
    MACRO_ATOM("etshtinker:marcoatom", 52, 16, 0, 0, 0, 55, 0, 90, 10, 82, 0),
    ETERNAL("tinkersinnovation:eternium", 50, 50, 0, 0, 0, 40, 0, 0, 12, 42, 0),
    EXPERIENCE_STEEL("solidarytinker:experience_steel", 55, 0, 0, 0, 75, 0, 0, 0, 6, 45, 0),
    DRAGON_FLAME_STEEL("kubejs:fire_steel", 62, 58, 0, 0, 0, 12, 0, 0, 24, 75, 70),
    ANTI_NEUTRON("etshtinker:anti_neutronium", 70, 100, 86, 0, 0, 0, 0, 0, 24, 77, 0),
    VIO_ALLOY("cti:violium", 73, 54, 0, 0, 0, 45, 0, 0, 0, 40, 0),
    MIHUA_INGOT("solidarytinker:mika", 74, 100, 75, 0, 0, 0, 0, 70, 6, 91, 0),
    ELECTRON("etshtinker:electronium", 76, 24, 0, 0, 0, 62, 0, 96, 10, 65, 0),
    PROTON("etshtinker:protonium", 82, 60, 0, 0, 0, 15, 0, 0, 10, 52, 0),
    YANGQING_ALLOY("cti:aetherium", 85, 85, 0, 0, 20, 50, 0, 0, 14, 62, 0),
    WHITE_DWARF("solidarytinker:dwarf", 88, 100, 95, 0, 85, 0, 0, 0, 16, 72, 0),
    DRAGON_FROST_STEEL("kubejs:ice_steel", 88, 18, 0, 60, 0, 56, 70, 0, 24, 75, 70),
    POLAR_COLOR_STEEL("solidarytinker:cold_chroma_alloy", 90, 92, 0, 0, 0, 30, 0, 0, 6, 79, 0),
    MARY_INGOT("solidarytinker:mari", 92, 0, 92, 100, 0, 90, 0, 0, 12, 75, 70),
    ASTRAL_DRAGON_GOD("kubejs:star_dragon", 92, 60, 0, 0, 0, 75, 0, 0, 38, 73, 0),
    XINGYE_INGOT("solidarytinker:hoshino", 96, 100, 100, 12, 0, 70, 100, 0, 42, 93, 0),
    MIRACLE_MATTER("etshtinker:exo_alloy", 97, 75, 0, 0, 0, 90, 100, 100, 80, 95, 0),
    MO_BING_INGOT("solidarytinker:icefantasy", 99, 95, 73, 0, 0, 70, 0, 0, 80, 96, 100);
    @Getter
    private final String materialID;
    @Getter
    private final int comprehensiveScore;
    @Getter
    private final int damageReductionScore;
    @Getter
    private final int shieldScore;
    @Getter
    private final int healthRegenScore;
    @Getter
    private final int blockScore;
    @Getter
    private final int functionalityScore;
    @Getter
    private final int deathPreventionScore;
    @Getter
    private final int missScore;
    @Getter
    private final int piercingResistanceScore;
    @Getter
    private final int priceScore;
    @Getter
    private final int healthIncreaseScore;

    MaterialScoreEnum(String displayName, int comprehensiveScore, int damageReductionScore, int shieldScore, int healthRegenScore, int blockScore, int functionality, int deathPreventionScore, int missScore, int piercingResistance, int priceScore, int healthIncreaseScore) {
        this.materialID = displayName;
        this.comprehensiveScore = comprehensiveScore;
        this.damageReductionScore = damageReductionScore;
        this.shieldScore = shieldScore;
        this.healthRegenScore = healthRegenScore;
        this.blockScore = blockScore;
        this.functionalityScore = functionality;
        this.deathPreventionScore = deathPreventionScore;
        this.missScore = missScore;
        this.piercingResistanceScore = piercingResistance;
        this.priceScore = priceScore;
        this.healthIncreaseScore = healthIncreaseScore;
    }

}
