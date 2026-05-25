package com.marth7th.solidarytinker.shelf.damagesource;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.entity.LivingEntity;

public class STDamageSource {

    public static final DamageSource MercuryPoisoning = new DamageSource("mercurypoisoning").bypassArmor().bypassMagic();

    public static DamageSource tinker(LivingEntity entity) {
        return new EntityDamageSource("tinker", entity).bypassArmor().bypassMagic().bypassEnchantments();
    }
    public static final DamageSource blade = new DamageSource("blade").bypassArmor().bypassMagic().setMagic();

}
