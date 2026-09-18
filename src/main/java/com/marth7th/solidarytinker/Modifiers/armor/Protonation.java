package com.marth7th.solidarytinker.Modifiers.armor;

import com.marth7th.solidarytinker.Util.MathUtil;
import com.marth7th.solidarytinker.config.SolidarytinkerConfig;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.hook.behavior.AttributesModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.function.BiConsumer;

public class Protonation extends NoLevelsModifier implements AttributesModifierHook {

    @Override
    public void addAttributes(IToolStackView iToolStackView, ModifierEntry modifierEntry, EquipmentSlot equipmentSlot, BiConsumer<Attribute, AttributeModifier> biConsumer) {
        if (modifierEntry.getLevel() > 0) {
            int value = SolidarytinkerConfig.protonation.get();
            biConsumer.accept(Attributes.ARMOR, new AttributeModifier(MathUtil.UUIDFromSlot(equipmentSlot,this.getId()), Attributes.ARMOR.getDescriptionId(), value, AttributeModifier.Operation.ADDITION));
            biConsumer.accept(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(MathUtil.UUIDFromSlot(equipmentSlot,this.getId()), Attributes.ARMOR_TOUGHNESS.getDescriptionId(), value, AttributeModifier.Operation.ADDITION));
        }
    }
}
