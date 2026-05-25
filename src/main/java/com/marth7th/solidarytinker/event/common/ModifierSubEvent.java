package com.marth7th.solidarytinker.event.common;

import com.marth7th.solidarytinker.register.solidarytinkerModifiers;
import com.marth7th.solidarytinker.util.method.ModifierLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import static com.marth7th.solidarytinker.solidarytinker.MOD_ID;

@Mod.EventBusSubscriber(modid = MOD_ID)
public class ModifierSubEvent {
    @SubscribeEvent
    public static void glassCostHeal(LivingHealEvent event) {
        if (event.getEntity() instanceof Player player){
            var level= ModifierLevel.getAllSlotModifierlevel(player, solidarytinkerModifiers.BONE_CHILLING_STATIC_MODIFIER.getId());
            if(level>1){
                event.setAmount(event.getAmount() * 0.4f);
            }
        }
    }
    @SubscribeEvent
    public static void glassHurtPlayer(LivingEvent.LivingTickEvent event){
        if (event.getEntity() instanceof Player player){
            if(player.tickCount%20==0){
                var level= ModifierLevel.getAllSlotModifierlevel(player, solidarytinkerModifiers.BONE_CHILLING_STATIC_MODIFIER.getId());
                if(level>3){
                    player.addEffect(new MobEffectInstance(MobEffects.WITHER,200,0,false,false,true));
                }
                if(level>5){
                    player.invulnerableTime=0;
                    player.hurt(DamageSource.MAGIC,3);
                }
            }
        }
    }
}
