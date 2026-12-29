package com.marth7th.solidarytinker.Util;

import com.github.alexthe666.iceandfire.entity.EntityFireDragon;
import com.github.alexthe666.iceandfire.entity.EntityIceDragon;
import com.github.alexthe666.iceandfire.entity.EntityLightningDragon;
import com.hoshino.cti.util.Damage.DamageSourceUtil;
import com.hoshino.cti.util.EntityUtil;
import com.marth7th.solidarytinker.tools.tinkeritem.Rapier.DragonRewardCategory;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SpecialLoot {
    public static void runSpecialKill(LivingEntity target, Player attacker){
        var level=attacker.level;
        var source = DamageSourceUtil.copyWithDamageLevel(DamageSource.playerAttack(attacker), DamageSourceUtil.UNMITIGATED_LEVEL);
        target.invulnerableTime=0;
        if(attacker.isCrouching()){
            if(target instanceof EntityIceDragon){
                generateLoot(level,target.getOnPos(), DragonRewardCategory.ice,source,target);
                return;
            }
            if(target instanceof EntityFireDragon){
                generateLoot(level,target.getOnPos(),DragonRewardCategory.fire,source,target);
                return;
            }
            if(target instanceof EntityLightningDragon){
                generateLoot(level,target.getOnPos(),DragonRewardCategory.lightning,source,target);
                return;
            }
        }
        if(target instanceof Player)return;
        if(target instanceof TargetDummyEntity)return;
        if(target.isDeadOrDying())return;
        if(!target.isAlive())return;
        EntityUtil.constantKill(target, source);
    }
    public static void generateLoot(Level level, BlockPos pos, DragonRewardCategory category,DamageSource source,LivingEntity target){
        target.die(source);
        target.discard();
        for(RandomReward reward: category.getReward()){
            ItemStack stack = reward.roll(level.getRandom());
            ItemEntity itemEntity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
            itemEntity.setDeltaMovement(level.random.nextGaussian() * 0.05D, 0.2D, level.random.nextGaussian() * 0.05D);
            level.addFreshEntity(itemEntity);
        }
    }
}
