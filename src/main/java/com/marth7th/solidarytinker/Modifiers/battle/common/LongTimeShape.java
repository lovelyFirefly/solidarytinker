package com.marth7th.solidarytinker.Modifiers.battle.common;

import com.c2h6s.etshtinker.util.C;
import com.marth7th.solidarytinker.Solidarytinker;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ModifierRemovalHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.display.TooltipModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;

public class LongTimeShape extends Modifier implements ModifierRemovalHook , MeleeHitModifierHook, MeleeDamageModifierHook, TooltipModifierHook{
    public static ResourceLocation PROCESS = new ResourceLocation(Solidarytinker.MOD_ID, "shape");
    public static ResourceLocation EXTRA = new ResourceLocation(Solidarytinker.MOD_ID, "soyorin_extra_damage");
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_DAMAGE,ModifierHooks.MELEE_HIT,ModifierHooks.TOOLTIP,ModifierHooks.REMOVE);
    }

    @Override
    public @Nullable Component onRemoved(IToolStackView tool, Modifier modifier) {
        tool.getPersistentData().remove(PROCESS);
        tool.getPersistentData().remove(EXTRA);
        return null;
    }
    public int getShape(IToolStackView view){
        return view.getPersistentData().getInt(PROCESS);
    }
    public int getExtraDamage(IToolStackView view){
        return view.getPersistentData().getInt(EXTRA);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        if(!context.isFullyCharged())return;
        if(getShape(tool)>=100)return;
        var attacker=context.getPlayerAttacker();
        if(attacker==null)return;
        var data=tool.getPersistentData();
        data.putInt(PROCESS,getShape(tool)+1);
        var level=modifier.getLevel();
        var random=attacker.getRandom();
        boolean s=random.nextFloat()<0.2f + level * 0.1f;
        if(s){
            data.putInt(EXTRA,getExtraDamage(tool)+3);
        }
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {
        var extra=getExtraDamage(tool);
        return damage+extra;
    }

    @Override
    public void addTooltip(IToolStackView tool, ModifierEntry modifier, @Nullable Player player, List<Component> tooltip, TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
        var process=getShape(tool);
        if(process<100){
            tooltip.add(Component.translatable("text.solidarytinker.longtimeshape.shaping_progress", process).withStyle(style -> style.withColor(this.getColor())));
        }
        else tooltip.add(Component.translatable("text.solidarytinker.longtimeshape.tool_fully_shaped").withStyle(style -> style.withColor(this.getColor())));
        tooltip.add(Component.translatable("text.solidarytinker.longtimeshape.bonus_damage_from_shaping", getExtraDamage(tool)).withStyle(style -> style.withColor(this.getColor())));
    }
}
