package com.marth7th.solidarytinker.tools.tinkeritem.Rapier;

import com.marth7th.solidarytinker.util.method.SearchTools;
import lombok.Getter;
import net.minecraft.resources.ResourceLocation;

public enum RapierInjectConsume {
    a(new ResourceLocation("tconstruct:dragon_scale"),1,10,16),
    b(new ResourceLocation("create:experience_nugget"),11,20,128),
    c(new ResourceLocation("tinkersinnovation:enchantment_ingot"),21,30,2),
    d(new ResourceLocation("tconstruct:slimesteel_ingot"),31,40,8),
    e(new ResourceLocation("solidarytinker:bloodmeat_ingot"),41,50,5),
    f(new ResourceLocation("solidarytinker:extremelycoldsteel_ingot"),51,60,12),
    g(new ResourceLocation("l2hostility:miracle_ingot"),61,70,32),
    h(new ResourceLocation("avaritia:neutron_ingot"),71,80,32),
    i(new ResourceLocation("solidarytinker:dwarf_ingot"),81,90,32),
    j(new ResourceLocation("kubejs:atherium_alloy"),91,2147483647,32);
    @Getter
    private final ResourceLocation itemLocation;
    private final int min;
    private final int max;
    @Getter
    private final int cost;

    RapierInjectConsume(ResourceLocation itemLocation, int min, int max, int cost) {
        this.itemLocation = itemLocation;
        this.min = min;
        this.max = max;
        this.cost = cost;
    }

    public static RapierInjectConsume getByLevel(int level) {
        for (RapierInjectConsume tier : values()) {
            if (level >= tier.min && level <= tier.max) {
                return tier;
            }
        }
        return null;
    }
}
