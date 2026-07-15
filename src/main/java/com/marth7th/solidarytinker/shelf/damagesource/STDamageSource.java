package com.marth7th.solidarytinker.shelf.damagesource;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.entity.LivingEntity;

public class STDamageSource {

    public static final DamageSource MercuryPoisoning = new DamageSource("mercurypoisoning").bypassArmor().bypassMagic();

    public static DamageSource tinker(LivingEntity entity) {
        return new EntityDamageSource("tinker", entity).bypassArmor().bypassMagic().bypassEnchantments().bypassInvul();
    }
    public static final DamageSource blade = new DamageSource("blade").bypassArmor().bypassMagic().setMagic();
    public static DamageSource blade(LivingEntity entity) {
        return new EntityDamageSource("blade", entity).bypassArmor().bypassMagic().setMagic();
    }

    public static DamageSource extraRapier(LivingEntity entity) {
        return new EntityDamageSource("extra_rapier", entity).bypassArmor();
    }
    public static DamageSource rapier(LivingEntity entity) {
        return new EntityDamageSource("rapier", entity).bypassArmor();
    }
    public static DamageSource mikaFireBall(LivingEntity entity) {
        return new EntityDamageSource("mika_fire_ball", entity).bypassArmor();
    }
    public static DamageSource mikaSword(LivingEntity entity) {
        return new EntityDamageSource("mika_sword", entity).bypassArmor();
    }

}
