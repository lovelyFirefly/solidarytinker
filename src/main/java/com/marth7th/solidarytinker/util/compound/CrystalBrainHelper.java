package com.marth7th.solidarytinker.util.compound;

import com.marth7th.solidarytinker.util.MathUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.UUID;

public class CrystalBrainHelper {
    public static final UUID KNLY_HEALTH_REMOVER_UUID = MathUtil.UUIDFromString("crystal_brain");
    private static final int MAX_LEVEL = 10;

    public static void checkAndSetData(LivingEntity living,int amount) {
        if (living.getLevel().isClientSide()) return;
        int nextLevel = Math.min(MAX_LEVEL, amount);
        living.getPersistentData().putInt("crystal_brain", nextLevel);
        updateHealthModifier(living);
    }
    public static void checkAndGiveData(LivingEntity living) {
        if (living.getLevel().isClientSide()) return;
        int currentLevel = living.getPersistentData().getInt("crystal_brain");
        int nextLevel = Math.min(MAX_LEVEL, currentLevel + 1);
        living.getPersistentData().putInt("crystal_brain", nextLevel);
        updateHealthModifier(living);
    }

    public static void removeData(LivingEntity living) {
        if (living.getLevel().isClientSide()) return;
        int currentLevel = living.getPersistentData().getInt("crystal_brain");
        int nextLevel = Math.max(0, currentLevel - 1);
        living.getPersistentData().putInt("crystal_brain", nextLevel);
        updateHealthModifier(living);
    }

    private static void updateHealthModifier(LivingEntity living) {
        var maxHealthAttr = living.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealthAttr == null) return;
        maxHealthAttr.removeModifier(KNLY_HEALTH_REMOVER_UUID);
        int level = living.getPersistentData().getInt("crystal_brain");
        if (level > 0) {
            double decreaseAmount = Math.pow(0.7, level) - 1.0;
            if (decreaseAmount <= -0.99) {
                decreaseAmount = -0.99;
            }
            var modifier = new AttributeModifier(KNLY_HEALTH_REMOVER_UUID, "结晶脑削减", decreaseAmount, AttributeModifier.Operation.MULTIPLY_TOTAL);
            maxHealthAttr.addTransientModifier(modifier);
        }
        if (living.getHealth() > living.getMaxHealth()) {
            living.setHealth(living.getMaxHealth());
        }
    }
    public static boolean hasBeenCost(LivingEntity living) {
        return living.getPersistentData().getInt("crystal_brain") > 0;
    }
}
