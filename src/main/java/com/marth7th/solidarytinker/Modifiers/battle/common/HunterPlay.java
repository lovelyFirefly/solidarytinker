package com.marth7th.solidarytinker.Modifiers.battle.common;

import com.hoshino.cti.Event.ModEvents.DamageSourcePrepareEvent;
import com.marth7th.solidarytinker.register.SolidarytinkerModifiers;
import dev.xkmc.l2hostility.content.capability.mob.MobTraitCap;
import dev.xkmc.l2hostility.init.registrate.LHTraits;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.stream.StreamSupport;

public class HunterPlay extends Modifier implements MeleeDamageModifierHook {
    public HunterPlay() {
        MinecraftForge.EVENT_BUS.addListener(this::onDamageSourcePrepare);
    }

    private void onDamageSourcePrepare(DamageSourcePrepareEvent event) {
        if (!(event.getAttacker() instanceof Player player)) return;
        var stack = player.getMainHandItem();
        if (ModifierUtil.getModifierLevel(stack, getId()) <= 0) return;

        boolean hasDeathDeclare = ModifierUtil.getModifierLevel(stack, SolidarytinkerModifiers.DEEP_FEAR_STATIC_MODIFIER.getId()) > 0;
        event.setMinDamageLevel(hasDeathDeclare ? 2 : 1);
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_DAMAGE);
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {
        var target = context.getLivingTarget();
        var level=modifier.getLevel();

        if (target instanceof Mob mob) {
            float multiplier = 1.0f;
            boolean hasArmor = StreamSupport.stream(mob.getArmorSlots().spliterator(), false)
                    .anyMatch(stack -> !stack.isEmpty());
            if (!hasArmor) {
                multiplier += 0.125f * level;
            }
            var capOptional = mob.getCapability(MobTraitCap.CAPABILITY);
            int tankLevel = capOptional.map(cap -> cap.getTraitLevel(LHTraits.TANK.get())).orElse(0);
            if (tankLevel < 3) {
                multiplier += 0.225f* level;
            }
            if (mob.getArmorValue() < 10) {
                multiplier += 0.175f* level;
            }
            return damage * multiplier;
        }
        return damage;
    }
}
