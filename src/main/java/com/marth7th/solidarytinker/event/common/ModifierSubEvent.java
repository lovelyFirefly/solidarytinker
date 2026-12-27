package com.marth7th.solidarytinker.event.common;

import com.marth7th.solidarytinker.register.SolidarytinkerItem;
import com.marth7th.solidarytinker.register.SolidarytinkerModifiers;
import com.marth7th.solidarytinker.Solidarytinker;
import com.marth7th.solidarytinker.tools.tinkeritem.Rapier.RapierAffixes;
import com.marth7th.solidarytinker.tools.tinkeritem.Rapier.ToolDataNBTCache;
import com.marth7th.solidarytinker.tools.tinkeritem.Soulge.SoulGe;
import com.marth7th.solidarytinker.Util.Method.ModifierLevel;
import com.marth7th.solidarytinker.Util.Method.SearchTools;
import dev.xkmc.l2hostility.content.capability.mob.MobTraitCap;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.ItemStackedOnOtherEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import static com.marth7th.solidarytinker.Solidarytinker.MOD_ID;

@Mod.EventBusSubscriber(modid = MOD_ID)
public class ModifierSubEvent {
    @SubscribeEvent
    public static void glassCostHeal(LivingHealEvent event) {
        if (event.getEntity() instanceof Player player) {
            var level = ModifierLevel.getAllSlotModifierLevel(player, SolidarytinkerModifiers.BONE_CHILLING_STATIC_MODIFIER.getId());
            if (level > 1) {
                event.setAmount(event.getAmount() * 0.4f);
            }
        }
    }

