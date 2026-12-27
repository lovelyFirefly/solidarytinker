package com.marth7th.solidarytinker.Modifiers.armor;

import com.marth7th.solidarytinker.Util.MathUtil;
import com.marth7th.solidarytinker.config.SolidarytinkerConfig;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.AttributesModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.function.BiConsumer;

public class Protonation extends NoLevelsModifier implements AttributesModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.ATTRIBUTES);
    }

    @Override
    public void addAttributes(IToolStackView iToolStackView, ModifierEntry modifierEntry, EquipmentSlot equipmentSlot, BiConsumer<Attribute, AttributeModifier> biConsumer) {
        if (modifierEntry.getLevel() > 0) {
            biConsumer.accept(Attributes.ARMOR, new AttributeModifier(MathUtil.UUIDFromSlot(equipmentSlot,this.getId()), Attributes.ARMOR.getDescriptionId(), 2027, AttributeModifier.Operation.ADDITION));
            biConsumer.accept(Attributes.MAX_HEALTH, new AttributeModifier(MathUtil.UUIDFromSlot(equipmentSlot,this.getId()), Attributes.MAX_HEALTH.getDescriptionId(), 200, AttributeModifier.Operation.ADDITION));
            biConsumer.accept(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(MathUtil.UUIDFromSlot(equipmentSlot,this.getId()), Attributes.ARMOR_TOUGHNESS.getDescriptionId(), 2027, AttributeModifier.Operation.ADDITION));
        }
    }
}
