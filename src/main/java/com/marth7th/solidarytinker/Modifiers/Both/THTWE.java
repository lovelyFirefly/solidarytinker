package com.marth7th.solidarytinker.Modifiers.Both;

import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.build.VolatileDataModifierHook;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

public class THTWE extends Modifier implements ToolStatsModifierHook, VolatileDataModifierHook {
    public boolean isArmor(IToolContext view){
        return view.hasTag(TinkerTags.Items.ARMOR);
    }
    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        var level=modifier.getLevel();
        if(isArmor(context)){
            ToolStats.ARMOR.add(builder,2*level);
            ToolStats.ARMOR_TOUGHNESS.add(builder,2*level);
        }else {
            ToolStats.ATTACK_DAMAGE.add(builder,4 * level);
            ToolStats.ATTACK_SPEED.multiply(builder,1+(0.3 * level));
        }
    }

    @Override
    public void addVolatileData(IToolContext context, ModifierEntry modifier, ModDataNBT volatileData) {
        var level=modifier.getLevel();
        if(isArmor(context)){
            volatileData.addSlots(SlotType.DEFENSE,2 * level);
        }
        volatileData.addSlots(SlotType.ABILITY,level);
        volatileData.addSlots(SlotType.UPGRADE,level);
    }
}
