package com.marth7th.solidarytinker.Modifiers.Tool.Soulge;

import com.hoshino.cti.util.Damage.DamageSourceUtil;

import com.marth7th.solidarytinker.register.SolidarytinkerModifiers;
import com.marth7th.solidarytinker.tools.tinkeritem.Soulge.SoulgeHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.definition.module.ToolHooks;
import slimeknights.tconstruct.library.tools.helper.ModifierLootingHandler;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.DoubleSupplier;

import static slimeknights.tconstruct.library.tools.helper.ToolAttackUtil.dealDefaultDamage;
import static slimeknights.tconstruct.library.tools.helper.ToolAttackUtil.getAttributeAttackDamage;

public class SoulgeAttackUtil {
    @Nullable
    private static LivingEntity getLivingEntity(Entity entity) {
        if (entity instanceof PartEntity<?> part) {
            entity = part.getParent();
        }
        return entity instanceof LivingEntity living ? living : null;
    }
    public static boolean runAttack(IToolStackView tool,LivingEntity attacker,LivingEntity target,float initialDamage,DamageSource source){
       return attackEntity(tool,attacker,InteractionHand.MAIN_HAND,target,()->1, initialDamage,source);
    }
    private static boolean attackEntity(IToolStackView tool, LivingEntity attackerLiving, InteractionHand hand, Entity targetEntity, DoubleSupplier cooldownFunction, float initialDamage, DamageSource source) {
        if (tool.isBroken()) {
            return false;
        }
        if (attackerLiving.level.isClientSide || !targetEntity.isAttackable() || targetEntity.skipAttackInteraction(attackerLiving)) {
            return true;
        }
        LivingEntity targetLiving = getLivingEntity(targetEntity);
        Player attackerPlayer = null;
        if (attackerLiving instanceof Player player) {
            attackerPlayer = player;
        }
        float damage = getAttributeAttackDamage(tool, attackerLiving, EquipmentSlot.MAINHAND)+initialDamage;
        float cooldown = (float)cooldownFunction.getAsDouble();
        boolean fullyCharged = cooldown > 0.9f;
        boolean isCritical = fullyCharged && attackerLiving.fallDistance > 0.0F && !attackerLiving.isOnGround() && !attackerLiving.onClimbable()
                && !attackerLiving.isInWater() && !attackerLiving.hasEffect(MobEffects.BLINDNESS)
                && !attackerLiving.isPassenger() && targetLiving != null && !attackerLiving.isSprinting();
        ToolAttackContext context = new ToolAttackContext(attackerLiving, attackerPlayer, hand, EquipmentSlot.MAINHAND, targetEntity, targetLiving, isCritical, cooldown, false);
        float baseDamage = damage;
        List<ModifierEntry> modifiers = tool.getModifierList();
        for (ModifierEntry entry : modifiers) {
            damage = entry.getHook(ModifierHooks.MELEE_DAMAGE).getMeleeDamage(tool, entry, context, baseDamage, damage);
        }
        if (damage <= 0) {
            return true;
        }
        int treadLevel=tool.getModifierLevel(SolidarytinkerModifiers.TREADING_THE_WAVES.getId());
        float scale = switch (treadLevel) {
            case 0 -> 1f;
            case 1 -> 1.1f;
            case 2 -> 1.25f;
            default -> 1.6f;
        };
        if(treadLevel>0&& SoulgeHelper.isTorrentMode(tool)){
            damage*=scale;
        }
        SoundEvent sound;
        if (attackerLiving.isSprinting() && fullyCharged) {
            sound = SoundEvents.PLAYER_ATTACK_KNOCKBACK;

        } else if (fullyCharged) {
            sound = SoundEvents.PLAYER_ATTACK_STRONG;
        } else {
            sound = SoundEvents.PLAYER_ATTACK_WEAK;
        }
        float criticalModifier = isCritical ? 1.5f : 1.0f;
        if (attackerPlayer != null) {
            CriticalHitEvent hitResult = ForgeHooks.getCriticalHit(attackerPlayer, targetEntity, isCritical, isCritical ? 1.5F : 1.0F);
            isCritical = hitResult != null;
            if (isCritical) {
                criticalModifier = hitResult.getDamageModifier();
            }
        }
        if (isCritical) {
            damage *= criticalModifier;
        }
        boolean isMagic = damage > baseDamage;
        if (cooldown < 1) {
            damage *= (0.2f + cooldown * cooldown * 0.8f);
        }
        float oldHealth = 0.0F;
        if (targetLiving != null) {
            oldHealth = targetLiving.getHealth();
        }
        for (ModifierEntry entry : modifiers) {
            entry.getHook(ModifierHooks.MELEE_HIT).beforeMeleeHit(tool, entry, context, damage, 0, 0);
        }
        ModifierLootingHandler.setLootingSlot(attackerLiving, EquipmentSlot.MAINHAND);
        boolean didHit;
        if (false) {
            didHit = dealDefaultDamage(attackerLiving, targetEntity, damage);
        } else {
            didHit = dealDamage(tool,context,damage,source);
        }
        ModifierLootingHandler.setLootingSlot(attackerLiving, EquipmentSlot.MAINHAND);
        if (!didHit) {
            if (!false) {
                attackerLiving.level.playSound(null, attackerLiving.getX(), attackerLiving.getY(), attackerLiving.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, attackerLiving.getSoundSource(), 1.0F, 1.0F);
            }
            for (ModifierEntry entry : modifiers) {
                entry.getHook(ModifierHooks.MELEE_HIT).failedMeleeHit(tool, entry, context, damage);
            }

            return !false;
        }
        float damageDealt = damage;
        if (targetLiving != null) {
            damageDealt = oldHealth - targetLiving.getHealth();
        }
        if (targetEntity.hurtMarked && targetEntity instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(targetEntity));
            targetEntity.hurtMarked = false;
        }
        if (attackerPlayer != null) {
            if (isCritical) {
                sound = SoundEvents.PLAYER_ATTACK_CRIT;
                attackerPlayer.crit(targetEntity);
            }
            if (isMagic) {
                attackerPlayer.magicCrit(targetEntity);
            }
            attackerLiving.level.playSound(null, attackerLiving.getX(), attackerLiving.getY(), attackerLiving.getZ(), sound, attackerLiving.getSoundSource(), 1.0F, 1.0F);
        }
        if (damageDealt > 2.0F && attackerLiving.level instanceof ServerLevel server) {
            int particleCount = Math.min((int)(damageDealt * 0.5f),5);
            server.sendParticles(ParticleTypes.DAMAGE_INDICATOR, targetEntity.getX(), targetEntity.getY(0.5), targetEntity.getZ(), particleCount, 0.1, 0, 0.1, 0.2);
        }
        attackerLiving.setLastHurtMob(targetEntity);
        if (targetLiving != null) {
            EnchantmentHelper.doPostHurtEffects(targetLiving, attackerLiving);
        }
        for (ModifierEntry entry : modifiers) {
            entry.getHook(ModifierHooks.MELEE_HIT).afterMeleeHit(tool, entry, context, damageDealt);
        }

