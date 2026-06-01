package com.marth7th.solidarytinker.Modifiers.curios;

import com.marth7th.solidarytinker.util.method.ModifierLevel;
import com.xiaoyue.tinkers_ingenuity.generic.XICModifier;
import com.xiaoyue.tinkers_ingenuity.utils.ToolUtils;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import top.theillusivec4.curios.api.SlotContext;

import java.util.Collection;
import java.util.List;

public class CleanCurio extends XICModifier {
    {
        MinecraftForge.EVENT_BUS.addListener(this::AddMobEffect);
        MinecraftForge.EVENT_BUS.addListener(this::onPlayerTick);
    }

    private void onPlayerTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (ModifierLevel.curioModifierLevel(player, this.getId()) > 0) {
                List<MobEffect> toRemove = player.getActiveEffects().stream()
                        .map(MobEffectInstance::getEffect)
                        .filter(effect -> effect.getCategory() == MobEffectCategory.HARMFUL)
                        .toList();
                for (MobEffect effect : toRemove) {
                    player.removeEffect(effect);
                }
            }
        }
    }

    private void AddMobEffect(MobEffectEvent.Applicable event) {
        if (event.getEntity() instanceof Player player) {
            List<ItemStack> curio = ToolUtils.Curios.getStacks(player);
            for (ItemStack curios : curio) {
                if (ModifierUtil.getModifierLevel(curios, this.getId()) > 0 && !event.getEffectInstance().getEffect().isBeneficial()) {
                    event.setResult(Event.Result.DENY);
                }
            }
        }
    }

}
