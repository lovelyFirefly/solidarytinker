package com.marth7th.solidarytinker.Util.Compound;

import com.marth7th.solidarytinker.Util.Method.ModifierLevel;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.library.modifiers.ModifierId;

public class DragonScaleLogic {
    public static final ThreadLocal<LivingEntity> ST_CURRENT_TARGET = new ThreadLocal<>();

    public static int getModifiedCount(int originalCount) {
        LivingEntity target = ST_CURRENT_TARGET.get();
        if (target != null) {
            int level = ModifierLevel.curioModifierLevel(target, new ModifierId("solidarytinker:overloadcurio"));
            if (level > 0) {
                return originalCount * 3 * level;
            }
        }
        return originalCount;
    }
}