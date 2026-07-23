package com.marth7th.solidarytinker.tools;

import com.marth7th.solidarytinker.Solidarytinker;
import com.marth7th.solidarytinker.register.SolidarytinkerItem;
import net.minecraft.sounds.SoundEvents;
import slimeknights.tconstruct.library.tools.definition.ModifiableArmorMaterial;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;

public class toolDefinitions {
    public toolDefinitions() {
    }
    public static final ToolDefinition MEKATOOL = ToolDefinition.create(SolidarytinkerItem.mekatool);
    public static final ToolDefinition TRIDENT = ToolDefinition.create(SolidarytinkerItem.trident);
    public static final ToolDefinition Soulge = ToolDefinition.create(SolidarytinkerItem.soulge);
    public static final ToolDefinition electric_batons = ToolDefinition.create(SolidarytinkerItem.ElectricBatons);
    public static final ToolDefinition perception_rapier = ToolDefinition.create(SolidarytinkerItem.perception_rapier);
    public static final ModifiableArmorMaterial ENERGY_PLATE = ModifiableArmorMaterial.create(Solidarytinker.getResource("energy_plate"), SoundEvents.PUFFER_FISH_BLOW_OUT);
}
