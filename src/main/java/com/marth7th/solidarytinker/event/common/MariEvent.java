package com.marth7th.solidarytinker.event.common;

import com.marth7th.solidarytinker.register.solidarytinkerItem;
import com.marth7th.solidarytinker.util.method.ModifierLevel;
import com.marth7th.solidarytinker.util.method.SearchTools;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.CatVariant;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.library.modifiers.ModifierId;

import static com.marth7th.solidarytinker.solidarytinker.MOD_ID;

@Mod.EventBusSubscriber(modid = MOD_ID)
public class MariEvent {
    @SubscribeEvent
    public static void onCatUse(PlayerInteractEvent.EntityInteract event) {
        var level = event.getLevel();
        if (level.isClientSide) return;
        var player = event.getEntity();
        var target = event.getTarget();
        var stack = event.getItemStack();
        var lifeEssence = SearchTools.findItem("l2complements:life_essence");
        if (stack.is(lifeEssence)) {
            if (target instanceof Cat cat) {
                if (cat.getCatVariant() == CatVariant.RED) {
                    BlockPos pos = cat.blockPosition();
                    if (cat.hasEffect(MobEffects.WEAKNESS)) {
                        player.sendSystemMessage(Component.literal("它现在太虚弱了,等会再来吧").withStyle(style -> style.withColor(0x99ffb6)));
                        return;
                    }
                    if (isSurroundedByIron(level, pos.below())) {
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                        ItemEntity ingotEntity = new ItemEntity(level,
                                cat.getX(), cat.getY(), cat.getZ(),
                                new ItemStack(solidarytinkerItem.lochi_mari_ingot.get()));
                        level.addFreshEntity(ingotEntity);

                        ((ServerLevel) level).sendParticles(ParticleTypes.HAPPY_VILLAGER,
                                cat.getX(), cat.getY() + 0.5, cat.getZ(), 20, 0.5, 0.5, 0.5, 0.1);
                        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0f, 1.0f);
                        cat.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 1000, 4));
                        event.setCanceled(true);
                        event.setCancellationResult(InteractionResult.SUCCESS);
                    }
                }
            }
        }
    }
    private static boolean isSurroundedByIron(Level level, BlockPos centerPos) {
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
    @SubscribeEvent
    public static void onHeal(LivingHealEvent event){
        if(event.getEntity() instanceof Player player){
            var healAmount=event.getAmount();
            int overloadHealLevel= ModifierLevel.getTotalArmorModifierlevel(player,new ModifierId("solidarytinker:overloadheal"));
            boolean hasMari= ModifierLevel.EquipHasModifierlevel(player,new ModifierId("solidarytinker:overloadheal"));
            if(hasMari){
                event.setAmount(event.getAmount() * 1.5f);
            }
            if(overloadHealLevel>0){
                float needHealAmount=player.getMaxHealth() - player.getHealth();
                float abAmount=(healAmount - needHealAmount) * 0.8f;
                if(abAmount>0){
                    var currentAbsAmount=player.getAbsorptionAmount();
                    if(currentAbsAmount>player.getMaxHealth() * 0.3f * overloadHealLevel)return;
                    player.setAbsorptionAmount(player.getAbsorptionAmount() + abAmount);
                }
            }
        }
    }
}
