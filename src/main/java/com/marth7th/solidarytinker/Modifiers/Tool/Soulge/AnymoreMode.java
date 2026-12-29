package com.marth7th.solidarytinker.Modifiers.Tool.Soulge;

import com.hoshino.cti.util.Damage.DamageSourceUtil;

import com.marth7th.solidarytinker.register.SolidarytinkerModifiers;
import com.marth7th.solidarytinker.register.SolidarytinkerToolstats;
import com.marth7th.solidarytinker.tools.tinkeritem.Soulge.SoulGe;
import com.marth7th.solidarytinker.tools.tinkeritem.Soulge.SoulgeFuel;
import com.marth7th.solidarytinker.tools.tinkeritem.Soulge.SoulgeHelper;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.capability.fluid.ToolTankHelper;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

public class AnymoreMode extends NoLevelsModifier implements MeleeDamageModifierHook, ToolStatsModifierHook , MeleeHitModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addModule(ToolTankHelper.TANK_HANDLER);
        hookBuilder.addHook(this, ModifierHooks.MELEE_DAMAGE, ModifierHooks.TOOL_STATS,ModifierHooks.MELEE_HIT);
    }

    private static int getTemperatureRiseTick(IToolStackView view) {
        return view.getPersistentData().getInt(SoulGe.TEMPERATURE_RISE_TICK);
    }

    @Override
    public int getPriority() {
        return 105;
    }


    @Override
    public float getMeleeDamage(@NotNull IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float baseDamage, float damage) {

        if (!(context.getLivingTarget() instanceof Mob mob)) return damage;
        if (!(context.getAttacker() instanceof Player player)) return damage;

        double attackSpeed=Math.min (10f,tool.getStats().get(ToolStats.ATTACK_SPEED));
        var attribute=player.getAttribute(Attributes.ATTACK_SPEED);
        if(attribute!=null){
            attackSpeed=Math.min(10f,attribute.getValue());
        }

        var attackFrequency=Math.max(tool.getStats().get(SolidarytinkerToolstats.ATTACK_FREQUENCY),1);
        float finalDamageMultiple=(float)attackSpeed/(20f/attackFrequency);
        if (!SoulgeHelper.isTorrentMode(tool)) damage*=finalDamageMultiple;
        if(!SoulgeHelper.isSingleMode(tool))return damage;

        if(context.getLivingTarget() instanceof TargetDummyEntity)return damage;

        int tmpTick = getTemperatureRiseTick(tool);

        var fluidStack = ToolTankHelper.TANK_HELPER.getFluid(tool);
        var fluid = fluidStack.getFluid();

        float fuelDamageScale = 1;
        boolean isMagic = false;
        boolean hasExtraBurnModifier = tool.getModifierLevel(SolidarytinkerModifiers.EXTRA_BURN_STATIC_MODIFIER.getId()) > 0;
        boolean hasCorrectFluid = false;
        boolean hasEnoughFluid = false;

        float commonSecond = 1.15f;
        float commonThird = 1.35f;

        int overloadFuelScale = 1;
        float overloadDamageScale = 1;
        if (tool.getModifierLevel(SolidarytinkerModifiers.OVERLOAD_BURN_STATIC_MODIFIER.getId()) > 0) {
            overloadFuelScale = SoulgeHelper.getExtraBurnScale(tool);
        }

        if (hasExtraBurnModifier) {
            var array = SoulgeFuel.values();
            for (SoulgeFuel fuel : array) {
                if (SoulgeFuel.LiquidMagic.getFluid().equals(fluid)) {
                    isMagic = true;
                }
                if (fuel.getFluid().equals(fluid)) {
                    fuelDamageScale = fuel.getScale();
                    hasCorrectFluid = true;
                    break;
                }
            }
            if (fluidStack.getAmount() >= 10f) {
                hasEnoughFluid = true;
            }
            if (isMagic) {
                DamageSourceUtil.hurtWithLevel(mob, DamageSource.indirectMagic(player, player), damage * 0.25f);
            }
            if (hasCorrectFluid && hasEnoughFluid) {
                fluidStack.shrink(10 * overloadFuelScale);
                ToolTankHelper.TANK_HELPER.setFluid(tool, fluidStack);
                commonThird = 2.5f;
                commonSecond = 1.5f;
                if (tool.getModifierLevel(SolidarytinkerModifiers.OVERLOAD_BURN_STATIC_MODIFIER.getId()) > 0) {
                    overloadFuelScale = SoulgeHelper.getExtraBurnScale(tool);
                    overloadDamageScale = (float) 1+(overloadFuelScale/25f);
                }
            }
        }
        if (tmpTick > 32) {
            return damage * commonThird * fuelDamageScale * overloadDamageScale;
        }
        if (tmpTick > 12) {
            return damage * commonSecond * fuelDamageScale * overloadDamageScale;
        }
        return damage * fuelDamageScale * overloadDamageScale;
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        ToolTankHelper.CAPACITY_STAT.add(builder, 40000);
    }

    @Override
    public float beforeMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damage, float baseKnockback, float knockback) {
        return 0;
    }
}