    @SubscribeEvent
    public static void glassHurtPlayer(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (player.tickCount % 20 == 0) {
                var level = ModifierLevel.getAllSlotModifierLevel(player, SolidarytinkerModifiers.BONE_CHILLING_STATIC_MODIFIER.getId());
                if (level > 3) {
                    player.addEffect(new MobEffectInstance(MobEffects.WITHER, 200, 0, false, false, true));
                }
                if (level > 5) {
                    player.invulnerableTime = 0;
                    player.hurt(DamageSource.MAGIC, 3);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onItemStacked(ItemStackedOnOtherEvent event) {
        if (event.getClickAction() != ClickAction.SECONDARY) {
            return;
        }
        ItemStack carriedItem = event.getCarriedItem();
        ItemStack stackedOnItem = event.getStackedOnItem();
        Player player = event.getPlayer();
        if(carriedItem.is(SearchTools.findItem("cti:heart_of_africa"))&& stackedOnItem.is(SolidarytinkerItem.perception_rapier.get())){
            carriedItem.shrink(1);
            if(stackedOnItem.isEmpty()||!(stackedOnItem.is(TinkerTags.Items.MODIFIABLE)))return;
            var toolStack= ToolStack.from(stackedOnItem);
            var data=toolStack.getPersistentData();

            var enums=RapierAffixes.values();
            for(RapierAffixes affixes:enums){
                data.remove(affixes.getLocation());
            }
            data.remove(ToolDataNBTCache.INJECT_COUNT);
            if(player.level.isClientSide){
                player.sendSystemMessage(Component.translatable("text.solidarytinker.modifiersubevent.all_stats_on_this"));
            }
            event.setCanceled(true);
        }
    }
    @SubscribeEvent
    public static void onLootingLevel(LootingLevelEvent event) {
        var source=event.getDamageSource();
        int currentLoot=event.getLootingLevel();
        if(source!=null&&source.getEntity() instanceof Player player){
            var bhaLevel=ModifierLevel.curioModifierLevel(player,new ModifierId("solidarytinker:bha"));
            if(ModifierLevel.curioModifierLevel(player,new ModifierId("solidarytinker:bha"))>0){
                currentLoot+=bhaLevel * 5;
            }
            event.setLootingLevel(currentLoot);
        }
    }
    @SubscribeEvent
    public static void drinkMilk(LivingEntityUseItemEvent.Finish event) {
        var entity = event.getEntity();
        if (entity.level.isClientSide()) return;
        if (event.getItem().getItem() == Items.MILK_BUCKET && ModifierLevel.getTotalArmorModifierlevel(entity, SolidarytinkerModifiers.NIAO_MA_STATIC_MODIFIER.getId()) > 0) {
            entity.heal(entity.getMaxHealth() * 0.24f);
            for (ItemStack stack:entity.getArmorSlots()){
                if(stack.is(TinkerTags.Items.MODIFIABLE)){
                    var toolstack=ToolStack.from(stack);
                    var current=toolstack.getPersistentData().getInt(Solidarytinker.getResource("natsu_heal"));
                    if(current<3){
                        toolstack.getPersistentData().putInt(Solidarytinker.getResource("natsu_heal"),current+1);
                    }
                }
            }
        }
    }
    @SubscribeEvent
    public static void costHealEvent(LivingHealEvent event) {
        var entity = event.getEntity();
        int layer = 0;
        for (ItemStack stack:entity.getArmorSlots()){
            if(stack.is(TinkerTags.Items.MODIFIABLE)){
                var toolstack=ToolStack.from(stack);
                var current=toolstack.getPersistentData().getInt(Solidarytinker.getResource("natsu_heal"));
                layer+=current;
            }
        }
        if (layer > 0) {
            event.setAmount(event.getAmount() * (1 + 0.138f * layer));
        }
    }
    @SubscribeEvent
    public static void focusDamageMultiple(LivingHurtEvent event){
        var attacker = event.getSource().getEntity();
        if (!(attacker instanceof Player player)) return;
        var stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof SoulGe)) return;
        var view = ToolStack.from(stack);
        int level = view.getModifierLevel(new ModifierId("solidarytinker:focus"));
        if (level > 0) {
            var target = event.getEntity();
            if (target == null) return;
            double distance = player.distanceTo(target);
            float multiplier = getMultiplier(distance);
            event.setAmount(event.getAmount() * multiplier);
        }
    }

    private static float getMultiplier(double distance) {
        float bonus = 0.0f;
        if (distance < 3.0) {
            bonus = -0.20f;
        } else if (distance >= 5.0 && distance <= 20.0) {
            int extraBlocks = (int) Math.floor(distance - 5.0) + 1;
            bonus = extraBlocks * 0.03f;
        } else if (distance > 20.0) {
            float maxMidBonus = 16 * 0.03f;
            int extraBlocks = (int) Math.floor(distance - 20.0);
            bonus = maxMidBonus + (extraBlocks * 0.01f);
        }
        return Math.max(0.0f, 1.0f + bonus);
    }
    public static final TagKey<Item> NDHGBLACKLIST = TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation("cti:ndhg_blacklist"));
    @SubscribeEvent(
            priority = EventPriority.LOWEST
    )
    public static void onMobDrop(LivingDropsEvent event) {
        if (MobTraitCap.HOLDER.isProper(event.getEntity())) {
            MobTraitCap cap = MobTraitCap.HOLDER.get(event.getEntity());
            if (cap.noDrop) {
                event.setCanceled(true);
                return;
            }
            LivingEntity killer = event.getEntity().getLastHurtByMob();
            if (killer instanceof Player player) {
                ItemStack mainHand = player.getMainHandItem();
                if (mainHand.getItem() instanceof SoulGe) {
                    ToolStack tool = ToolStack.from(mainHand);
                    int level = tool.getModifierLevel(new ModifierId("solidarytinker:reality_ruler"));
                    if (level > 0) {
                        int multiplier = 8;
                        for (ItemEntity dropEntity : event.getDrops()) {
                            ItemStack stack = dropEntity.getItem();
                            if(stack.getItem() instanceof IModifiable||stack.is(NDHGBLACKLIST)){
                                return;
                            }
                            if (!stack.isEmpty()) {
                                stack.setCount(stack.getCount() * multiplier);
                            }
                        }
                    }
                }
            }
        }
    }
}
