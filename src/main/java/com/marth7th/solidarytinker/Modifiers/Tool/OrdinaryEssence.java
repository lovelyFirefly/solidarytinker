package com.marth7th.solidarytinker.Modifiers.Tool;

import com.hoshino.cti.util.Damage.DamageSourceUtil;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityFireDragon;
import com.github.alexthe666.iceandfire.entity.EntityIceDragon;
import com.github.alexthe666.iceandfire.entity.EntityLightningDragon;
import com.marth7th.solidarytinker.shelf.damagesource.STDamageSource;
import com.marth7th.solidarytinker.Util.MathUtil;
import com.marth7th.solidarytinker.Util.SpecialLoot;
import com.marth7th.solidarytinker.tools.tinkeritem.Rapier.DragonRewardCategory;
import com.marth7th.solidarytinker.tools.tinkeritem.Rapier.ToolDataNBTCache;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.common.ForgeMod;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.AttributesModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

public class OrdinaryEssence extends NoLevelsModifier implements MeleeHitModifierHook , MeleeDamageModifierHook , ToolStatsModifierHook , AttributesModifierHook {
    private static final Map<UUID, Float> ATTACK_DAMAGE_CACHE = new ConcurrentHashMap<>();
    @Override
    public int getPriority() {
        return 98;
    }

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT,ModifierHooks.MELEE_DAMAGE,ModifierHooks.TOOL_STATS,ModifierHooks.ATTRIBUTES);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        var data = tool.getPersistentData();
        var target = context.getLivingTarget();
        var attacker = context.getPlayerAttacker();
        if (target == null || attacker == null) return;
        Float boxedDamage = ATTACK_DAMAGE_CACHE.remove(attacker.getUUID());
        float cachedDamage = (boxedDamage != null) ? boxedDamage : 0.0f;
        if (context.isFullyCharged()) {
            int currentCooldown = data.getInt(ToolDataNBTCache.COOL_DOWN);
            if (currentCooldown == 1) {
                data.putInt(ToolDataNBTCache.COOL_DOWN, 0);
            } else {
                data.putInt(ToolDataNBTCache.COOL_DOWN, currentCooldown - 2);
            }
        }
        if (cachedDamage>0) {
            var extra_p = ToolDataNBTCache.getStatExtra_p(tool);
            var extra_d = ToolDataNBTCache.getStatExtra_d(tool);
            float extraFinalD = cachedDamage * (1 + extra_d);
            var randomSource = attacker.getRandom();
            float seed = randomSource.nextFloat();
            if (extra_p > 0 && seed < extra_p&&context.isFullyCharged()) {
                target.invulnerableTime = 0;
                DamageSourceUtil.hurtWithLevel(target, STDamageSource.extraRapier(attacker), extraFinalD);
                if (attacker.level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.FIREWORK, target.getX(), target.getY() + target.getBbHeight(), target.getZ(), 15, 0.25, 0.5, 0.25, 0.25);
                }
            }
        }
        var killLine = ToolDataNBTCache.getInstantKill(tool);
        if (killLine > 0 && target.getHealth() < target.getMaxHealth() * killLine) {
            SpecialLoot.runSpecialKill(target, attacker);
        }
    }

    @Override
    public void failedMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageAttempted) {
        var attacker=context.getPlayerAttacker();
        var target=context.getLivingTarget();
        if(attacker==null||target==null)return;
        var killLine = ToolDataNBTCache.getInstantKill(tool);
        if (killLine > 0 && target.getHealth() < target.getMaxHealth() * killLine) {
            if(attacker.isCrouching()){
                if(target instanceof EntityDragonBase dragonBase){
                    int lastDeathStage = Math.min(dragonBase.getAgeInDays() / 5, 25);
                    if (dragonBase.getDeathStage() < lastDeathStage / 2) {
                        SpecialLoot.runSpecialKill(target, attacker);
                    }
                }
            }
        }
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {
        var target=context.getLivingTarget();
        var attacker=context.getPlayerAttacker();
        if(target==null||attacker==null)return damage;

        var damage1=ToolDataNBTCache.getDamage1(tool);
        var damage2=ToolDataNBTCache.getDamage2(tool);

        var finalDamage=(damage+damage1+baseDamage * (1+damage2));
        ATTACK_DAMAGE_CACHE.put(attacker.getUUID(), finalDamage);
        var vp=ToolDataNBTCache.getVP(tool);
        if(context.isFullyCharged()&&vp>0){
            attacker.heal(attacker.getMaxHealth() * vp);
        }
        return finalDamage;
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        var baseStat=ToolDataNBTCache.getStatDamage1(context);
        var multipleStat=ToolDataNBTCache.getStatDamage2(context);
        if(baseStat>0){
            ToolStats.ATTACK_DAMAGE.add(builder,baseStat);
        }
        if(multipleStat>0){
            ToolStats.ATTACK_DAMAGE.multiply(builder,1+multipleStat);
        }
    }

    @Override
    public void addAttributes(IToolStackView tool, ModifierEntry modifier, EquipmentSlot slot, BiConsumer<Attribute, AttributeModifier> consumer) {
        var attModifier=new AttributeModifier(MathUtil.UUIDFromSlot(slot,this.getId()), ForgeMod.REACH_DISTANCE.get().getDescriptionId(), 4, AttributeModifier.Operation.ADDITION);
        consumer.accept(ForgeMod.REACH_DISTANCE.get(),attModifier);
    }
}
