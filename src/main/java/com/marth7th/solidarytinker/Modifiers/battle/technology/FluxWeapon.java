package com.marth7th.solidarytinker.Modifiers.battle.technology;

import com.marth7th.solidarytinker.extend.superclass.FluxBattleModifier;
import com.marth7th.solidarytinker.shelf.energy.FluxStorage;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.NamespacedNBT;

public class FluxWeapon extends FluxBattleModifier {

    @Override
    public float staticdamage(IToolStackView tool, int level, ToolAttackContext context, LivingEntity attacker, LivingEntity livingTarget, float baseDamage, float damage) {
        float oneP= FluxStorage.getMaxEnergyStored(tool) * 0.002f;
        if (FluxStorage.getEnergyStored(tool) > oneP *20 * level) {
            FluxStorage.removeEnergy(tool, (int) (oneP * level) * 20, false, false);
            return damage + oneP * level;
        }
        return damage;
    }

    @Override
    public void onTinkerArrowShoot(IToolStackView tool, int level, LivingEntity shooter, Projectile projectile, AbstractArrow arrow, NamespacedNBT namespacedNBT, boolean primary) {
        float oneP= FluxStorage.getMaxEnergyStored(tool) * 0.001f;
        if (FluxStorage.getEnergyStored(tool) > oneP * 20 * level) {
            FluxStorage.removeEnergy(tool, (int) (oneP * level) * 20, false, false);
            arrow.setBaseDamage(arrow.getBaseDamage() + oneP * level);
        }
    }

    @Override
    public int getPriority() {
        return 98;
    }

    @Override
    public int onDamageTool(IToolStackView tool, ModifierEntry modifierEntry, int amount, @Nullable LivingEntity livingEntity) {
        if (FluxStorage.getEnergyStored(tool) > 100 * amount) {
            FluxStorage.removeEnergy(tool, 100 * amount, false, false);
            return 0;
        }
        return amount;
    }
}
