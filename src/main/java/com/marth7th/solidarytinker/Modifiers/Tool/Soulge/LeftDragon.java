package com.marth7th.solidarytinker.Modifiers.Tool.Soulge;

import com.marth7th.solidarytinker.Util.DynamicColor;
import com.marth7th.solidarytinker.tools.tinkeritem.Soulge.SoulgeHelper;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ModifierRemovalHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import javax.annotation.Nullable;

public class LeftDragon extends Modifier implements MeleeDamageModifierHook, ModifierRemovalHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_DAMAGE, ModifierHooks.REMOVE);
    }

    /**
     * 左龙被移除后，奔流模式不再可用，重置回多头
     */
    @Nullable
    @Override
    public Component onRemoved(IToolStackView tool, Modifier modifier) {
        SoulgeHelper.resetModeIfLocked(tool);
        return null;
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {
        var attacker=context.getPlayerAttacker();
        var modifierLevel=modifier.getLevel();
        if(attacker==null)return damage;
        var extraHealth=attacker.getMaxHealth()-200;
        if(extraHealth<0){
            extraHealth=0;
        }
        var healthScale =1+Math.min(0.3f*modifierLevel, extraHealth/8 * 0.006f);
        damage=damage * healthScale;

        var target=context.getLivingTarget();
        if(target==null)return damage;
        if(target.isOnFire()){
            target.setRemainingFireTicks(0);
            damage*=2;
        }

        return damage;
    }
    @Override
    public @NotNull Component getDisplayName(int level) {
        return DynamicColor.LEFT_DRAGON.buildNameComponent(getTranslationKey(),level,null, true);
    }
}
