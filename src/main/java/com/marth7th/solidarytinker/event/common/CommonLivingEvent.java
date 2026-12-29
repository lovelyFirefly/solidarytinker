package com.marth7th.solidarytinker.event.common;

import com.hoshino.cti.util.Damage.DamageSourceUtil;
import com.hoshino.cti.util.EntityUtil;
import com.marth7th.solidarytinker.Util.Method.DefenseUtil;
import com.marth7th.solidarytinker.Modifiers.armor.AbsoluteJustice;
import com.marth7th.solidarytinker.Modifiers.armor.Collapse;
import com.marth7th.solidarytinker.Modifiers.armor.TacticsProtect;
import com.marth7th.solidarytinker.Solidarytinker;
import com.marth7th.solidarytinker.client.Cache.MikaStarRegistry;
import com.marth7th.solidarytinker.config.SolidarytinkerConfig;
import com.marth7th.solidarytinker.extend.interfaces.LocateSoulgeKiller;
import com.marth7th.solidarytinker.mixins.Invoker.InventoryAccessor;
import com.marth7th.solidarytinker.register.*;
import com.marth7th.solidarytinker.shelf.Network.Packet.NumberBlockChangePacket;
import com.marth7th.solidarytinker.shelf.Network.Packet.StagnationUpdatePacket;
import com.marth7th.solidarytinker.shelf.Network.STChannel;
import com.marth7th.solidarytinker.shelf.damagesource.STDamageSource;
import com.marth7th.solidarytinker.tools.tinkeritem.Rapier.PerceptionRapier;
import com.marth7th.solidarytinker.tools.tinkeritem.Rapier.ToolDataNBTCache;
import com.marth7th.solidarytinker.Util.Compound.CrystalBrainHelper;
import com.marth7th.solidarytinker.Util.Method.ModifierLevel;
import com.xiaoyue.tinkers_ingenuity.utils.ToolUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import com.marth7th.solidarytinker.Modifiers.armor.Clean;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import com.marth7th.solidarytinker.mixins.Invoker.EntityDataAccessor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.hook.build.ValidateModifierHook;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.item.armor.ModifiableArmorItem;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.ArrayList;
import java.util.List;

import static com.marth7th.solidarytinker.Solidarytinker.MOD_ID;
import static com.marth7th.solidarytinker.Solidarytinker.TI;
import static com.marth7th.solidarytinker.Util.ModloadCotext.isLoadedIngenuity;

@Mod.EventBusSubscriber(modid = MOD_ID)
public class CommonLivingEvent {
    private static final ResourceLocation DEATH = Solidarytinker.getResource("death");

    @SubscribeEvent
    public static void LivingHealEvent(LivingHealEvent event) {
        var living = event.getEntity();
        var healAmount = event.getAmount();
        if (living == null) return;

        var instance = living.getEffect(SolidarytinkerEffects.seriously_injured.get());
        if (instance != null) {
            //重伤II级起每级-30%回复, 至多-90%
            int level = Math.min(instance.getAmplifier(), 3);
            healAmount *= Math.max(1 - (0.3f * level), 0);
        }
        if (event.getEntity().hasEffect(SolidarytinkerEffects.mercurypoisoning.get())) {
            healAmount *= 0.2f;
        }
        if (event.getEntity().hasEffect(SolidarytinkerEffects.healhysteresis.get())) {
            healAmount *= 0.2f;
        }
        event.setAmount(healAmount);
    }

    @SubscribeEvent
    public static void onInJuredRun(LivingHurtEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity == null) return;
        float baseAmount = event.getAmount();
        float damageMultiplier = 1.0f;

