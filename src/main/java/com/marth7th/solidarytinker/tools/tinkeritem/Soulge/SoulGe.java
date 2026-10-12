package com.marth7th.solidarytinker.tools.tinkeritem.Soulge;


import com.marth7th.solidarytinker.Solidarytinker;
import com.marth7th.solidarytinker.Util.Compound.DynamicComponentUtil;
import com.marth7th.solidarytinker.extend.interfaces.LocateSoulgeKiller;
import com.marth7th.solidarytinker.register.SolidarytinkerModifiers;
import com.marth7th.solidarytinker.register.SolidarytinkerSound;
import com.marth7th.solidarytinker.register.SolidarytinkerToolstats;
import com.marth7th.solidarytinker.shelf.Network.Packet.SyncBeamPacket;
import com.marth7th.solidarytinker.shelf.Network.STChannel;
import lombok.Getter;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.capability.fluid.ToolTankHelper;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.helper.ToolAttackUtil;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.helper.TooltipBuilder;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

public class SoulGe extends ModifiableItem {

    public SoulGe(Properties properties, ToolDefinition toolDefinition) {
        super(properties, toolDefinition);
    }

    public static ResourceLocation IS_SINGLE_MODE = Solidarytinker.getResource("is_single_mode");
    public static ResourceLocation IS_BLACK_SMOG_MODE = Solidarytinker.getResource("is_smog_mode");
    public static ResourceLocation TEMPERATURE_RISE_TICK = Solidarytinker.getResource("temperature_rise_tick");
    public static ResourceLocation TEMPERATURE_COOLDOWN_TICK = Solidarytinker.getResource("temperature_cooldown_tick");
    public static ResourceLocation EXTRA_BURN_SCALE = Solidarytinker.getResource("extra_burn_scale");
    public static ResourceLocation HAS_USED_TICK = Solidarytinker.getResource("soulge_has_used");

