package com.marth7th.solidarytinker.tools;

import lombok.Getter;

public enum MaterialScoreEnum {
    AETHERIUM("cti:aetherium", 85, 85, 0, 0, 20, 50, 0, 0, 14, 62, 0),
    VIOLIUM("cti:violium", 73, 54, 0, 0, 0, 45, 0, 0, 0, 40, 0),
    ELECTRONIUM("etshtinker:electronium", 76, 24, 0, 0, 0, 62, 0, 93, 10, 65, 0),
    EXO_ALLOY("etshtinker:exo_alloy", 97, 75, 0, 0, 0, 90, 100, 105, 80, 95, 0),
    MARCOATOM("etshtinker:marcoatom", 52, 16, 0, 0, 0, 55, 0, 86, 10, 82, 0),
    PELLET_ANTIMATTER("etshtinker:pellet_antimatter", 0, 0, 0, 0, 0, 0, -99, 0, 0, 68, 0),
    PROTONIUM("etshtinker:protonium", 82, 60, 0, 0, 0, 15, 0, 0, 10, 52, 0),
    TRINITY_INTERACTIVE_ALLOY("etshtinker:trinity_intereactive_alloy", 8, -14, 0, 0, 0, 7, 0, 0, 28, 70, 0),
    FIRE_STEEL("kubejs:fire_steel", 62, 58, 0, 0, 0, 12, 0, 0, 24, 75, 85),
    ICE_STEEL("kubejs:ice_steel", 88, 18, 0, 60, 0, 56, 70, 0, 24, 75, 85),
    STAR_DRAGON("kubejs:star_dragon", 92, 60, 0, 0, 0, 75, 0, 0, 38, 73, 0),
    COLD_CHROMA_ALLOY("solidarytinker:cold_chroma_alloy", 90, 92, 0, 0, 0, 30, 0, 0, 6, 79, 0),
    EXPERIENCE_STEEL("solidarytinker:experience_steel", 55, 0, 0, 0, 75, 0, 0, 0, 6, 45, 0),
    ETERNIUM("tinkersinnovation:eternium", 50, 50, 0, 0, 0, 40, 0, 0, 12, 42, 0),
    ICEFANTASY("solidarytinker:icefantasy", 99, 95, 71, 0, 0, 70, 0, 0, 80, 96, 150),
    MIKA("solidarytinker:mika", 74, 100, 75, 0, 0, 0, 0, 65, 6, 91, 0),
    ANTI_NEUTRONIUM("etshtinker:anti_neutronium", 70, 100, 86, 0, 0, 0, 0, 0, 24, 77, 0),
    SPORT_LOCHI_MARI("solidarytinker:sport_lochi_mari", 92, 100, 85, 130, 0, 90, 0, 0, 12, 75, 85),
    DWARF("solidarytinker:dwarf", 88, 100, 105, 0, 70, 0, 0, 0, 16, 72, 0),
    HOSHINO("solidarytinker:hoshino", 96, 100, 125, 12, 0, 70, 132, 0, 42, 93, 0);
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
