package com.marth7th.solidarytinker.mixins;

import com.xiaoyue.tinkers_ingenuity.content.library.context.ArrowImpactContext;
import com.xiaoyue.tinkers_ingenuity.content.library.tools.IngenuityHooks;
import com.xiaoyue.tinkers_ingenuity.content.library.tools.TIToolStats;
import com.xiaoyue.tinkers_ingenuity.events.CurioHookHandler;
import com.xiaoyue.tinkers_ingenuity.generic.Interface.curio.CurioAddonHook;
import com.xiaoyue.tinkers_ingenuity.utils.ToolUtils;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.hook.build.ConditionalStatModifierHook;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

@Mixin(value = CurioHookHandler.class,remap = false)
public abstract class TinkerCurioArrowFix {
    @Unique
    private static CurioAddonHook addon(ModifierEntry entry) {
        return entry.getHook(IngenuityHooks.CURIO_ADDON_HOOK);
    }

    /**
     * @author
     * @reason
     */
    @SubscribeEvent
    @Overwrite
    public static void onShootArrow(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        if (entity instanceof AbstractArrow arrow) {
            Entity owner = arrow.getOwner();
            if (owner instanceof LivingEntity shooter && shooter.isAlive()) {

                final double[] totalDamageBonus = {0.0};
                ToolUtils.Curios.getStacks(shooter).forEach((stack) -> {
                    if (!stack.isEmpty() && stack.getItem() instanceof IModifiable) {
                        try {
                            ToolStack curio = ToolStack.from(stack);
                            if (!curio.getModifierList().isEmpty()) {
                                curio.getModifierList().forEach((e) -> {
                                    float arrow_damage = ConditionalStatModifierHook.getModifiedStat(curio, shooter, TIToolStats.ARROW_DAMAGE);
                                    totalDamageBonus[0] += arrow_damage;
                                    addon(e).onCurioShootArrow(curio, shooter, arrow, e.getLevel());
                                });
                            }
                        } catch (Exception ignored) {

                        }
                    }
                });

                if (totalDamageBonus[0] > 0.0) {
                    double baseDamage = arrow.getBaseDamage();
                    arrow.setBaseDamage(baseDamage * (1.0 + totalDamageBonus[0]));
                }
            }
        }
    }
    /**
     * @author
     * @reason
     */
    @SubscribeEvent
    @Overwrite
    public static void onArrowHit(ProjectileImpactEvent event) {
        Projectile projectile = event.getProjectile();
        if (projectile instanceof AbstractArrow arrow) {
            Entity owner = arrow.getOwner();
            if (owner instanceof LivingEntity shooter && shooter.isAlive()) {
                ToolUtils.Curios.getStacks(shooter).forEach((stack) -> {
                    if (!stack.isEmpty() && stack.getItem() instanceof IModifiable) {
                        try {
                            ToolStack curio = ToolStack.from(stack);
                            if (!curio.getModifierList().isEmpty()) {
                                curio.getModifierList().forEach((e) ->
                                        addon(e).onCurioArrowHit(curio, shooter, new ArrowImpactContext(event, arrow), e.getLevel())
                                );
                            }
                        } catch (Exception ignored) {
                        }
                    }
                });
            }
        }
    }
}
