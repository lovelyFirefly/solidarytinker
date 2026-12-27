package com.marth7th.solidarytinker.Items;

import com.hoshino.cti.util.DynamicColorEnum;
import com.marth7th.solidarytinker.Util.Compound.DynamicComponentUtil;
import com.marth7th.solidarytinker.Util.Method.SearchTools;
import com.marth7th.solidarytinker.register.SolidarytinkerTab;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ChargedBread extends Item {
    public ChargedBread() {
        super(new Properties().food(new FoodProperties.Builder()
                        .alwaysEat()
                        .nutrition(16)
                        .saturationMod(20)
                        .meat()
                                .effect(()-> new MobEffectInstance(MobEffects.DAMAGE_BOOST,8000,3) ,0.8F)
                                .effect(()-> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,2000,2) ,1F)
                        .build()
                ).tab(SolidarytinkerTab.MATERIALS).stacksTo(64)
        );
    }

    @Override
    public Component getName(ItemStack pStack) {
        return DynamicComponentUtil.scrollColorfulText.getColorfulText(Component.translatable("text.solidarytinker.chargedbread.charged_bread").getString(),null,new int[]{0xd7d4ff,0xe0fff8,0xf785ff},20,30,false);
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        if (pLevel != null && pLevel.isClientSide) {
            if (Screen.hasAltDown()) {
                pTooltipComponents.add(Component.translatable("text.solidarytinker.chargedbread.restores_30_of_max").withStyle(style -> style.withColor(0xbdb8ff)));
                pTooltipComponents.add(Component.translatable("text.solidarytinker.chargedbread.too_lazy_to_finish").withStyle(style -> style.withColor(0xfbf948)));
                pTooltipComponents.add(Component.translatable("text.solidarytinker.chargedbread.oh_and_it_makes").withStyle(style -> style.withColor(0xfbf948)));
                pTooltipComponents.add(Component.translatable("text.solidarytinker.chargedbread.definitely_bad_might_not").withStyle(style -> style.withColor(0xfbf948)));
            } else pTooltipComponents.addAll(
                    List.of(Component.translatable("text.solidarytinker.chargedbread.a_supercharged_loaf_packed").withStyle(style -> style.withColor(0xbdb8ff)),
                            Component.translatable("text.solidarytinker.chargedbread.idea_from_cti_group").withStyle(style -> style.withColor(0x70ffef)),
                            Component.translatable("text.solidarytinker.chargedbread.hold_alt_for_an").withStyle(style -> style.withColor(0xfaff97)))
                    );
        }
        super.appendHoverText(pStack, pLevel, pTooltipComponents, pIsAdvanced);
    }
    @Override
    public @NotNull ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = entity.eat(level, stack);
        entity.setAbsorptionAmount(Math.min(entity.getMaxHealth() * 2f, entity.getAbsorptionAmount() + entity.getMaxHealth() * 0.2f));
        entity.heal(entity.getMaxHealth() * 0.3f);

        List<MobEffect> toRemove = entity.getActiveEffects().stream()
                .map(MobEffectInstance::getEffect)
                .filter(effect -> effect.getCategory() != MobEffectCategory.BENEFICIAL)
                .toList();
        for (MobEffect effect : toRemove) {
            entity.removeEffect(effect);
        }

        Item f8fq = SearchTools.findItem("lightmanscurrency:coin_copper");
        Item tomato = SearchTools.findItem("farmersdelight:tomato");
        Item select = entity.level.random.nextBoolean() ? f8fq : tomato;
        for (int i = 0; i < 8; i++) {
            var raX=entity.getX()+((entity.level.random.nextDouble()-0.5f) * 3.5);
            var raZ=entity.getZ()+((entity.level.random.nextDouble()-0.5f) * 3.5);
            ItemStack singleStack = new ItemStack(select, 1);
            ItemEntity itemEntity = new ItemEntity(level, raX, entity.getY() + (double) entity.getEyeHeight() * 0.5, raZ, singleStack);
            double vx = (entity.level.random.nextDouble() - 0.5);
            double vy = 0.6 + entity.level.random.nextDouble() * 0.2;
            double vz = (entity.level.random.nextDouble() - 0.5);

            itemEntity.setDeltaMovement(vx, vy, vz);
            level.addFreshEntity(itemEntity);
        }

        return result;
    }
}
