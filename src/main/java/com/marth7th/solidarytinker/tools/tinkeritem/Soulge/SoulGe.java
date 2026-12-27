package com.marth7th.solidarytinker.tools.tinkeritem.Soulge;


import com.hoshino.cti.Modifier.genre.elemental.radiance.InteractFinishHook;
import com.marth7th.solidarytinker.Modifiers.Tool.Soulge.LifeFormCollapseRay;
import com.marth7th.solidarytinker.Modifiers.Tool.Soulge.SoulgeAttackUtil;
import com.marth7th.solidarytinker.Solidarytinker;
import com.marth7th.solidarytinker.Util.Compound.DynamicComponentUtil;
import com.marth7th.solidarytinker.extend.interfaces.LocateSoulgeKiller;
import com.marth7th.solidarytinker.register.SolidarytinkerModifiers;
import com.marth7th.solidarytinker.register.SolidarytinkerSound;
import com.marth7th.solidarytinker.register.SolidarytinkerToolstats;
import com.marth7th.solidarytinker.shelf.Network.Packet.SyncBeamPacket;
import com.marth7th.solidarytinker.shelf.Network.STChannel;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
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
    public static ResourceLocation SOULGE_MODE = Solidarytinker.getResource("soulge_mode");

    public static final int MODE_MULTIPLE = 0;
    public static final int MODE_SINGLE = 1;
    public static final int MODE_TORRENT = 2;

    public static final double TORRENT_RADIUS = 1.5D;
    private static final UUID TORRENT_NO_TARGET = new UUID(0L, 0L);
    private static final double HAND_DOWN = 0.30D;
    private static final double HAND_FORWARD = 2.30D;
    private static final double HAND_SIDE = 1.50D;

    @Override
    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack) {
        return Integer.MAX_VALUE;
    }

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

    /**
     * 松开右键时把「结束使用」派发给工具上的词条。
     * 原版只按 active modifier 派发，而魂戈的使用状态是自己开的，active modifier 永远不会被设置，
     * 所以这里手动补一次，让 onUseStop 之类的收尾逻辑能正常触发。
     */
    @Override
    public void releaseUsing(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity, int timeLeft) {
        super.releaseUsing(stack, level, entity, timeLeft);
        if (level.isClientSide || !(entity instanceof Player)) {
            return;
        }
        IToolStackView tool = ToolStack.from(stack);
        for (ModifierEntry entry : tool.getModifierList()) {
            entry.getHook(ModifierHooks.GENERAL_INTERACT).onStoppedUsing(tool, entry, entity, timeLeft);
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
        int modeId = SoulgeHelper.getMode(tool);
        boolean isSingleMode = modeId == MODE_SINGLE;
        boolean isTorrentMode = modeId == MODE_TORRENT;
        boolean isSmogMode = SoulgeHelper.isSmogMode(tool);

        String mode = SoulgeHelper.getModeName(tool);
        String smogMode = Component.translatable("text.solidarytinker.soulge.standard_mode").getString();
        int[] smogColor = new int[]{0xe6e6e6, 0xc9c9c9, 0xa9a9a9};
        if (isSingleMode) {
            color = new int[]{0xff0000, 0xffff77, 0x2696ff};
            textSpeed = 40;
            textStep = 60;
        } else if (isTorrentMode) {
            color = new int[]{0x35c6ff, 0x2f9fd0, 0x9defff};
            textSpeed = 30;
            textStep = 30;
        }

        if (isSmogMode) {
            smogMode = Component.translatable("text.solidarytinker.soulge.black_mist_mode").getString();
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
                Component.translatable("text.solidarytinker.soulge.soul_glaive_mode").getString(),
                ":" + mode, color, textStep, textSpeed, false));
        if (enableSmogMode(tool)) {
            builder.add(DynamicComponentUtil.scrollColorfulText.getColorfulText(
                    Component.translatable("text.solidarytinker.soulge.soul_glaive_charge_mode").getString(),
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
                    Component.translatable("text.solidarytinker.soulge.fluid").getString(),
                    ":" + fluidName, color, textStep, textSpeed, false));
            if (hasCorrectFluid) {
                builder.add(DynamicComponentUtil.scrollColorfulText.getColorfulText(
                        Component.translatable("text.solidarytinker.soulge.fluid_damage_multiplier").getString(),
                        ":" + burnScale * 100 + "%", color, textStep, textSpeed, false));
            } else builder.add(Component.translatable("text.solidarytinker.soulge.invalid_or_missing_fluid"));
            if (hasOverloadModifier) {
                builder.add(DynamicComponentUtil.scrollColorfulText.getColorfulText(
                        Component.translatable("text.solidarytinker.soulge.fuel_consumption_multiplier").getString(),
                        ":" + extraFuelScale, color, textStep, textSpeed, false));
                builder.add(DynamicComponentUtil.scrollColorfulText.getColorfulText(
                        Component.translatable("text.solidarytinker.soulge.overload_burn_damage_multiplier").getString(),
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
        return SoulgeHelper.isSingleMode(view);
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
        super.onUseTick(pLevel,attacker,stack,timeLeft);
        IToolStackView tool = ToolStack.from(stack);

        var level = attacker.getLevel();

        if (!attacker.isAlive()) return;

        int dist = Math.round(tool.getStats().get(SolidarytinkerToolstats.DETECTION_RANGE));
        int attackFrequency = getAttackFrequency(tool);
        int exertTimes = Math.round(tool.getStats().get(SolidarytinkerToolstats.EXERT_TIMES));

        boolean isMainHand = attacker.getMainHandItem() == stack;

        if(!isMainHand)return;

        if (!level.isClientSide) {
            for (ModifierEntry entry : tool.getModifierList()) {
                entry.getHook(ModifierHooks.GENERAL_INTERACT).onUsingTick(tool, entry, attacker, timeLeft);
            }
            InteractFinishHook.onUsingTickAll(tool, attacker);
        }
        if (SoulgeHelper.isTorrentMode(tool)) {
            tool.getPersistentData().putInt(HAS_USED_TICK, 10);
            if (!level.isClientSide() && attacker instanceof ServerPlayer serverPlayer) {
                this.tickTorrentMode(serverPlayer, tool, dist, true);
            }
            return;
        }

        var pointedEntity = this.getPointedEntity(attacker, level, dist);
        if (pointedEntity instanceof Player) return;
        if (attacker.tickCount % 2 == 0) {
            tool.getPersistentData().putInt(HAS_USED_TICK, 10);
        }

        boolean isSingle = isSingleMode(tool);
        boolean isSmog = SoulgeHelper.isSmogMode(tool);
        boolean hasValidTarget = pointedEntity != null && pointedEntity.isAlive();

        int point=LifeFormCollapseRay.getPoint(tool);

        if(attacker.tickCount%4==0&& point>0&&isSmog){
            LifeFormCollapseRay.setPoint(tool,point-1);
        }

        BeamColor currentColor;
        if (isSingle) {
            int temperatureTick = getTemperatureRiseTick(tool);
            if (temperatureTick >= 32) {
                currentColor = BeamColor.HIGH;
            } else if (temperatureTick >= 12) {
                currentColor = BeamColor.SECOND;
            } else if (isSmog) {
                currentColor = BeamColor.SMOG;
            } else {
                currentColor = BeamColor.BASE;
            }
        } else {
            if (isSmog) {
                currentColor = BeamColor.SMOG;
            } else {
                currentColor = BeamColor.MULTIPLE;
            }
        }

        if (!level.isClientSide() && attacker instanceof ServerPlayer serverPlayer) {
            Vec3 eyePos = serverPlayer.getEyePosition(1.0F);
            Vec3 look = serverPlayer.getViewVector(1.0F);
            Vec3 right = new Vec3(0, 1, 0).cross(look).normalize();


            double sideOffset = -0.25;
            Vec3 startPos = eyePos
                    .add(look.scale(0.35))
                    .add(right.scale(sideOffset))
                    .add(0, 0.05, 0);

            int r = currentColor.getRed();
            int g = currentColor.getGreen();
            int b = currentColor.getBlue();

            if (isSingle) {
                if (hasValidTarget) {
                    Vec3 endPos = pointedEntity.position().add(0, pointedEntity.getBbHeight() * 0.5, 0);
                    STChannel.sendToTrackingAndSelf(
                            new SyncBeamPacket(serverPlayer.getUUID(), pointedEntity.getUUID(), startPos, endPos, r, g, b, true),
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
                                new SyncBeamPacket(serverPlayer.getUUID(), mob.getUUID(), startPos, endPos, r, g, b, true),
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
                    this.attackSingleTargets(attacker, tool, pointedEntity, true,currentColor);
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
                this.attackMultipleTargets(attacker, tool, dist,isMainHand,currentColor);
            }
        }
    }

    /**
     * 奔流模式核心逻辑：无需锁定，长按持续生成有体积的水柱。
     * 每 tick 同步一次水柱两端点给客户端渲染
     */
    protected void tickTorrentMode(ServerPlayer player, IToolStackView tool, int dist, boolean isMainHand) {
        Level level = player.level;
        Vec3 eyePos = player.getEyePosition(1.0F);
        Vec3 look = player.getViewVector(1.0F);
        Vec3 right = new Vec3(0, 1, 0).cross(look);
        if (right.lengthSqr() < 1.0E-4D) {
            right = new Vec3(1, 0, 0);
        } else {
            right = right.normalize();
        }
        double sideOffset = isMainHand ? -0.25 : 0.25;
        Vec3 aimOrigin = eyePos
                .add(look.scale(0.35))
                .add(right.scale(sideOffset))
                .add(0, 0.05, 0);

        // zywooplay(载物)词条：水柱特效与伤害无视方块遮挡
        boolean pierceBlocks = tool.getModifierLevel(SolidarytinkerModifiers.ZYWOOPLAY_STATIC_MODIFIER.getId()) > 0;
        double length = dist;
        if (!pierceBlocks) {
            HitResult hitResult = level.clip(new ClipContext(eyePos, aimOrigin.add(look.scale(dist)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (hitResult.getType() != HitResult.Type.MISS) {
                length = Math.max(0, hitResult.getLocation().subtract(aimOrigin).dot(look));
            }
        }
        Vec3 endPos = aimOrigin.add(look.scale(length));
        Vec3 startPos = eyePos
                .add(0, -HAND_DOWN, 0)
                .add(look.scale(HAND_FORWARD))
                .add(right.scale(isMainHand ? -HAND_SIDE : HAND_SIDE));
        double startAlong = startPos.subtract(aimOrigin).dot(look);
        double maxStartAlong = length - 0.35D;
        if (startAlong > maxStartAlong) {
            startPos = startPos.add(look.scale(startAlong - maxStartAlong));
        }
        int modifierLevel=tool.getModifierLevel(SolidarytinkerModifiers.LEFT_DRAGON_STATIC_MODIFIER.get());
        int zhiziLevel=tool.getModifierLevel(new ModifierId("cti:unacceptable_weight"));
        int fre=12-(3*modifierLevel);
        if(zhiziLevel>0){
            fre*=5;
        }
        if(fre<0){
            fre=1;
        }

        STChannel.sendToTrackingAndSelf(new SyncBeamPacket(player.getUUID(), TORRENT_NO_TARGET, startPos, endPos, BeamColor.TORRENT.getRed(), BeamColor.TORRENT.getGreen(), BeamColor.TORRENT.getBlue(), isMainHand, SyncBeamPacket.STYLE_TORRENT, pierceBlocks), player);
        if (player.tickCount % fre == 0) {
            this.attackTorrentTargets(player, tool, startPos, endPos, TORRENT_RADIUS);
        }
    }

    /**
     * 水柱接触判定：沿柱体做胶囊检测，命中后逐个交给 {@link #applyTorrentDamage} 处理。
     */
    protected void attackTorrentTargets(ServerPlayer player, IToolStackView tool, Vec3 start, Vec3 end, double radius) {
        Level level = player.level;
        AABB area = new AABB(start, end).inflate(radius + 2.0D);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != player && entity.isAlive() && !(entity instanceof Player));
        for (LivingEntity target : targets) {
            if (!torrentHits(target.getBoundingBox(), start, end, radius)) {
                continue;
            }
            this.applyTorrentDamage(player, tool, target);
        }
    }

    /**
     * 水柱为圆柱体，这里用沿柱体采样点是否落入目标膨胀包围盒来近似胶囊相交判定。
     */
    private static boolean torrentHits(AABB box, Vec3 start, Vec3 end, double radius) {
        AABB grown = box.inflate(radius);
        Vec3 dir = end.subtract(start);
        double length = dir.length();
        if (length < 1.0E-6D) {
            return grown.contains(start);
        }
        int steps = Math.max(1, (int) Math.ceil(length / 0.25D));
        for (int i = 0; i <= steps; i++) {
            if (grown.contains(start.add(dir.scale((double) i / steps)))) {
                return true;
            }
        }
        return false;
    }

    protected void applyTorrentDamage(ServerPlayer player, IToolStackView tool, LivingEntity target) {
        if (!(target instanceof Mob )) return;
        boolean hasTreadLevel=tool.getModifierLevel(SolidarytinkerModifiers.TREADING_THE_WAVES.get())>0;
        float maxHealth=player.getMaxHealth();
        float extraDamage=0;
        if(hasTreadLevel){
            extraDamage =maxHealth*0.1753f;
        }
        SoulgeAttackUtil.runAttack(tool,player,target,extraDamage, DamageSource.playerAttack(player));

    }

    enum BeamColor {

        MULTIPLE(0x61a0b3),
        BASE(0Xffa486),
        SECOND(0Xffffd8),
        HIGH(0X0e76ff),
        SMOG(0X409d86),
        TORRENT(0X1e91c8);
        private final int hexColor;

        BeamColor(int hexColor) {
            this.hexColor = hexColor;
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

    public void attackMultipleTargets(LivingEntity livingEntity, IToolStackView view, int dist,boolean isMainHand,BeamColor color) {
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

    public void attackSingleTargets(LivingEntity attacker, IToolStackView view, LivingEntity target,boolean isMainHand,BeamColor color) {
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

    private void easyPlaySound(LivingEntity living, float pitch) {
        if (!living.level.isClientSide()) {
            living.level.playSound(null, living.getOnPos(), SolidarytinkerSound.beam_up.get(), SoundSource.AMBIENT, 2, pitch);
        }
    }
}
