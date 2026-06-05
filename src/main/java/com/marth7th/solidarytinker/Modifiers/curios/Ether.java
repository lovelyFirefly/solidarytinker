package com.marth7th.solidarytinker.Modifiers.curios;

import com.marth7th.solidarytinker.util.MathUtil;
import com.marth7th.solidarytinker.util.method.ModifierLevel;
import com.xiaoyue.tinkers_ingenuity.content.library.context.CurioAttributeContext;
import com.xiaoyue.tinkers_ingenuity.generic.XICModifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import top.theillusivec4.curios.api.SlotContext;

import java.util.List;

public class Ether extends XICModifier {
    {
        MinecraftForge.EVENT_BUS.addListener(this::onPlayerTick);
    }

    @Override
    public void addCurioAttribute(IToolStackView curio, SlotContext context, LivingEntity entity, int level, ItemStack stack, CurioAttributeContext attr) {
        attr.map().put(Attributes.MAX_HEALTH, new AttributeModifier(MathUtil.UUIDFromString(this.getId() + "curio"), Attributes.MAX_HEALTH.getDescriptionId(), 50 * level, AttributeModifier.Operation.ADDITION));
    }

    private void onPlayerTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (player.tickCount % 20 != 0) return;
            if (ModifierLevel.curioModifierLevel(player, this.getId()) > 0) {
                List<MobEffect> toRemove = player.getActiveEffects().stream()
                        .map(MobEffectInstance::getEffect)
                        .filter(effect -> effect.getCategory() == MobEffectCategory.HARMFUL)
                        .toList();
                for (MobEffect effect : toRemove) {
                    player.removeEffect(effect);
                    break;
                }
                if (!player.getAbilities().mayfly && !player.getAbilities().flying && !player.isCreative() && !player.isSpectator()){
                    if(!player.getPersistentData().contains("ether_can_fly")){
                        player.getAbilities().flying = true;
                        player.getAbilities().mayfly = true;
                        player.onUpdateAbilities();
                        player.getPersistentData().putBoolean("ether_can_fly",true);
                    }
                }
            }
            else if(!player.isCreative() && !player.isSpectator()){
                if(player.getPersistentData().contains("ether_can_fly")){
                    player.getAbilities().flying = false;
                    player.getAbilities().mayfly = false;
                    player.onUpdateAbilities();
                    player.getPersistentData().remove("ether_can_fly");
                }
            }
        }
    }

    @Override
    public void onCurioUnequip(IToolStackView curio, SlotContext context, LivingEntity entity, int level, ItemStack newStack, ItemStack stack) {
        if (entity instanceof Player player && !player.getAbilities().mayfly && !player.getAbilities().flying && !player.isCreative() && !player.isSpectator()) {
            player.getAbilities().flying = false;
            player.getAbilities().mayfly = false;
        }
    }

    @Override
    public void onCurioEquip(IToolStackView curio, SlotContext context, LivingEntity entity, int level, ItemStack prevStack, ItemStack stack) {
        if (entity instanceof Player player && !player.getAbilities().mayfly && !player.getAbilities().flying && !player.isCreative() && !player.isSpectator()) {
            player.getAbilities().flying = true;
            player.getAbilities().mayfly = true;
        }
    }
}
