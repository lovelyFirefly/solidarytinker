package com.marth7th.solidarytinker.event.common;

import com.marth7th.solidarytinker.register.solidarytinkerItem;
import com.marth7th.solidarytinker.register.solidarytinkerModifiers;
import com.marth7th.solidarytinker.util.RapierAffixes;
import com.marth7th.solidarytinker.util.ToolDataNBTCache;
import com.marth7th.solidarytinker.util.method.ModifierLevel;
import com.marth7th.solidarytinker.util.method.SearchTools;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.ItemStackedOnOtherEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LootingLevelEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.tools.data.ModifierIds;

import static com.marth7th.solidarytinker.solidarytinker.MOD_ID;

@Mod.EventBusSubscriber(modid = MOD_ID)
public class ModifierSubEvent {
    @SubscribeEvent
    public static void glassCostHeal(LivingHealEvent event) {
        if (event.getEntity() instanceof Player player) {
            var level = ModifierLevel.getAllSlotModifierlevel(player, solidarytinkerModifiers.BONE_CHILLING_STATIC_MODIFIER.getId());
            if (level > 1) {
                event.setAmount(event.getAmount() * 0.4f);
            }
        }
    }

    @SubscribeEvent
    public static void glassHurtPlayer(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (player.tickCount % 20 == 0) {
                var level = ModifierLevel.getAllSlotModifierlevel(player, solidarytinkerModifiers.BONE_CHILLING_STATIC_MODIFIER.getId());
                if (level > 3) {
                    player.addEffect(new MobEffectInstance(MobEffects.WITHER, 200, 0, false, false, true));
                }
                if (level > 5) {
                    player.invulnerableTime = 0;
                    player.hurt(DamageSource.MAGIC, 3);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onItemStacked(ItemStackedOnOtherEvent event) {
        if (event.getClickAction() != ClickAction.SECONDARY) {
            return;
        }
        ItemStack carriedItem = event.getCarriedItem();
        ItemStack stackedOnItem = event.getStackedOnItem();
        Player player = event.getPlayer();
        if(carriedItem.is(SearchTools.findItem("cti:heart_of_africa"))&& stackedOnItem.is(solidarytinkerItem.perception_rapier.get())){
            carriedItem.shrink(1);

            var toolStack= ToolStack.from(stackedOnItem);
            var data=toolStack.getPersistentData();

            var enums=RapierAffixes.values();
            for(RapierAffixes affixes:enums){
                data.remove(affixes.getLocation());
            }
            data.remove(ToolDataNBTCache.INJECT_COUNT);
            if(player.level.isClientSide){
                player.sendSystemMessage(Component.literal("已重置该刺剑的全部属性"));
            }
            event.setCanceled(true);
        }
    }
    @SubscribeEvent
    public static void onLootingLevel(LootingLevelEvent event) {
        var source=event.getDamageSource();
        int currentLoot=event.getLootingLevel();
        if(source!=null&&source.getEntity() instanceof Player player){
            var bhaLevel=ModifierLevel.curioModifierLevel(player,new ModifierId("solidarytinker:bha"));
            if(ModifierLevel.curioModifierLevel(player,new ModifierId("solidarytinker:bha"))>0){
                currentLoot+=bhaLevel * 5;
            }
            event.setLootingLevel(currentLoot);
        }
    }
}
