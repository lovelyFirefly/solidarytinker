package com.marth7th.solidarytinker.Modifiers.battle.common;

import com.marth7th.solidarytinker.config.SolidarytinkerConfig;
import com.marth7th.solidarytinker.extend.superclass.BattleModifier;
import com.marth7th.solidarytinker.Util.DynamicColor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.NamespacedNBT;

import java.util.List;

public class DeepOceanEcho extends BattleModifier {
    public float MaxValue() {
        return SolidarytinkerConfig.iceMaxValue.get().floatValue();
    }
    @Override
    public float staticdamage(IToolStackView tool, int level, ToolAttackContext context, LivingEntity attacker, LivingEntity livingTarget, float baseDamage, float damage) {
        if (attacker instanceof Player player) {
            float a = (Math.max(player.getMaxHealth() * 0.2f, 1) * Math.max(player.getArmorValue() * 0.6f, 1) * Math.max(player.totalExperience * 0.001f, 1)) * 0.5f * level;
            if (livingTarget instanceof Player) {
                return damage * 0f;
            } else return damage + Math.min((a * 0.5f * level), MaxValue());
        }
        return damage;
    }

    @Override
    public boolean havenolevel() {
        return super.havenolevel();
    }

    @Override
    public void arrowhurt(ModifierNBT modifiers, NamespacedNBT persistentData, int level, Projectile projectile, EntityHitResult hit, AbstractArrow arrow, LivingEntity attacker, LivingEntity target) {
        if (attacker instanceof Player player) {
            float a = (Math.max(player.getMaxHealth() * 0.2f, 1) * Math.max(player.getArmorValue() * 0.6f, 1) * Math.max(player.totalExperience * 0.001f, 1)) * 0.5f * level;
            if (target instanceof Player) {

                arrow.setBaseDamage(0);
            } else arrow.setBaseDamage(Math.min((arrow.getBaseDamage() + (a * 0.5 * level)), MaxValue()));
        }
    }

    @Override
    public void addTooltip(IToolStackView tool, ModifierEntry modifier, @Nullable Player player, List<Component> list, TooltipKey key, TooltipFlag tooltipFlag) {
        if (player != null) {
            int level = modifier.getLevel();
            float a = (Math.max(player.getMaxHealth() * 0.2f, 1) * Math.max(player.getArmorValue() * 0.6f, 1) * Math.max(player.totalExperience * 0.001f, 1)) * 0.5f * level;
            list.add(DynamicColor.MAGIC_ICE.buildNameComponent(Component.translatable("text.solidarytinker.deepoceanecho.echo_points").getString(),0,String.valueOf(a),false));
            list.add(DynamicColor.MAGIC_ICE.buildNameComponent(Component.translatable("text.solidarytinker.deepoceanecho.damage_per_echo_point").getString(),0,level * 0.5f + Component.translatable("text.solidarytinker.deepoceanecho.attack_damage").getString(),false));
            list.add(DynamicColor.MAGIC_ICE.buildNameComponent(Component.translatable("text.solidarytinker.deepoceanecho.total_damage_gained").getString(),0,Math.min((level * 0.5f) * a, MaxValue()) + Component.translatable("text.solidarytinker.deepoceanecho.attack_damage").getString(),false));
            list.add(DynamicColor.MAGIC_ICE.buildNameComponent(Component.translatable("text.solidarytinker.deepoceanecho.progress").getString(),0,Component.translatable("text.solidarytinker.deepoceanecho.you_ve_mastered").getString() + level + Component.translatable("text.solidarytinker.deepoceanecho.levels_of_authority").getString(),false));
        }
    }
}
