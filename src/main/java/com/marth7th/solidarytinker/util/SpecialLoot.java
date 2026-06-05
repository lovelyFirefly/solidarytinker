package com.marth7th.solidarytinker.util;

import com.github.alexthe666.iceandfire.entity.EntityFireDragon;
import com.github.alexthe666.iceandfire.entity.EntityIceDragon;
import com.github.alexthe666.iceandfire.entity.EntityLightningDragon;
import com.marth7th.solidarytinker.tools.tinkeritem.Rapier.DragonRewardCategory;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class SpecialLoot {
    public static void runSpecialKill(LivingEntity target, Player attacker){
        if(target instanceof Player)return;
        if(target instanceof TargetDummyEntity)return;
        if(target instanceof EnderDragon enderDragon){
            enderDragon.hurt(DamageSource.playerAttack(attacker).bypassArmor().bypassMagic(), 2147483647);
            return;
        }
        if(target instanceof Slime slime){
            if(slime.getSize()==1){
                target.die(DamageSource.playerAttack(attacker));
                target.discard();
            }
            else return;
        }
        var level=attacker.level;
        if(target instanceof EntityIceDragon){
            generateLoot(level,target.getOnPos(), DragonRewardCategory.ice);
        }
        if(target instanceof EntityFireDragon){
            generateLoot(level,target.getOnPos(),DragonRewardCategory.fire);
        }
        if(target instanceof EntityLightningDragon){
            generateLoot(level,target.getOnPos(),DragonRewardCategory.lightning);
        }
        target.die(DamageSource.playerAttack(attacker));
        target.discard();
    }
    public static void generateLoot(Level level, BlockPos pos, DragonRewardCategory category){
        for(RandomReward reward: category.getReward()){
            ItemStack stack = reward.roll(level.getRandom());
            ItemEntity itemEntity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
            itemEntity.setDeltaMovement(level.random.nextGaussian() * 0.05D, 0.2D, level.random.nextGaussian() * 0.05D);
            level.addFreshEntity(itemEntity);
        }
    }
}
