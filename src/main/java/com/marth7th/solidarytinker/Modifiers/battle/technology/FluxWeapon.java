package com.marth7th.solidarytinker.Modifiers.battle.technology;

import com.marth7th.solidarytinker.extend.superclass.FluxModifier;
import com.marth7th.solidarytinker.shelf.energy.FluxStorage;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileLaunchModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.NamespacedNBT;

public class FluxWeapon extends FluxModifier implements MeleeDamageModifierHook, ProjectileLaunchModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder builder) {
        super.registerHooks(builder);
        builder.addHook(this, ModifierHooks.MELEE_DAMAGE,ModifierHooks.PROJECTILE_LAUNCH);
    }

    @Override
    public void onProjectileLaunch(IToolStackView tool, ModifierEntry modifier, LivingEntity shooter, Projectile projectile, @Nullable AbstractArrow arrow, NamespacedNBT persistentData, boolean primary) {
        float oneP= FluxStorage.getMaxEnergyStored(tool) * 0.005f;
        if(arrow==null)return;
        var level=modifier.getLevel();
        if (FluxStorage.getEnergyStored(tool) > oneP * 20 * level) {
            FluxStorage.removeEnergy(tool, (int) (oneP * level) * 20, false, false);
            arrow.setBaseDamage(arrow.getBaseDamage() + oneP * level);
        }
    }

    @Override
    public int getPriority() {
        return 150;
    }
    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {
        var level=modifier.getLevel();
        float oneP= FluxStorage.getMaxEnergyStored(tool) * 0.005f;
        if (FluxStorage.getEnergyStored(tool) > oneP *20 * level) {
            FluxStorage.removeEnergy(tool, (int) (oneP * level) * 20, false, false);
            return damage + oneP * level;
        }
        return damage;
    }
}
