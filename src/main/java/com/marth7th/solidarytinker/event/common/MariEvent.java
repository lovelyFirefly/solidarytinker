package com.marth7th.solidarytinker.event.common;

import com.hoshino.cti.util.method.GetModifierLevel;
import com.marth7th.solidarytinker.debug.AbsorptionDebug;
import com.marth7th.solidarytinker.register.SolidarytinkerItem;
import com.marth7th.solidarytinker.Util.Method.ModifierLevel;
import com.marth7th.solidarytinker.Util.Method.SearchTools;
import com.marth7th.solidarytinker.register.SolidarytinkerModifiers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.CatVariant;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.library.modifiers.ModifierId;

import static com.marth7th.solidarytinker.Solidarytinker.MOD_ID;

@Mod.EventBusSubscriber(modid = MOD_ID)
public class MariEvent {
    @SubscribeEvent
    public static void onCatUse(PlayerInteractEvent.EntityInteract event) {
        var level = event.getLevel();
        if (!(level instanceof ServerLevel serverLevel)) return;
        var player = event.getEntity();
        var target = event.getTarget();
        var stack = event.getItemStack();
        var offHandItem = player.getOffhandItem();
        Item lifeEssence = SearchTools.findItem("l2complements:life_essence");
        Item miracle = SearchTools.findItem("l2hostility:miracle_ingot");
        if (stack.is(lifeEssence)) {
            if (offHandItem.isEmpty() || !offHandItem.is(miracle)) {
                player.sendSystemMessage(Component.literal("还需要在副手携带一个奇迹锭").withStyle(style -> style.withColor(0x99ffb6)));
                return;
            }
            if (target instanceof Cat cat) {
                if (cat.getCatVariant() == CatVariant.RED) {
                    BlockPos pos = cat.blockPosition();
                    if (cat.hasEffect(MobEffects.WEAKNESS)) {
                        player.sendSystemMessage(Component.literal("它现在太虚弱了,等会再来吧").withStyle(style -> style.withColor(0x99ffb6)));
                        return;
                    }
                    BlockPos firstLayerCenter = pos.below();
                    if (checkFirstLayer(serverLevel, firstLayerCenter)) {
                        BlockPos secondLayerCenter = firstLayerCenter.below();
                        int secondLayerBlocks = countSecondLayerBlocks(serverLevel, secondLayerCenter);
                        BlockPos thirdLayerCenter = secondLayerCenter.below();
                        int thirdLayerBlocks = countThirdLayerBlocks(serverLevel, thirdLayerCenter);
                        float successChance = 0.10f + (secondLayerBlocks * 0.02f) + (thirdLayerBlocks * 0.01f);
                        if (successChance > 1.0f) successChance = 1.0f;
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                            offHandItem.shrink(1);
                        }
                        cat.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 1000, 4));

                        if (serverLevel.random.nextFloat() < successChance) {
                            ItemEntity ingotEntity = new ItemEntity(level, cat.getX(), cat.getY(), cat.getZ(), new ItemStack(SolidarytinkerItem.lochi_mari_ingot.get()));
                            serverLevel.addFreshEntity(ingotEntity);
                            serverLevel.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0f, 1.0f);
                            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, cat.getX(), cat.getY() + 0.5, cat.getZ(), 20, 0.5, 0.5, 0.5, 0.1);
                            if(ModifierLevel.getTotalArmorModifierlevel(player, SolidarytinkerModifiers.LITTLE_CAT_STATIC_MODIFIER.getId())>0){
                                if(serverLevel.random.nextFloat()>0.7f){
                                    ItemEntity paintEntity = new ItemEntity(level, cat.getX(), cat.getY(), cat.getZ(), new ItemStack(SolidarytinkerItem.mari_Painting.get()));
                                    serverLevel.addFreshEntity(paintEntity);
                                }
                            }
                        } else {
                            serverLevel.sendParticles(ParticleTypes.SMOKE, cat.getX(), cat.getY() + 0.5, cat.getZ(), 15, 0.3, 0.3, 0.3, 0.05);
                            int displayChance = Math.round(successChance * 100);
                            cat.hurt(DamageSource.MAGIC,3);
                            player.sendSystemMessage(Component.literal("喵呜...失败了(当前成功率: " + displayChance + "%), 尝试在更下方几层像信标一样垫更多的生命块呢？").withStyle(style -> style.withColor(0x99ffb6)));
                        }
                        event.setCanceled(true);
                        event.setCancellationResult(InteractionResult.SUCCESS);
                    }
                }
            }
        }
    }

    private static boolean checkFirstLayer(Level level, BlockPos centerPos) {
        var lifeBlock = SearchTools.findBlock("l2complements:totemic_gold_block");
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (!level.getBlockState(centerPos.offset(x, 0, z)).is(lifeBlock)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static int countSecondLayerBlocks(Level level, BlockPos centerPos) {
        var lifeBlock = SearchTools.findBlock("l2complements:totemic_gold_block");
        int count = 0;
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (level.getBlockState(centerPos.offset(x, 0, z)).is(lifeBlock)) {
                    count++;
                }
            }
        }
        return count;
    }

    private static int countThirdLayerBlocks(Level level, BlockPos centerPos) {
        var lifeBlock = SearchTools.findBlock("l2complements:totemic_gold_block");
        int count = 0;
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                if (level.getBlockState(centerPos.offset(x, 0, z)).is(lifeBlock)) {
                    count++;
                }
            }
        }
        return count;
    }


    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHeal(LivingHealEvent event) {
        if (event.getEntity() instanceof Player player) {
            var healAmount = event.getAmount();
            int overloadHealLevel = Math.min(3, ModifierLevel.getTotalArmorModifierlevel(player, new ModifierId("solidarytinker:overloadheal")));
            int healHaloLevel = ModifierLevel.getTotalArmorModifierlevel(player, new ModifierId("solidarytinker:healhalo"));
            if(healHaloLevel >0){
                healAmount *=1.5f;
            }
            if (overloadHealLevel > 0) {
                float needHealAmount = Math.max(0, player.getMaxHealth() - player.getHealth());
                if (healAmount > needHealAmount) {
                    float abAmount = (healAmount - needHealAmount) * 0.8f;
                    healAmount = needHealAmount;
                    var currentAbsAmount = player.getAbsorptionAmount();
                    float maxAbsLimit = player.getMaxHealth() * overloadHealLevel * 0.5f;
                    if (currentAbsAmount < maxAbsLimit) {
                        float newAbsAmount = Math.min(maxAbsLimit, currentAbsAmount + abAmount);
                        AbsorptionDebug.expectGrant(player, newAbsAmount - currentAbsAmount);
                        player.setAbsorptionAmount(newAbsAmount);
                    }
                }
            }
            event.setAmount(healAmount);
        }
    }
}