        var bladeEffect = entity.getEffect(SolidarytinkerEffects.blade.get());
        if (bladeEffect != null) {
            int level = bladeEffect.getAmplifier() + 1;
            float bladeBonus = level * 0.15f;
            damageMultiplier += bladeBonus;
        }
        var injuredEffect = entity.getEffect(SolidarytinkerEffects.seriously_injured.get());
        if (injuredEffect != null) {
            //本词条 amplifier 即词条等级: 前3级每级+10%, 之后每级+20%, 至多+90%
            int level = injuredEffect.getAmplifier();
            float injuredBonus = level <= 3 ? level * 0.10f : 0.30f + (level - 3) * 0.20f;
            damageMultiplier += Math.min(injuredBonus, 0.9f);
        }
        var healEffect = entity.getEffect(SolidarytinkerEffects.healhysteresis.get());
        if (healEffect != null) {
            int level = healEffect.getAmplifier();
            float scale = (level > 4) ? 0.4f : 0.2f;
            damageMultiplier *= (1.0f + Math.min(0.9f,(level * scale)));
        }
        if(entity.getPersistentData().getBoolean("solidarytinker:brittle")){
            damageMultiplier *=1.3f;
        }
        if (damageMultiplier != 1.0f) {
            event.setAmount(baseAmount * damageMultiplier);
        }
    }

    @SubscribeEvent
    public static void TICurioEvents(LivingDamageEvent event) {
        if (!isLoadedIngenuity || !(event.getEntity() instanceof Player player)) return;
        float amount = event.getAmount();
        float health = player.getMaxHealth();
        if (amount <= health * 0.5F || amount > health * 100F) return;
        if (event.getSource().getEntity() instanceof Player attacker && attacker != player) return;

        for (ItemStack ring : ToolUtils.Curios.getStacks(player)) {
            if (ModifierUtil.getModifierLevel(ring, TinkerCuriosModifier.ANGELPROTECT_STATIC_MODIFIER.getId()) <= 0) continue;
            float cap = Math.max(health * 0.15F, 2F);
            event.setAmount(DefenseUtil.capDamage(event.getSource(), 2, amount, amount > health ? cap * 2F : cap));
            return;
        }
    }

    @SubscribeEvent
    public static void livingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        int tick = entity.tickCount;
        if (entity instanceof ServerPlayer player && tick % 1200 == 0 && CrystalBrainHelper.hasBeenCost(player)) {
            CrystalBrainHelper.removeData(player);
        }
        CompoundTag data = ((EntityDataAccessor) entity).solidarytinker$existingData();
        if (data == null) return;
        if (data.contains("ready_to_die")) {
            if (entity instanceof Player) data.remove("ready_to_die");
            else tickSoulGe(entity, data);
        }
        if (tick % 20 != 0) return;
        if (tick % 200 == 0) decrement(data, "corrode_amount");
        if (entity instanceof Mob) {
            if (entity instanceof PathfinderMob) decrement(data, "fearfield");
            decrement(data, "emp_cd");
        }
    }

    private static void decrement(CompoundTag data, String key) {
        int value = data.getInt(key);
        if (value > 0) data.putInt(key, value - 1);
    }

    private static void tickSoulGe(LivingEntity entity, CompoundTag data) {
        int ticks = data.getInt("ready_to_die");
        data.putInt("ready_to_die", ticks - 1);
        if (ticks == 5) {
            entity.setDeltaMovement(new Vec3(0, -2.5, 0));
        } else if (ticks == 0 || ticks == 1 || (ticks >= 2 && ticks <= 4 && entity.isOnGround())) {
            LivingEntity attacker = entity instanceof LocateSoulgeKiller killer
                    ? killer.solidarytinker$getLastSoulgeHurtPlayer() : null;
            applyDamage(entity, attacker);
        }
    }

    private static void applyDamage(LivingEntity entity, LivingEntity attacker) {
        var data = entity.getPersistentData();
        if (attacker instanceof Player player) {
            EntityUtil.constantKill(entity, DamageSourceUtil.copyWithDamageLevel(DamageSource.playerAttack(player), DamageSourceUtil.UNMITIGATED_LEVEL));
            data.remove("ready_to_die");
        } else {
            EntityUtil.constantKill(entity, DamageSourceUtil.copyWithDamageLevel(STDamageSource.MercuryPoisoning, DamageSourceUtil.UNMITIGATED_LEVEL));
            data.remove("ready_to_die");
        }
    }

    @SubscribeEvent
    public static void electricBatonExtraDamage(LivingDamageEvent event) {
        var entity = event.getEntity();
        int count = entity.getPersistentData().getInt("electric_batons_extra_hurt");
        if (count > 0) {
            entity.getPersistentData().putInt("electric_batons_extra_hurt", count - 1);
            event.setAmount(event.getAmount() * 1.8f);
        }
    }

    @SubscribeEvent
    public static void corrodeExtraAttack(LivingAttackEvent event) {
        var entity = event.getEntity();
        int count = entity.getPersistentData().getInt("corrode_amount");
        if (count >= 100) {
            event.getSource().bypassArmor();
        }
    }

    @SubscribeEvent
    public static void hoshinoExtraAttack(LivingAttackEvent event) {
        var entity = event.getSource().getEntity();
        if (entity instanceof Player player) {
            int extra = 0;
            if (ModifierLevel.getEachHandsTotalModifierlevel(player, SolidarytinkerModifiers.RELIABLE_STATIC_MODIFIER.getId()) > 0) {
                extra = extra + 1;
            }
            if (ModifierLevel.getTotalArmorModifierlevel(player, SolidarytinkerModifiers.TACTICSPROTECT_STATIC_MODIFIER.getId()) > 0) {
                extra = extra + 1;
            }
            if (ModifierLevel.curioModifierLevel(player, TinkerCuriosModifier.BHA_STATIC_MODIFIER.getId()) > 0) {
                extra = extra + 1;
            }
            switch (extra) {
                case 1 -> event.getSource().bypassArmor();
                case 2 -> event.getSource().bypassArmor().bypassMagic();
                case 3 -> event.getSource().bypassArmor().bypassMagic().bypassInvul();
            }
        }
    }

    @SubscribeEvent
    public static void corrodeExtraHurt(LivingDamageEvent event) {
        var entity = event.getEntity();
        int count = entity.getPersistentData().getInt("corrode_amount");
        if (count > 0) {
            event.setAmount(event.getAmount() * (1 + count * 0.01f));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.isCanceled()) return;
        if (!(event.getEntity() instanceof Player player) || !player.isDeadOrDying()) return;
        if (event.getSource().getEntity() instanceof Player) return;
        if (player.level instanceof ServerLevel serverLevel) {
            List<ServerPlayer> allPlayers = serverLevel.players();
            List<ToolStack> toolsToUpgrade = new ArrayList<>();
            int holderCount = 0;

            for (ServerPlayer serverPlayer : allPlayers) {
                boolean hasModifier = false;
                InventoryAccessor accessor = (InventoryAccessor) serverPlayer.getInventory();

                for (List<ItemStack> compartment : accessor.getCompartments()) {
                    for (ItemStack stack : compartment) {
                        if (stack.isEmpty() || !stack.is(TinkerTags.Items.MODIFIABLE)) continue;

                        ToolStack tool = ToolStack.from(stack);
                        if (tool.getModifierLevel(SolidarytinkerModifiers.DARKSTAR_STATIC_MODIFIER.getId()) > 0) {
                            toolsToUpgrade.add(tool);
                            hasModifier = true;
                        }
                    }
                }
                if (hasModifier) {
                    holderCount++;
                }
            }
            if (holderCount == 0) return;
            float max = SolidarytinkerConfig.DwarfMaxDamage.get().floatValue();
            float addedValue = (player.getMaxHealth() * 0.33f) / holderCount + 1.0f;
            for (ToolStack tool : toolsToUpgrade) {
                var persistentData = tool.getPersistentData();
                float currentCount = persistentData.getFloat(DEATH);
                if (currentCount < max) {
                    float nextValue = Math.min(currentCount + addedValue, max);
                    persistentData.putFloat(DEATH, nextValue);
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void hoshinoPreventDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer serverPlayer)) return;
        if (event.isCanceled()) return;
        if (ModifierLevel.getTotalArmorModifierlevel(serverPlayer, SolidarytinkerModifiers.ABSOLUTEJUSTICE_STATIC_MODIFIER.getId()) > 0) {
            int stagnationTime = AbsoluteJustice.getHoshinoStagnationTime(serverPlayer);
            if (stagnationTime > 0) return;
            for (ItemStack armor : serverPlayer.getInventory().armor) {
                if (armor.isEmpty() || !(armor.is(TinkerTags.Items.MODIFIABLE))) continue;
                var view = ToolStack.from(armor);
                int stagnationCD = AbsoluteJustice.getHoshinoStagnationWaitTime(view);
                if (view.getModifierLevel(SolidarytinkerModifiers.ABSOLUTEJUSTICE_STATIC_MODIFIER.getId()) == 0)
                    continue;
                if (stagnationCD > 0) continue;
                event.setCanceled(true);
                serverPlayer.setHealth(1);
                AbsoluteJustice.setHoshinoStagnationWaitTime(view, 120);
                AbsoluteJustice.setHoshinoStagnationTime(serverPlayer, 20);
                break;
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void MagicUraniumCurio(LivingHurtEvent event) {
        if (!isLoadedIngenuity || !(event.getEntity() instanceof Player player)) return;
        for (ItemStack ring : ToolUtils.Curios.getStacks(player)) {
            if (ModifierUtil.getModifierLevel(ring, TinkerCuriosModifier.CleanCurio.getId()) > 0) {
                event.setAmount(event.getAmount() * Clean.damageMultiplier(player, event.getSource()));
                return;
            }
        }
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        int tick = player.tickCount;
        // Pulsation originally runs on both phases and logical sides.
        if (tick % 1320 == 0) elysiaCurioTick(event);
        if (!event.side.isServer() || event.phase != TickEvent.Phase.END) return;
        if (tick % 30 == 0) {
            runPlayerShieldRecover(player);
            if (tick % 120 == 0) runPlayerDwarfShieldRecover(player);
        }
        if (tick % 4 == 0 && player instanceof ServerPlayer serverPlayer) {
            runPlayerStagnationUpdate(serverPlayer);
        }
    }

    private static void elysiaCurioTick(TickEvent.PlayerTickEvent event) {
        if (!Solidarytinker.TI) return;
        var player = event.player;
        if (ModifierLevel.curioModifierLevel(player, TinkerCuriosModifier.PERIODIC_PULSATION_STATIC_MODIFIER.getId()) > 0) {
            if (player.getHealth() < player.getMaxHealth()) {
                player.heal(player.getMaxHealth() * 0.66f);
                player.level.playSound(null, player.getOnPos(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.AMBIENT, 1, 1);
            }
        }
    }

    @SubscribeEvent
    public static void runSpecialBlock(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || event.getAmount() < 1F) return;
        if (DefenseUtil.efficiency(event.getSource(), 6) <= 0F) return;
        var modifierID = SolidarytinkerModifiers.TACTICSPROTECT_STATIC_MODIFIER.getId();
        for (ItemStack armor : player.getInventory().armor) {
            if (!(armor.getItem() instanceof ModifiableArmorItem)) continue;
            var view = ToolStack.from(armor);
            if (view.getModifierLevel(modifierID) <= 0) continue;
            int charges = TacticsProtect.getBlockNumber(view);
            if (charges <= 0) continue;
            TacticsProtect.setBlockNumber(view, charges - 1);
            event.setCanceled(true);
            return;
        }
    }

    @SubscribeEvent
    public static void runDwarfSpecialBlock(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (event.getAmount() < player.getMaxHealth() * 0.1F) return;
        var modifierID = SolidarytinkerModifiers.COLLAPSE_STATIC_MODIFIER.getId();
        int level = ModifierLevel.getTotalArmorModifierlevel(player, modifierID);
        if (level <= 0) return;
        float efficiency = DefenseUtil.efficiency(event.getSource(), 5);
        if (efficiency <= 0F) return;
        int blockNumber = Collapse.getTotalBlockNumber(player, modifierID);
        if (blockNumber <= 0) return;

        // 允许跨部位扣层，最后一层也能完全挡下本次伤害。
        int remaining = Math.min(blockNumber, (int) Math.ceil(1F / efficiency));
        for (ItemStack armor : player.getInventory().armor) {
            if (!(armor.getItem() instanceof ModifiableArmorItem)) continue;
            var view = ToolStack.from(armor);
            if (view.getModifierLevel(modifierID) <= 0) continue;
            int charges = Collapse.getBlockNumber(view);
            if (charges <= 0) continue;
            int spent = Math.min(remaining, charges);
            Collapse.setBlockNumber(view, charges - spent);
            remaining -= spent;
            if (remaining == 0) break;
        }
        event.setAmount(0F);
        player.level.playSound(null, player.getOnPos(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.AMBIENT, 1, blockNumber / (level * 6F));
    }

    @SubscribeEvent
    public static void hoshinoAttackSingle(LivingDamageEvent event) {
        var living = event.getEntity();
        var attacker = event.getSource().getEntity();
        if (attacker instanceof Player player) {
            int level = ModifierLevel.getEachHandsTotalModifierlevel(player, SolidarytinkerModifiers.RELIABLE_STATIC_MODIFIER.getId());
            if (level > 0) {
                var box = living.getBoundingBox().inflate(4);
                var mobLists = attacker.level.getEntitiesOfClass(Mob.class, box);
                if (mobLists.size() < 2) {
                    event.setAmount(event.getAmount() * 6.88f);
                }
            }
        }
    }

    private static void runPlayerShieldRecover(Player player) {
        var modifierID = SolidarytinkerModifiers.TACTICSPROTECT_STATIC_MODIFIER.getId();
        for (ItemStack armor : player.getInventory().armor) {
            if (armor.isEmpty() || !(armor.is(TinkerTags.Items.MODIFIABLE))) continue;
            var view = ToolStack.from(armor);
            int currentModifierLevel = view.getModifierLevel(modifierID);
            if (currentModifierLevel == 0) {
                //词条已被替换掉: 清掉残留层数, 避免换回星野部件时又冒出来
                if (TacticsProtect.getBlockNumber(view) > 0) {
                    TacticsProtect.setBlockNumber(view, 0);
                }
                continue;
            }
            var currentBlockNumber = TacticsProtect.getBlockNumber(view);
            if (currentBlockNumber >= 15 * currentModifierLevel) continue;
            TacticsProtect.setBlockNumber(view, Math.min(currentBlockNumber + 1, 15 * currentModifierLevel));
            break;
        }
    }

    private static void runPlayerDwarfShieldRecover(Player player) {
        var modifierID = SolidarytinkerModifiers.COLLAPSE_STATIC_MODIFIER.getId();
        for (ItemStack armor : player.getInventory().armor) {
            if (armor.isEmpty() || !(armor.is(TinkerTags.Items.MODIFIABLE))) continue;
            var view = ToolStack.from(armor);
            int currentModifierLevel = view.getModifierLevel(modifierID);
            if (currentModifierLevel == 0) {
                //词条已被替换掉: 清掉残留层数
                if (Collapse.getBlockNumber(view) > 0) {
                    Collapse.setBlockNumber(view, 0);
                }
                continue;
            }
            var currentBlockNumber = Collapse.getBlockNumber(view);
            if (currentBlockNumber >= 6 * currentModifierLevel) continue;
            Collapse.setBlockNumber(view, Math.min(currentBlockNumber + 1, 6 * currentModifierLevel));
            break;
        }
    }

    @SubscribeEvent
    public static void OverloadKillHeal(LivingDeathEvent event) {
        if (TI) {
            var killer = event.getSource().getEntity();
            if (killer instanceof Player player) {
                int level = ModifierLevel.curioModifierLevel(player, TinkerCuriosModifier.OVER_LOAD_CURIO_STATIC_MODIFIER.getId());
                int mainHandLevel = ModifierLevel.getSlotModifierLevel(player, SolidarytinkerModifiers.TREMBLE_STAFF_STATIC_MODIFIER.getId(), EquipmentSlot.MAINHAND);
                if (level > 0) {
                    player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, Math.min(level + 6, 9)));
                    player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + player.getMaxHealth() * 0.08f));
                }
                if (mainHandLevel > 0) {
                    player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + player.getMaxHealth() * 0.05f));
                }
            }
        }
    }

    @SubscribeEvent
    public static void OverloadPassHurt(LivingAttackEvent event) {
        if (TI) {
            var suffer = event.getEntity();
            if (suffer instanceof Player player) {
                int level = ModifierLevel.curioModifierLevel(player, TinkerCuriosModifier.OVER_LOAD_CURIO_STATIC_MODIFIER.getId());
                var random = player.getRandom();
                if (level > 0 && random.nextInt(100) < 21) {
                    event.setCanceled(true);
                }
            }
        }
    }

    private static void runPlayerStagnationUpdate(ServerPlayer serverPlayer) {
        int tickCount = serverPlayer.tickCount;
        if (tickCount % 20 == 0) {
            int stagnationTime = AbsoluteJustice.getHoshinoStagnationTime(serverPlayer);
            if (stagnationTime == 1) {
                AbsoluteJustice.setHoshinoStagnationTime(serverPlayer, 0);
                serverPlayer.setHealth(serverPlayer.getMaxHealth());
            } else if (stagnationTime > 0) {
                AbsoluteJustice.setHoshinoStagnationTime(serverPlayer, stagnationTime - 1);
            }
        }
        if (tickCount % 80 == 0) {
            var modifierID = SolidarytinkerModifiers.SAND_BLESS_STATIC_MODIFIER.getId();
            if (ModifierLevel.getTotalArmorModifierlevel(serverPlayer, modifierID) > 0) {
                float abAmount = serverPlayer.getAbsorptionAmount();
                float maxHealth = serverPlayer.getMaxHealth();
                if (abAmount < maxHealth * 2) {
                    serverPlayer.setAbsorptionAmount(Math.min(maxHealth*2f, abAmount + maxHealth * 0.05f));
                }
                serverPlayer.addEffect(new MobEffectInstance(MobEffects.SATURATION, 100, 1, false, false));
            }
        }

        int head = cooldown(serverPlayer, EquipmentSlot.HEAD);
        int chest = cooldown(serverPlayer, EquipmentSlot.CHEST);
        int legs = cooldown(serverPlayer, EquipmentSlot.LEGS);
        int feet = cooldown(serverPlayer, EquipmentSlot.FEET);
        int currentStagnation = AbsoluteJustice.getHoshinoStagnationTime(serverPlayer);
        STChannel.SendToPlayer(new StagnationUpdatePacket(head, chest, legs, feet, currentStagnation), serverPlayer);
        STChannel.SendToPlayer(new NumberBlockChangePacket(TacticsProtect.getTotalBlockNumber(serverPlayer,
                SolidarytinkerModifiers.TACTICSPROTECT_STATIC_MODIFIER.getId())), serverPlayer);
    }

    private static int cooldown(ServerPlayer player, EquipmentSlot slot) {
        ItemStack armor = player.getItemBySlot(slot);
        if (armor.isEmpty() || !armor.is(TinkerTags.Items.MODIFIABLE)) return 0;
        return AbsoluteJustice.getHoshinoStagnationWaitTime(ToolStack.from(armor));
    }

    @SubscribeEvent
    public static void onEntityLeave(EntityLeaveLevelEvent event) {
        MikaStarRegistry.stopAndClear(event.getEntity());
    }


    @SubscribeEvent
    public static void MobEffectEvent(MobEffectEvent.Applicable event) {
        if (event.getEntity() != null && event.getEntity() instanceof LivingEntity) {
            if (ModifierLevel.equipHasModifierLevel(event.getEntity(), SolidarytinkerModifiers.HEAL_HALO_STATIC_MODIFIER.getId())) {
                MobEffect effect = event.getEffectInstance().getEffect();
                if (effect == MobEffects.CONFUSION || effect == MobEffects.BLINDNESS || effect == MobEffects.LEVITATION || effect == MobEffects.MOVEMENT_SLOWDOWN) {
                    event.setResult(Event.Result.DENY);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onEntityKilledByRapier(LivingDeathEvent event) {
        var killer = event.getSource().getEntity();
        if (event.isCanceled()) return;
        if (killer instanceof Player player) {
            var stack = player.getMainHandItem();
            if (!stack.isEmpty() && stack.getItem() instanceof PerceptionRapier) {
                LivingEntity killedEntity = event.getEntity();
                String entityName = EntityType.getKey(killedEntity.getType()).toString();
                var toolStack = ToolStack.from(stack);
                var data = toolStack.getPersistentData();

                CompoundTag killsTag = data.getCompound(ToolDataNBTCache.kill_stats).copy();
                int currentKills = killsTag.getInt(entityName);
                killsTag.putInt(entityName, currentKills + 1);
                data.put(ToolDataNBTCache.kill_stats, killsTag);
                boolean should = shouldGiveXP(killsTag, entityName);
                if (should || toolStack.getModifierLevel(new ModifierId("solidarytinker:corruption")) > 0) {
                    int point = (int) Math.ceil(killedEntity.getMaxHealth() / 100f);
                    data.putInt(ToolDataNBTCache.total_exp, data.getInt(ToolDataNBTCache.total_exp) + point);
                }
            }
        }
    }

    private static boolean shouldGiveXP(CompoundTag tag, String entityName) {
        return tag.getInt(entityName) <= 400;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void playerDeltaDieSound(LivingDeathEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (player.isDeadOrDying() && !event.isCanceled()) {
                if (ModifierLevel.getTotalArmorModifierlevel(player, SolidarytinkerModifiers.LURK_ACTION_STATIC_MODIFIER.getId()) > 0) {
                    player.level.playSound(null, player.getOnPos(), SolidarytinkerSound.delta_die.get(), SoundSource.PLAYERS, 1, 1);
                }
            }
        }
    }

    @SubscribeEvent
    public static void afterKill(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof Player player && ModifierLevel.equipHasModifierLevel(player, SolidarytinkerModifiers.DEEP_FEAR_STATIC_MODIFIER.getId())) {
            var entityList = player.level.getEntitiesOfClass(PathfinderMob.class, player.getBoundingBox().inflate(10));
            entityList.forEach(e -> e.getPersistentData().putInt("fearfield", 10));
        }
    }

    @SubscribeEvent
    public static void fearWeakEvent(LivingHurtEvent event) {
        if (event.getSource().getEntity() instanceof PathfinderMob mob) {
            if (mob.getPersistentData().getInt("fearfield") > 0) {
                float reduction = 0.25F * DefenseUtil.efficiency(event.getSource(), 4);
                event.setAmount(event.getAmount() * (1F - reduction));
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void fixRepairInvul(LivingAttackEvent event) {
        if (event.getSource().getEntity() instanceof Player player) {
            var item = SolidarytinkerItem.perception_rapier.get();
            if (player.getMainHandItem().is(item) || player.getOffhandItem().is(item)) {
                event.getEntity().invulnerableTime = 0;
            }
        }
    }

}
