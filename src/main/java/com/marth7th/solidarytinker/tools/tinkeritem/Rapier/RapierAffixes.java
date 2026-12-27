package com.marth7th.solidarytinker.tools.tinkeritem.Rapier;

import lombok.Getter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum RapierAffixes {
    a(ToolDataNBTCache.extra_p,0.03f,0.07f,"text.solidarytinker.rapieraffixes.extra_attack_chance",true,30,1f),
    b(ToolDataNBTCache.extra_d,0.12f,0.3f,"text.solidarytinker.rapieraffixes.extra_attack_damage_multiplier",true,23,1000000f),
    c(ToolDataNBTCache.statDamage1,6f,12f,"text.solidarytinker.rapieraffixes.base_attack_damage",false,30,2048f),
    d(ToolDataNBTCache.statDamage2,0.1f,0.2f,"text.solidarytinker.rapieraffixes.base_attack_multiplier",true,20,20f),
    e(ToolDataNBTCache.vp,0.02f,0.04f,"text.solidarytinker.rapieraffixes.health_recovery_rate",true,14,0.08f),
    f(ToolDataNBTCache.damage1,20,40,"text.solidarytinker.rapieraffixes.flat_damage_bonus",false,32,1000000f),
    g(ToolDataNBTCache.damage2,0.08f,0.16f,"text.solidarytinker.rapieraffixes.percentage_damage_bonus",true,20,1000000f),
    h(ToolDataNBTCache.instantkill,0.035f,0.08f,"text.solidarytinker.rapieraffixes.execution_threshold",true,14,0.3f);
    private final ResourceLocation location;
    private final float max;
    private final float min;
    private final String back;
    private final boolean isPer;
    private final int roll;
    private final float maxVal;
    public static final int TOTAL_WEIGHT;
    static {
        int sum = 0;
        for (RapierAffixes a : values()) sum += a.roll;
        TOTAL_WEIGHT = sum;
    }

    public static RapierAffixes getRandomAffix(RandomSource random) {
        if (TOTAL_WEIGHT <= 0) return values()[0];

        int target = random.nextInt(TOTAL_WEIGHT);
        int cursor = 0;
        for (RapierAffixes a : values()) {
            cursor += a.roll;
            if (target < cursor) return a;
        }
        return values()[0];
    }
    private static final Map<ResourceLocation, RapierAffixes> BY_LOCATION = new HashMap<>();

    static {
        for (RapierAffixes affix : values()) {
            BY_LOCATION.put(affix.location, affix);
        }
    }
    public boolean isAtLimit(float currentValue) {
        return currentValue >= this.maxVal;
    }

    public static RapierAffixes getByLocation(ResourceLocation loc) {
        return BY_LOCATION.get(loc);
    }

    public String formatValue(float value) {
        if (this.isPer) {
            return String.format("%.2f%%", value * 100);
        } else {
            return String.format("%.1f", value);
        }
    }

    RapierAffixes(ResourceLocation location, float min, float max, String back, boolean isPer, int roll,float maxVal){
         this.location = location;
         this.max = max;
         this.min = min;
         this.back = back;
         this.isPer = isPer;
        this.roll = roll;
        this.maxVal=maxVal;
    }
}
