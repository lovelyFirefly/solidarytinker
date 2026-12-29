package com.marth7th.solidarytinker.Modifiers.battle.biomancy;

import com.hoshino.cti.util.Damage.DamageSourceUtil;


import com.marth7th.solidarytinker.Util.Method.SearchTools;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.ProcessLootModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.NamespacedNBT;

import java.util.List;

public class Corrode extends Modifier implements MeleeHitModifierHook, ProjectileHitModifierHook, ProcessLootModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT, ModifierHooks.PROCESS_LOOT, ModifierHooks.PROJECTILE_HIT);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        if (context.getLivingTarget() != null && context.getPlayerAttacker() != null) {
            addCorrode(context.getLivingTarget(), modifier.getLevel());
            context.getLivingTarget().invulnerableTime=0;
            DamageSourceUtil.hurtWithLevel(context.getLivingTarget(), DamageSource.explosion(context.getPlayerAttacker()), 1);
        }
    }

    @Override
    public boolean onProjectileHitEntity(ModifierNBT modifiers, NamespacedNBT persistentData, ModifierEntry modifier, Projectile projectile, EntityHitResult hit, @Nullable LivingEntity attacker, @Nullable LivingEntity target) {
        if (target != null) {
            addCorrode(target, modifier.getLevel());
            target.invulnerableTime=0;
            target.hurt(DamageSource.explosion(attacker), 1);
        }
        return false;
    }

    private void addCorrode(LivingEntity entity, int amount) {
        var nbt = entity.getPersistentData();
        int current = nbt.getInt("corrode_amount");
        if (current < 200) {
            nbt.putInt("corrode_amount", current + amount);
        }
    }

    @Override
    public void processLoot(IToolStackView tool, ModifierEntry modifier, List<ItemStack> generatedLoot, LootContext context) {
        var item = SearchTools.findItem("biomancy:mob_gland");
        var stack = new ItemStack(item, 4);
        generatedLoot.add(stack);
    }
}