        float speed = tool.getStats().get(ToolStats.ATTACK_SPEED);
        int time = Math.round(20f / speed);
        if (time < targetEntity.invulnerableTime) {
            targetEntity.invulnerableTime = (targetEntity.invulnerableTime + time) / 2;
        }

        if (attackerPlayer != null) {
            if (targetLiving != null) {
                if (!attackerLiving.level.isClientSide && !false) {
                    ItemStack held = attackerLiving.getItemBySlot(EquipmentSlot.MAINHAND);
                    if (!held.isEmpty()) {
                        held.hurtEnemy(targetLiving, attackerPlayer);
                    }
                }
                attackerPlayer.awardStat(Stats.DAMAGE_DEALT, Math.round(damageDealt * 10.0F));
            }
            attackerPlayer.causeFoodExhaustion(0.1F);
            if (!false) {
                attackerPlayer.awardStat(Stats.ITEM_USED.get(tool.getItem()));
            }
        }
        if (!tool.hasTag(TinkerTags.Items.UNARMED)) {
            int durabilityLost = targetLiving != null ? 1 : 0;
            if (!tool.hasTag(TinkerTags.Items.MELEE_PRIMARY)) {
                durabilityLost *= 2;
            }
            ToolDamageUtil.damageAnimated(tool, durabilityLost, attackerLiving);
        }
        return true;
    }
    private static boolean dealDamage(IToolStackView tool, ToolAttackContext context, float damage, DamageSource source) {
        var attacker = context.getAttacker();
        Entity target = context.getTarget();
        if (!target.isAttackable() || target.skipAttackInteraction(attacker)) {
            return false;
        }
        boolean hit = DamageSourceUtil.hurtWithLevel(target, source, damage);
        if (hit) {
            tool.getHook(ToolHooks.MELEE_HIT).afterMeleeHit(tool, context, damage);
        }
        return hit;
    }
}
