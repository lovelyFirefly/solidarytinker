package com.marth7th.solidarytinker.Modifiers.battle.mme;

import com.hoshino.cti.util.Damage.DamageSourceUtil;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class Detective extends Modifier implements MeleeDamageModifierHook, InventoryTickModifierHook , MeleeHitModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.INVENTORY_TICK,ModifierHooks.MELEE_DAMAGE,ModifierHooks.MELEE_HIT);
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {
        var target=context.getLivingTarget();
        if(target == null||!context.isFullyCharged())return damage;
        if(target.hasEffect(MobEffects.GLOWING)){
            return damage * (1 + (0.3f* modifier.getLevel()));
        }
        return damage;
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        var attacker=context.getAttacker();
        var target=context.getLivingTarget();
        if(target == null||!context.isFullyCharged())return;
        var source= DamageSource.indirectMagic(attacker,attacker);
        target.invulnerableTime=0;
        DamageSourceUtil.hurtWithLevel(target, source,attacker.getMaxHealth() * 0.4f * modifier.getLevel());
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity holder, int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        var tickCount=holder.tickCount;
        if(world.isClientSide)return;
        if(!isCorrectSlot)return;
        if(tickCount%100==0){
            var entityList=holder.level.getEntitiesOfClass(Mob.class,holder.getBoundingBox().inflate(7));
            for(Mob mob:entityList){
                mob.addEffect(new MobEffectInstance(MobEffects.GLOWING,300,0,false,false));
            }
        }
    }
}
