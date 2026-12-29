package com.marth7th.solidarytinker.Util.Method;

import com.hoshino.cti.util.Damage.DamageReductionUtil;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;

public final class DefenseUtil {
    private DefenseUtil() {}

    public static float efficiency(DamageSource source, int defenseLevel) {
        return DamageReductionUtil.getEfficiency(DamageSourceUtil.getDamageLevel(source), defenseLevel);
    }

    // 按防护效率的倒数放大限伤上限，防护失效时保留原伤害。
    public static float capDamage(DamageSource source, int defenseLevel, float amount, float baseCap) {
        if (amount <= baseCap) return amount;
        float efficiency = efficiency(source, defenseLevel);
        return efficiency > 0F ? Math.min(amount, baseCap / efficiency) : amount;
    }

    // 匠魂逐槽调用钩子。仅在首个有效部位结算全身总等级，避免重复减伤或多次判定闪避。
    public static int combinedLevel(EquipmentContext context, EquipmentSlot current, Modifier modifier) {
        int total = 0;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            var tool = context.getValidTool(slot);
            if (tool == null || tool.isBroken()) continue;
            int level = tool.getModifierLevel(modifier);
            if (level <= 0) continue;
            if (total == 0 && slot != current) return 0;
            total += level;
        }
        return total;
    }
}
