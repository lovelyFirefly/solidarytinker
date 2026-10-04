package com.marth7th.solidarytinker.Modifiers.battle.mme;

import com.marth7th.solidarytinker.client.Cache.MikaStarRegistry;
import com.marth7th.solidarytinker.register.SolidarytinkerSound;
import com.marth7th.solidarytinker.shelf.Network.Packet.MikaSwordSyncPacket;
import com.marth7th.solidarytinker.shelf.Network.STChannel;
import com.marth7th.solidarytinker.Util.MikaSwordContext;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.modules.armor.ProtectionModule;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

public class MikaStar extends Modifier implements MeleeHitModifierHook , MeleeDamageModifierHook , ToolStatsModifierHook {
    @Override
    public int getPriority() {
        return 104;
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT,ModifierHooks.MELEE_DAMAGE,ModifierHooks.TOOL_STATS);
    }
    public static void spawnFallingSword(LivingEntity target,LivingEntity attacker,float damage,IToolStackView view) {
        if (target.level.isClientSide) return;
        MikaKeyCache.setMikaFireBall(view,0);
        MikaStarRegistry.SERVER_TICK_MAP.put(target.getUUID(), new MikaSwordContext(attacker.getUUID(), 20,damage));
        STChannel.sendToTracking(new MikaSwordSyncPacket(target.getId(), target.level.getGameTime()), target);
        target.level.playSound(null, target.getX(), target.getY(), target.getZ(), SolidarytinkerSound.mika_gather.get(), SoundSource.AMBIENT, 1.0F, 1.0F);
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {
        var attacker=context.getPlayerAttacker();
        var target=context.getLivingTarget();
        if(attacker==null||target==null)return damage;
        if(target instanceof TargetDummyEntity)return damage;
        if(MikaKeyCache.getMikaFireBall(tool)>=3){
            spawnFallingSword(target,attacker,target.getMaxHealth() * 0.4f + attacker.getMaxHealth() * 15.4f,tool);
        }
        return damage;
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        ToolStats.ATTACK_DAMAGE.add(builder,65 * modifier.getLevel());
    }
}
