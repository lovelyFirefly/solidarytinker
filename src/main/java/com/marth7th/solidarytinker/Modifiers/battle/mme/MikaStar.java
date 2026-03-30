package com.marth7th.solidarytinker.Modifiers.battle.mme;

import com.marth7th.solidarytinker.client.Particle.ParticleType.MikastarExplosionParticleType;
import net.minecraft.server.level.ServerPlayer;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class MikaStar extends Modifier implements MeleeHitModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        var attacker=context.getPlayerAttacker();
        var target=context.getLivingTarget();
        if(attacker==null||target==null)return;
        if(!(attacker instanceof ServerPlayer serverPlayer))return;
        var position=target.position();
        var particle = new MikastarExplosionParticleType(0.1f, 0.5f, 10.0f, position);
        serverPlayer.getLevel().sendParticles(particle, position.x(), position.y() + 0.05,position.z(), 1, 0, 0, 0, 0.25);
    }
}
