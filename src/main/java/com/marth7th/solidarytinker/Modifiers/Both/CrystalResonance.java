package com.marth7th.solidarytinker.Modifiers.Both;

import com.marth7th.solidarytinker.Util.Method.DefenseUtil;
import com.marth7th.solidarytinker.Util.MathUtil;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.behavior.AttributesModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import java.util.function.BiConsumer;

public class CrystalResonance extends Modifier implements ToolStatsModifierHook , ModifyDamageModifierHook, AttributesModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOL_STATS,ModifierHooks.ATTRIBUTES,ModifierHooks.MODIFY_HURT);
    }

    @Override
    public int getPriority() {
        return 90;
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        float durability=builder.getStat(ToolStats.DURABILITY);
        var level=modifier.getLevel();
        var aSpeedScale=durability/3000;
        var atkScale=durability/300;
        if(aSpeedScale>18){
            aSpeedScale=18;
        }
        if(atkScale>500 * level){
            atkScale=500 * level;
        }
        float attackSpeedAdd=aSpeedScale * 0.1f;
        float atkScaleADD=atkScale*1;
        ToolStats.ATTACK_SPEED.add(builder,attackSpeedAdd);
        ToolStats.ATTACK_DAMAGE.add(builder,atkScaleADD);
    }

    @Override
    public float modifyDamageTaken(IToolStackView tool, ModifierEntry modifier, EquipmentContext context, EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        float block = Math.min(300F, tool.getStats().get(ToolStats.DURABILITY) / 500F);
        return Math.max(0F, amount - block * DefenseUtil.efficiency(source, 5));
    }

    @Override
    public void addAttributes(IToolStackView tool, ModifierEntry modifier, EquipmentSlot slot, BiConsumer<Attribute, AttributeModifier> consumer) {
        if (slot.getType() != EquipmentSlot.Type.ARMOR)return;
        float durability=tool.getStats().get(ToolStats.DURABILITY);
        var modifierLevel=modifier.getLevel();
        var healthScale=durability/1000;
        if(healthScale>30 * modifierLevel){
            healthScale=30 *modifierLevel;
        }
        var attModifier=new AttributeModifier(
                MathUtil.UUIDFromSlot(slot,this.getId()),
                "晶谐额外血量",
                healthScale * 1,
                AttributeModifier.Operation.ADDITION
        );
        consumer.accept(Attributes.MAX_HEALTH,attModifier);
    }
}
