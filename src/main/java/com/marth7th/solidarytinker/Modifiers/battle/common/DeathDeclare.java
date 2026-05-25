package com.marth7th.solidarytinker.Modifiers.battle.common;

import com.marth7th.solidarytinker.register.solidarytinkerEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.ProcessLootModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;

public class DeathDeclare extends Modifier implements ProcessLootModifierHook , MeleeHitModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.PROCESS_LOOT,ModifierHooks.MELEE_HIT);
    }

    @Override
    public void processLoot(IToolStackView tool, ModifierEntry modifier, List<ItemStack> generatedLoot, LootContext context) {
        var rose=new ItemStack(Items.WITHER_ROSE,3);
        generatedLoot.add(rose);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        if(context.isFullyCharged()){
            var target=context.getLivingTarget();
            int modifierLevel=modifier.getLevel();
            if(target==null)return;
            if(target.getMobType()== MobType.UNDEAD){
                target.addEffect(new MobEffectInstance(MobEffects.WITHER,10 * 20 * modifierLevel,3+modifierLevel));
            }
            target.addEffect(new MobEffectInstance(solidarytinkerEffects.healhysteresis.get(),15 * 20 * modifierLevel,3+modifierLevel));
        }
    }
}
