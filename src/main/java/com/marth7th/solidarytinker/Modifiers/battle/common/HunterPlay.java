package com.marth7th.solidarytinker.Modifiers.battle.common;

import dev.xkmc.l2hostility.content.capability.mob.MobTraitCap;
import dev.xkmc.l2hostility.init.registrate.LHTraits;
import net.minecraft.world.entity.Mob;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class HunterPlay extends Modifier implements MeleeDamageModifierHook{
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_DAMAGE);
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {
        var target=context.getLivingTarget();
        if (target instanceof Mob mob) {
            var capOptional = mob.getCapability(MobTraitCap.CAPABILITY).filter(cap -> cap.getTraitLevel(LHTraits.TANK.get()) < 3);
            if (capOptional.isPresent()) {
                boolean hasArmor = java.util.stream.StreamSupport.stream(mob.getArmorSlots().spliterator(), false)
                        .anyMatch(stack -> !stack.isEmpty());
                if (!hasArmor) {
                    return damage * 2f;
                }
            }
            else return damage * 2f;
        }
        return damage;
    }
}
