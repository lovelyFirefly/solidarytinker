package com.marth7th.solidarytinker.Modifiers.curios;

import com.marth7th.solidarytinker.Util.Method.ModifierLevel;
import com.xiaoyue.tinkers_ingenuity.generic.XICModifier;
import com.xiaoyue.tinkers_ingenuity.utils.ToolUtils;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;

import java.util.ArrayList;

public class CleanCurio extends XICModifier {
    {
        MinecraftForge.EVENT_BUS.addListener(this::AddMobEffect);
        MinecraftForge.EVENT_BUS.addListener(this::onPlayerTick);
    }

    private void onPlayerTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.getActiveEffects().isEmpty()) return;
        // Removal can mutate the effect map and invoke other mods. Snapshot harmful effects only.
        ArrayList<MobEffect> harmful = null;
        for (MobEffectInstance instance : player.getActiveEffects()) {
            MobEffect effect = instance.getEffect();
            if (effect.getCategory() != MobEffectCategory.HARMFUL) continue;
            if (harmful == null) {
                if (ModifierLevel.curioModifierLevel(player, getId()) <= 0) return;
                harmful = new ArrayList<>();
            }
            harmful.add(effect);
        }
        if (harmful != null) for (MobEffect effect : harmful) player.removeEffect(effect);
    }

    private void AddMobEffect(MobEffectEvent.Applicable event) {
        if (!(event.getEntity() instanceof Player player) || event.getEffectInstance().getEffect().isBeneficial()) return;
        for (ItemStack stack : ToolUtils.Curios.getStacks(player)) {
            if (ModifierUtil.getModifierLevel(stack, getId()) > 0) {
                event.setResult(Event.Result.DENY);
                return;
            }
        }
    }
}
