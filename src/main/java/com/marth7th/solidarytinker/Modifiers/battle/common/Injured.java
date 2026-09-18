package com.marth7th.solidarytinker.Modifiers.battle.common;

import com.marth7th.solidarytinker.register.SolidarytinkerEffects;
import com.marth7th.solidarytinker.Util.EffectUtil;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.NamespacedNBT;

public class Injured extends Modifier implements MeleeHitModifierHook, ProjectileHitModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT,ModifierHooks.PROJECTILE_HIT);
    }
    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        var modifierLevel=modifier.getLevel();
        var target=context.getLivingTarget();
        var attacker=context.getPlayerAttacker();
        if(target==null||attacker==null)return;
        var duration=modifierLevel * 400;
        if(modifierLevel>4){
            EffectUtil.directAddMobEffect(target,new MobEffectInstance(SolidarytinkerEffects.seriously_injured.get(),duration,modifierLevel));
        }
        else target.forceAddEffect(new MobEffectInstance(SolidarytinkerEffects.seriously_injured.get(),duration,modifierLevel),attacker);

    }

    @Override
    public boolean onProjectileHitEntity(ModifierNBT modifiers, NamespacedNBT persistentData, ModifierEntry modifier, Projectile projectile, EntityHitResult hit, @Nullable LivingEntity attacker, @Nullable LivingEntity target) {
        var modifierLevel=modifier.getLevel();
        if(target==null)return false;
        if(attacker==null)return false;
        var duration=modifierLevel * 400;
        if(modifierLevel>4){
            EffectUtil.directAddMobEffect(target,new MobEffectInstance(SolidarytinkerEffects.seriously_injured.get(),duration,modifierLevel));
        }
        else target.forceAddEffect(new MobEffectInstance(SolidarytinkerEffects.seriously_injured.get(),duration,modifierLevel),attacker);
        return false;
    }
}