    @Override
    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack) {
        return Integer.MAX_VALUE;
    }

    private final Random rand = new Random();

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level worldIn, Player playerIn, @NotNull InteractionHand hand) {
        ItemStack itemstack = playerIn.getItemInHand(hand);
        if (itemstack.getDamageValue() >= itemstack.getMaxDamage() - 1) {
            return InteractionResultHolder.fail(itemstack);
        } else {
            playerIn.startUsingItem(hand);
            return InteractionResultHolder.consume(itemstack);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
        super.inventoryTick(stack, worldIn, entityIn, itemSlot, isSelected);
        if (entityIn.tickCount % 5 != 0) return;
        var view = ToolStack.from(stack);
        int cooldownTick = getTemperatureCooldownTick(view);
        if (cooldownTick > 0) {
            setTemperatureCooldownTick(view, cooldownTick - 1);
        } else setTemperatureRiseTick(view, 0);

    }

    public static int getAttackFrequency(IToolStackView view) {
        float baseAttackFrequency = view.getStats().get(SolidarytinkerToolstats.ATTACK_FREQUENCY).intValue();
        if (view.getModifierLevel(SolidarytinkerModifiers.TREMBLE_STAFF_STATIC_MODIFIER.getId()) > 0) {
            baseAttackFrequency = baseAttackFrequency * 0.7f;
        }
        if (view.getModifierLevel(new ModifierId("solidarytinker:reality_ruler")) > 0) {
            baseAttackFrequency = (int) (baseAttackFrequency * 0.65f);
        }
        if (baseAttackFrequency <= 2) {
            baseAttackFrequency = 2;
        }
        return (int) baseAttackFrequency;
    }

    @Override
    public @NotNull List<Component> getStatInformation(@NotNull IToolStackView tool, @Nullable Player player, @NotNull List<Component> tooltips, @NotNull TooltipKey key, @NotNull TooltipFlag tooltipFlag) {
        int[] color = new int[]{0xffea95, 0xffaaff, 0x55c4ff};
        int textSpeed = 20;
        int textStep = 20;
        TooltipBuilder builder = new TooltipBuilder(tool, tooltips);
        if (tool.hasTag(TinkerTags.Items.DURABILITY)) {
            builder.addDurability();
        }
        if (tool.hasTag(TinkerTags.Items.MELEE)) {
            builder.add(ToolStats.ATTACK_DAMAGE);
            builder.add(ToolStats.ATTACK_SPEED);
        }
        boolean isSingleMode = isSingleMode(tool);
        boolean isSmogMode = SoulgeHelper.isSmogMode(tool);
        String mode = "多头";
        String smogMode = "非黑雾模式";
        int[] smogColor = new int[]{0xffffff};
        if (isSingleMode) {
            mode = "单头";
            color = new int[]{0xff0000, 0xffff77, 0x2696ff};
            textSpeed = 40;
            textStep = 60;
        }

        if (isSmogMode) {
            smogMode = "黑雾模式";
            smogColor = new int[]{0x44b2bc, 0x36bcb3, 0x409d86};
        }
        var fluidStack = ToolTankHelper.TANK_HELPER.getFluid(tool);
        var fluid = fluidStack.getFluid();

        String fluidName = Language.getInstance().getOrDefault(fluidStack.getTranslationKey());

        float burnScale = 1;
        float extraFuelScale = 1;
        float extraDamageScale = 1;

        boolean hasCorrectFluid = false;
        boolean enoughFluid = fluidStack.getAmount() > 10f;
        boolean hasOverloadModifier = tool.getModifierLevel(SolidarytinkerModifiers.OVERLOAD_BURN_STATIC_MODIFIER.getId()) > 0;

        var array = SoulgeFuel.values();
        for (SoulgeFuel fuel : array) {
            if (fuel.getFluid().equals(fluid)) {
                burnScale = fuel.getScale();
                hasCorrectFluid = true;
                break;
            }
        }
        if (hasCorrectFluid && enoughFluid && hasOverloadModifier) {
            extraFuelScale = SoulgeHelper.getExtraBurnScale(tool);
            extraDamageScale = (float) Math.sqrt(extraFuelScale);
        }

        builder.add(DynamicComponentUtil.scrollColorfulText.getColorfulText(
                "当前魂戈模式",
                ":" + mode, color, textStep, textSpeed, false));
        if (enableSmogMode(tool)) {
            builder.add(DynamicComponentUtil.scrollColorfulText.getColorfulText(
                    "当前魂戈蓄能模式",
                    ":" + smogMode, smogColor, textStep, textSpeed, false));
        }
        builder.add(DynamicComponentUtil.scrollColorfulText.getColorfulText(
                "tool_stat.solidarytinker.detection_range",
                ":" + String.format("%d", tool.getStats().get(SolidarytinkerToolstats.DETECTION_RANGE).intValue()), color, textStep, textSpeed, true));
        builder.add(DynamicComponentUtil.scrollColorfulText.getColorfulText(
                "tool_stat.solidarytinker.exert_times",
                ":" + String.format("%d", tool.getStats().get(SolidarytinkerToolstats.EXERT_TIMES).intValue()), color, textStep, textSpeed, true));
        builder.add(DynamicComponentUtil.scrollColorfulText.getColorfulText(
                "tool_stat.solidarytinker.attack_frequency",
                ":" + String.format("%d", getAttackFrequency(tool)), color, textStep, textSpeed, true));
        builder.add(DynamicComponentUtil.scrollColorfulText.getColorfulText(
                "tool_stat.solidarytinker.kill_threshold",
                ":" + String.format("%d", Math.round(tool.getStats().get(SolidarytinkerToolstats.KILLTHRESHOLD) * 100)) + "%", color, textStep, textSpeed, true));
        if (isSingleMode) {
            builder.add(DynamicComponentUtil.scrollColorfulText.getColorfulText(
                    "流体名称",
                    ":" + fluidName, color, textStep, textSpeed, false));
            if (hasCorrectFluid) {
                builder.add(DynamicComponentUtil.scrollColorfulText.getColorfulText(
                        "流体额外伤害倍率",
                        ":" + burnScale * 100 + "%", color, textStep, textSpeed, false));
            } else builder.add(Component.literal("错误或空的流体,现在为默认倍率"));
            if (hasOverloadModifier) {
                builder.add(DynamicComponentUtil.scrollColorfulText.getColorfulText(
                        "燃料消耗倍率",
                        ":" + extraFuelScale, color, textStep, textSpeed, false));
                builder.add(DynamicComponentUtil.scrollColorfulText.getColorfulText(
                        "超载燃烧额外伤害倍率",
                        ":" + String.format("%f", extraDamageScale * 100f) + "%", color, textStep, textSpeed, false));
            }
        }
        builder.addAllFreeSlots();
        for (ModifierEntry entry : tool.getModifierList()) {
            entry.getHook(ModifierHooks.TOOLTIP).addTooltip(tool, entry, player, tooltips, key, tooltipFlag);
        }
        return tooltips;
    }

    private static boolean isSingleMode(IToolStackView view) {
        return view.getPersistentData().getBoolean(IS_SINGLE_MODE);
    }

    private static boolean enableSmogMode(IToolStackView view) {
        return view.getModifierLevel(SolidarytinkerModifiers.LIFE_FORM_COLLAPSE_RAY_STATIC_MODIFIER.getId()) > 0;
    }

    private static int getTemperatureRiseTick(IToolStackView view) {
        return view.getPersistentData().getInt(TEMPERATURE_RISE_TICK);
    }

    private static void setTemperatureRiseTick(IToolStackView view, int tick) {
        view.getPersistentData().putInt(TEMPERATURE_RISE_TICK, tick);
    }

    private static int getTemperatureCooldownTick(IToolStackView view) {
        return view.getPersistentData().getInt(TEMPERATURE_COOLDOWN_TICK);
    }

    private static void setTemperatureCooldownTick(IToolStackView view, int tick) {
        view.getPersistentData().putInt(TEMPERATURE_COOLDOWN_TICK, tick);
    }

    @Override
    public void onUseTick(@NotNull Level pLevel, @NotNull LivingEntity attacker, @NotNull ItemStack stack, int timeLeft) {
        IToolStackView tool = ToolStack.from(stack);
        var level = attacker.getLevel();

        if (!attacker.isAlive()) return;

        int dist = Math.round(tool.getStats().get(SolidarytinkerToolstats.DETECTION_RANGE));
        int attackFrequency = getAttackFrequency(tool);
        int exertTimes = Math.round(tool.getStats().get(SolidarytinkerToolstats.EXERT_TIMES));

        var pointedEntity = this.getPointedEntity(attacker, level, dist);
        if (pointedEntity instanceof Player) return;
        if (attacker.tickCount % 2 == 0) {
            tool.getPersistentData().putInt(HAS_USED_TICK, 10);
        }
        boolean isSingle = isSingleMode(tool);
        boolean isSmog = SoulgeHelper.isSmogMode(tool);
        boolean hasValidTarget = pointedEntity != null && pointedEntity.isAlive();

        if (!level.isClientSide() && attacker instanceof ServerPlayer serverPlayer) {
            Vec3 eyePos = serverPlayer.getEyePosition(1.0F);
            Vec3 look = serverPlayer.getViewVector(1.0F);
            Vec3 right = new Vec3(0, 1, 0).cross(look).normalize();
            boolean isMainHand = (serverPlayer.getMainHandItem() == stack);

            double sideOffset = isMainHand ? -0.25 : 0.25;
            Vec3 startPos = eyePos
                    .add(look.scale(0.35))
                    .add(right.scale(sideOffset))
                    .add(0, 0.05, 0);
            beamColor currentColor;
            if (isSingle) {
                int temperatureTick = getTemperatureRiseTick(tool);
                if (temperatureTick >= 32) {
                    currentColor = beamColor.HIGH;
                } else if (temperatureTick >= 12) {
                    currentColor = beamColor.SECOND;
                } else if (isSmog) {
                    currentColor = beamColor.SMOG;
                } else {
                    currentColor = beamColor.BASE;
                }
            } else {
                if (isSmog) {
                    currentColor = beamColor.SMOG;
                } else {
                    currentColor = beamColor.MULTIPLE;
                }
            }
            int r = currentColor.getRed();
            int g = currentColor.getGreen();
            int b = currentColor.getBlue();

            if (isSingle) {
                if (hasValidTarget) {
                    Vec3 endPos = pointedEntity.position().add(0, pointedEntity.getBbHeight() * 0.5, 0);
                    STChannel.sendToTrackingAndSelf(
                            new SyncBeamPacket(serverPlayer.getUUID(), pointedEntity.getUUID(), startPos, endPos, r, g, b, isMainHand),
                            serverPlayer
                    );
                }
            } else {
                var x = serverPlayer.getX();
                var y = serverPlayer.getY();
                var z = serverPlayer.getZ();
                List<Mob> mobList = level.getEntitiesOfClass(Mob.class, new AABB(x + dist, y + dist, z + dist, x - dist, y - dist, z - dist));
                for (Mob mob : mobList) {
                    if (TargetTracker.isTargeted(mob.getUUID()) && mob.isAlive()) {
                        if (isBlockedByBlock(serverPlayer, mob) && tool.getModifierLevel(new ModifierId("solidarytinker:zywooplay")) < 1) {
                            continue;
                        }
                        Vec3 endPos = mob.position().add(0, mob.getBbHeight() * 0.5, 0);
                        STChannel.sendToTrackingAndSelf(
                                new SyncBeamPacket(serverPlayer.getUUID(), mob.getUUID(), startPos, endPos, r, g, b, isMainHand),
                                serverPlayer
                        );
                    }
                }
            }
        }
        if (isSingle) {
            if (hasValidTarget) {
                if (attacker.tickCount % 5 == 0) {
                    setTemperatureRiseTick(tool, getTemperatureRiseTick(tool) + 1);
                    setTemperatureCooldownTick(tool, 8);
                    if (!level.isClientSide()) {
                        checkTemperatureLevel(getTemperatureRiseTick(tool), attacker);
                    }
                }
                if (attacker.tickCount % attackFrequency == 0) {
                    this.attackSingleTargets(attacker, tool, pointedEntity);
                }
            }
        } else {
            if (hasValidTarget) {
                if (!isBlockedByBlock(attacker, pointedEntity) || tool.getModifierLevel(new ModifierId("solidarytinker:zywooplay")) > 0) {
                    UUID mobUuid = pointedEntity.getUUID();
                    int targetedTimes = TargetTracker.getTargetedTimes(mobUuid);
                    if (targetedTimes < exertTimes * 3) {
                        TargetTracker.setTargetedTimes(mobUuid, Math.min(exertTimes * 3, exertTimes + targetedTimes));
                    }
                }
            }
            if (attacker.tickCount % attackFrequency == 0) {
                this.attackMultipleTargets(attacker, tool, dist);
            }
        }
    }

    enum beamColor {

        MULTIPLE(0x61a0b3, ParticleTypes.SOUL.getType()),//多头
        BASE(0Xffa486, ParticleTypes.ASH),//单头1档
        SECOND(0Xffffd8, ParticleTypes.FLAME),//单头2档
        HIGH(0X0e76ff, ParticleTypes.SOUL_FIRE_FLAME),//单头3档
        SMOG(0X409d86, null);//黑雾模式无粒子
        private final int hexColor;
        @Getter
        private final ParticleOptions type;

        beamColor(int hexColor, ParticleOptions type) {
            this.hexColor = hexColor;
            this.type = type;
        }

        public int getRed() {
            return (hexColor >> 16) & 0xFF;
        }

        public int getGreen() {
            return (hexColor >> 8) & 0xFF;
        }

        public int getBlue() {
            return hexColor & 0xFF;
        }
    }

    public LivingEntity getPointedEntity(LivingEntity attacker, Level level, int dist) {
        Vec3 playerEyePosition = attacker.getEyePosition(1F);
        Vec3 playerLook = attacker.getViewVector(1F);
        Vec3 Vector3d2 = playerEyePosition.add(playerLook.x * dist, playerLook.y * dist, playerLook.z * dist);
        LivingEntity pointedEntity = null;
        List<LivingEntity> nearbyEntities = level.getEntitiesOfClass(LivingEntity.class, attacker.getBoundingBox().expandTowards(playerLook.x * dist, playerLook.y * dist, playerLook.z * dist).inflate(1.0F, 1.0F, 1.0F));
        double d2 = dist;
        for (LivingEntity nearbyEntity : nearbyEntities) {
            var box = nearbyEntity.getBoundingBox().inflate(nearbyEntity.getPickRadius());
            var finalBox = box.inflate(0.5f);
            Optional<Vec3> optional = finalBox.clip(playerEyePosition, Vector3d2);
            if (finalBox.contains(playerEyePosition)) {
                if (d2 >= (double) 0.0F) {
                    pointedEntity = nearbyEntity;
                    d2 = 0.0F;
                }
            } else if (optional.isPresent()) {
                double d3 = playerEyePosition.distanceTo(optional.get());
                if (d3 < d2 || d2 == (double) 0.0F) {
                    if (nearbyEntity.getRootVehicle() == attacker.getRootVehicle() && !attacker.canRiderInteract()) {
                        if (d2 == (double) 0.0F) {
                            pointedEntity = nearbyEntity;
                        }
                    } else {
                        pointedEntity = nearbyEntity;
                    }
                    return pointedEntity;
                }
            }
        }
        return null;
    }

    public void attackMultipleTargets(LivingEntity livingEntity, IToolStackView view, int dist) {
        float killThreshold = view.getStats().get(SolidarytinkerToolstats.KILLTHRESHOLD);

        var x = livingEntity.getX();
        var y = livingEntity.getY();
        var z = livingEntity.getZ();
        List<Mob> mobList = livingEntity.level.getEntitiesOfClass(Mob.class, new AABB(x + dist, y + dist, z + dist, x - dist, y - dist, z - dist));

        for (Mob mob : mobList) {
            if (isBlockedByBlock(livingEntity, mob) && view.getModifierLevel(new ModifierId("solidarytinker:zywooplay")) < 1)
                continue;
            var persistentData = mob.getPersistentData();
            UUID uuid = mob.getUUID();
            int targetedTimes = TargetTracker.getTargetedTimes(uuid);

            if (targetedTimes > 0 && livingEntity instanceof Player player) {
                if (mob instanceof LocateSoulgeKiller killer) {
                    killer.solidarytinker$setLastSoulgeHurtPlayer(player);
                }
                ToolAttackUtil.attackEntity(view, player, mob);
                ToolDamageUtil.damageAnimated(view, 1, player);
                TargetTracker.setTargetedTimes(uuid, targetedTimes - 1);

                if (mob.getHealth() < mob.getMaxHealth() * killThreshold && mob.isAlive() && !persistentData.contains("ready_to_die") && view.getModifierLevel(new ModifierId("solidarytinker:soulback")) > 0 && !(view.getModifierLevel(new ModifierId("solidarytinker:life_form_collapse_ray")) > 0)) {
                    boolean loadedDummy = ModList.get().isLoaded("dummmmmmy");
                    if (!loadedDummy || !(mob instanceof TargetDummyEntity)) {
                        mob.getActiveEffects().removeAll(mob.getActiveEffects());
                        mob.setNoGravity(false);
                        mob.setDeltaMovement(new Vec3(0, 2.5, 0));
                        persistentData.putInt("ready_to_die", 9);
                    }
                }

                if (!mob.isAlive()) {
                    TargetTracker.remove(uuid);
                }
            }
        }
    }

    public static boolean isBlockedByBlock(Entity start, Entity end) {
        if (start == null || end == null) return true;
        Level level = start.level;
        Vec3 startVec = start.getEyePosition(1.0F);
        Vec3 endVec = end.getEyePosition(1.0F);
        ClipContext context = new ClipContext(startVec, endVec, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, start);
        HitResult result = level.clip(context);
        return result.getType() != HitResult.Type.MISS;
    }

    public void attackSingleTargets(LivingEntity attacker, IToolStackView view, LivingEntity target) {
        if (!(target instanceof Mob mob)) return;
        if (!(attacker instanceof Player player)) return;
        if (isBlockedByBlock(player, mob) && view.getModifierLevel(new ModifierId("solidarytinker:zywooplay")) < 1)
            return;
        ToolAttackUtil.attackEntity(view, player, mob);
    }

    public void checkTemperatureLevel(int tick, LivingEntity living) {
        if (tick == 32) {
            easyPlaySound(living, 1.4f);
        } else if (tick == 12) {
            easyPlaySound(living, 1.0f);
        }
    }

    private void drawParticleBeam(LivingEntity player, LivingEntity target, boolean isMainHand, beamColor color) {
        Vec3 eyePos = player.getEyePosition(1.0F);
        Vec3 look = player.getViewVector(1.0F);
        Vec3 right = new Vec3(0, 1, 0).cross(look).normalize();
        double sideOffset = isMainHand ? -0.25 : 0.25;

        Vec3 startPos = eyePos
                .add(look.scale(0.35))
                .add(right.scale(sideOffset))
                .add(0, 0.05, 0);

        Vec3 endPos = target.position().add(0, target.getBbHeight() * 0.5, 0);

        double d0 = endPos.x - startPos.x;
        double d1 = endPos.y - startPos.y;
        double d2 = endPos.z - startPos.z;
        double d3 = Math.sqrt(d0 * d0 + d1 * d1 + d2 * d2);
        if (d3 < 0.0001) return;

        d0 = d0 / d3;
        d1 = d1 / d3;
        d2 = d2 / d3;

        double d4 = this.rand.nextDouble();
        while (d4 < d3) {
            d4 += 1.0D;
            player.level.addParticle(
                    color.getType(),
                    startPos.x + d0 * d4,
                    startPos.y + d1 * d4,
                    startPos.z + d2 * d4,
                    0.0D, 0.0D, 0.0D
            );
        }
    }

    private void easyPlaySound(LivingEntity living, float pitch) {
        if (!living.level.isClientSide()) {
            living.level.playSound(null, living.getOnPos(), SolidarytinkerSound.beam_up.get(), SoundSource.AMBIENT, 2, pitch);
        }
    }
}
