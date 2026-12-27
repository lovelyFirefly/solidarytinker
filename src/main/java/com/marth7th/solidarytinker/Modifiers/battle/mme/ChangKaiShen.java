package com.marth7th.solidarytinker.Modifiers.battle.mme;

import com.marth7th.solidarytinker.client.Particle.ParticleType.FireworkTextParticleOption;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class ChangKaiShen extends Modifier implements MeleeHitModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        LivingEntity target = context.getLivingTarget();
        if (target == null || damageDealt <= 0.0F || !(target.level instanceof ServerLevel serverLevel)) {
            return;
        }
        // Put the banner in the air above the target's hitbox instead of letting vanilla
        // firework particles fall under gravity. One custom particle draws every dot.
        double bannerY = target.getY() + target.getBbHeight() + FireworkTextParticleOption.HEAD_CLEARANCE
                + FireworkTextParticleOption.TEXT_HALF_HEIGHT;
        serverLevel.sendParticles(new FireworkTextParticleOption(),
                target.getX(), bannerY, target.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
    }
}
