package com.marth7th.solidarytinker.Modifiers.battle.mme;

import com.marth7th.solidarytinker.client.Cache.MikaStarRegistry;
import com.marth7th.solidarytinker.register.SolidarytinkerSound;
import com.marth7th.solidarytinker.shelf.Network.Packet.MikaSwordSyncPacket;
import com.marth7th.solidarytinker.shelf.Network.STChannel;
import com.marth7th.solidarytinker.util.MikaSwordContext;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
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
        spawnFallingSword(target,attacker);

    }
    public static void spawnFallingSword(LivingEntity target,LivingEntity attacker) {
        if (target.level.isClientSide) return;
        MikaStarRegistry.SERVER_TICK_MAP.put(target.getUUID(), new MikaSwordContext(attacker.getUUID(), 20));
        STChannel.sendToTracking(new MikaSwordSyncPacket(target.getId(), target.level.getGameTime()), target);
        target.level.playSound(null, target.getX(), target.getY(), target.getZ(), SolidarytinkerSound.mika_gather.get(), SoundSource.AMBIENT, 1.0F, 1.0F);
    }
}
