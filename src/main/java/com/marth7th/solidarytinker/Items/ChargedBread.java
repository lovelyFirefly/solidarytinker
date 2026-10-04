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
        return DynamicComponentUtil.scrollColorfulText.getColorfulText("充能™面包",null,new int[]{0xd7d4ff,0xe0fff8,0xf785ff},20,30,false);
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        if (pLevel != null && pLevel.isClientSide) {
            if (Screen.hasAltDown()) {
                pTooltipComponents.add(Component.literal("吃完恢复30%最大生命,给予20%最大生命的伤害吸收,并且清除所有的负面和中性药水效果,并且额外附赠超长力量效果和中等时长抗性提升").withStyle(style -> style.withColor(0xbdb8ff)));
                pTooltipComponents.add(Component.literal("懒得拢了,自己拖到进度条末尾,都差球不多").withStyle(style -> style.withColor(0xfbf948)));
                pTooltipComponents.add(Component.literal("哦对了,吃完会变顺,还会给8分钱").withStyle(style -> style.withColor(0xfbf948)));
                pTooltipComponents.add(Component.literal("一定不好,说不定还不会复活").withStyle(style -> style.withColor(0xfbf948)));
            } else pTooltipComponents.addAll(
                    List.of(Component.literal("一块被充能过的面包,蕴含强大的能量,吃完撑的要死,这么高的能量摄入甚至会为你带来一些特殊效果").withStyle(style -> style.withColor(0xbdb8ff)),
                            Component.literal("CTI二群的点子").withStyle(style -> style.withColor(0x70ffef)),
                            Component.literal("按下Alt查看彩蛋").withStyle(style -> style.withColor(0xfaff97)))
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
