package com.marth7th.solidarytinker.Modifiers.battle.common;

import com.marth7th.solidarytinker.shelf.energy.FluxStorage;
import com.marth7th.solidarytinker.Solidarytinker;
import com.marth7th.solidarytinker.tools.tinkeritem.ElectricBatons;
import com.marth7th.solidarytinker.util.DynamicColor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.helper.ToolAttackUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

public class SandStrom extends NoLevelsModifier implements MeleeDamageModifierHook , MeleeHitModifierHook {
    public static ResourceLocation EXTRA_HIT_NUMBER = Solidarytinker.getResource("hoshino_extra_hit");
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_DAMAGE,ModifierHooks.MELEE_HIT);
    }
    private int getExtraLa(IToolStackView view){
        return view.getPersistentData().getInt(EXTRA_HIT_NUMBER);
    }
    private void setExtraLa(IToolStackView view,int number){
        view.getPersistentData().putInt(EXTRA_HIT_NUMBER,number);
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {
        var player=context.getPlayerAttacker();
        var target=context.getLivingTarget();
        if(player==null||target==null)return damage;
        target.invulnerableTime=0;
        int number=getExtraLa(tool);
        if(number==2){
            player.level.playSound(null,player.getOnPos(), SoundEvents.PUFFER_FISH_BLOW_UP, SoundSource.NEUTRAL,1,1);
        }
        if(number<3){
            setExtraLa(tool,number+1);
        }else {
            setExtraLa(tool,0);
            var stack=player.getEnderChestInventory().getItem(0);
            if(stack.isEmpty())return damage;
            if(ModifierUtil.getModifierLevel(stack,this.getId())>0)return damage;

            if(stack.getItem() instanceof ElectricBatons electricBatons){
                var view= ToolStack.from(stack);
                view.getPersistentData().remove(ElectricBatons.COOLING);
                var energyNeed= FluxStorage.getMaxEnergyStored(view)-FluxStorage.getEnergyStored(view);
                var currentEnergy=FluxStorage.getEnergyStored(tool);
                if(energyNeed>0){
                    if(currentEnergy>energyNeed){
                        FluxStorage.removeEnergy(tool,energyNeed,false,false);
                        FluxStorage.receiveEnergy(view,energyNeed,false);
                    }
                    else {
                        FluxStorage.removeEnergy(tool,energyNeed,false,true);
                        FluxStorage.receiveEnergy(view,currentEnergy,false);
                    }
                }
                electricBatons.interactLivingEntity(stack,player,target, InteractionHand.MAIN_HAND);
            }
            else ToolAttackUtil.attackEntity(stack,player,target);
        }
        return damage;
    }
    @Override
    public @NotNull Component getDisplayName(int level) {
        return DynamicColor.HOSHINO_REMIX.buildNameComponent(getTranslationKey(),0,null, true);
    }
}
