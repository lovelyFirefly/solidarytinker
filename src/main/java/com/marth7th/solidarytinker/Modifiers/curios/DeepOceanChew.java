package com.marth7th.solidarytinker.Modifiers.curios;

import com.marth7th.solidarytinker.util.MathUtil;
import com.marth7th.solidarytinker.util.method.ModifierLevel;
import com.xiaoyue.tinkers_ingenuity.content.library.context.CurioAttributeContext;
import com.xiaoyue.tinkers_ingenuity.generic.XICModifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import top.theillusivec4.curios.api.SlotContext;

import java.util.UUID;

public class DeepOceanChew extends XICModifier {
    {
        MinecraftForge.EVENT_BUS.addListener(this::LivingHurtEvent);
    }

    @Override
    public void addCurioAttribute(IToolStackView curio, SlotContext context, LivingEntity entity, int level, ItemStack stack, CurioAttributeContext attr) {
        attr.map().put(Attributes.LUCK, new AttributeModifier(UUID.fromString("3367bbc2-913d-4b6b-9229-6cc3ff6f4bc6"), Attributes.LUCK.getDescriptionId(), 2, AttributeModifier.Operation.MULTIPLY_BASE));
        attr.map().put(Attributes.ATTACK_SPEED, new AttributeModifier(UUID.fromString("3367bbc2-913d-4b6b-9229-6cc3ff6f4bc6"), Attributes.ATTACK_SPEED.getDescriptionId(), 0.4, AttributeModifier.Operation.MULTIPLY_BASE));
        attr.map().put(Attributes.MAX_HEALTH, new AttributeModifier(UUID.fromString("3367bbc2-913d-4b6b-9229-6cc3ff6f4bc6"), Attributes.MAX_HEALTH.getDescriptionId(), 0.8 * level, AttributeModifier.Operation.MULTIPLY_TOTAL));
    }

    private void LivingHurtEvent(LivingHurtEvent event) {
        var target = event.getEntity();
        if (event.getSource().getEntity() instanceof Player player) {
            var level = ModifierLevel.curioModifierLevel(player, this.getId());
            boolean been = target.getPersistentData().getBoolean("deepoceanchew");
            if (!been && level > 0) {
                target.getPersistentData().putBoolean("deepoceanchew", true);
                var maxHealthAttr = target.getAttribute(Attributes.MAX_HEALTH);
                if (maxHealthAttr == null) return;
                var modifierId = MathUtil.UUIDFromString("cutter");
                var attModifier = new AttributeModifier(modifierId, "cutter", -0.75f, AttributeModifier.Operation.MULTIPLY_TOTAL);
                if (maxHealthAttr.hasModifier(attModifier)) return;
                maxHealthAttr.addTransientModifier(attModifier);
            }
        }
    }
}
