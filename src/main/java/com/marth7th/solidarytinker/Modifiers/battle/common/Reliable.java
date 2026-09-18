package com.marth7th.solidarytinker.Modifiers.battle.common;

import com.marth7th.solidarytinker.Util.DynamicColor;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;


public class Reliable extends Modifier implements MeleeDamageModifierHook{

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_DAMAGE);
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {
        var player=context.getPlayerAttacker();
        var target=context.getLivingTarget();
        if(player==null||target==null)return damage;
        target.invulnerableTime=0;
        if(target.getHealth() >=target.getMaxHealth() * 0.5f){
            return damage *2f;
        }
        return damage;
    }
    @Override
    public @NotNull Component getDisplayName(int level) {
        return DynamicColor.HOSHINO_REMIX.buildNameComponent(getTranslationKey(),0,null, true);
    }
}
