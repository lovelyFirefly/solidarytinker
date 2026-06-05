package com.marth7th.solidarytinker.Modifiers.battle.mme;

import com.marth7th.solidarytinker.entity.Any.SpecialFireBall;
import com.marth7th.solidarytinker.solidarytinker;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.phys.Vec3;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class StarTec extends Modifier implements MeleeDamageModifierHook{

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_DAMAGE);
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {
        var attacker = context.getAttacker();
        var target = context.getLivingTarget();

        if (target == null || attacker.level.isClientSide) return damage;

        if(!context.isFullyCharged())return damage;

        if(!MikaKeyCache.checkAndCostCommon(tool))return damage;

        for(int i=0;i<3;i++){
            RandomSource random = attacker.level.random;
            var offsetX = (random.nextFloat() * 10f) - 5f;
            var offsetZ = (random.nextFloat() * 10f) - 5f;
            var fireball = new SpecialFireBall(attacker.level, attacker, 0, 0, 0, damage * 1.5f * modifier.getLevel());
            fireball.setNoGravity(true);
            fireball.setPos(target.getX() + offsetX, target.getY() + 6f, target.getZ() + offsetZ);

            Vec3 targetPos = target.position().add(0, target.getBbHeight() * 0.5, 0);
            Vec3 motion = targetPos.subtract(fireball.position());

            float speed = 0.94f;
            fireball.setDeltaMovement(motion.normalize().scale(speed));

            attacker.level.addFreshEntity(fireball);
        }
        return damage;
    }
}
