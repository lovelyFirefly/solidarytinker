package com.marth7th.solidarytinker.tools.tinkeritem.Rapier;

import com.marth7th.solidarytinker.register.SolidarytinkerModifiers;
import com.marth7th.solidarytinker.register.SolidarytinkerToolstats;
import com.marth7th.solidarytinker.Util.Compound.DynamicComponentUtil;
import com.marth7th.solidarytinker.Util.Method.ModifierLevel;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InteractionSource;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.helper.TooltipBuilder;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import java.util.List;

public class PerceptionRapier extends ModifiableItem {
    public PerceptionRapier(Properties properties, ToolDefinition toolDefinition) {
        super(properties, toolDefinition);
    }

    /**
     * 右键本体交给「斩击」：这里不再走 ModifiableItem 的默认使用派发，
     * 避免斩击冷却期间反复右键空气/生物白嫖掣电积累。
     * 掣电只在斩击真正起手成功时结算一次（见 {@link #tryStartWaltz(Player, LivingEntity)}）。
     */
    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level level, Player player, @NotNull InteractionHand hand) {
        return InteractionResultHolder.pass(player.getItemInHand(hand));
    }

    /**
     * 把一次「右键使用」派发给工具上的词条（掣电等）。
     * 遇到第一个消费动作的词条就停止，避免同一工具上多个掣光词条重复结算。
     */
    private static void dispatchToolUse(IToolStackView tool, Player player, InteractionHand hand) {
        for (ModifierEntry entry : tool.getModifierList()) {
            InteractionResult result = entry.getHook(ModifierHooks.GENERAL_INTERACT)
                    .onToolUse(tool, entry, player, hand, InteractionSource.RIGHT_CLICK);
            if (result.consumesAction()) {
                break;
            }
        }
    }

    /**
     * 斩击不再由「右键实体」触发，改由「视线正对合法生物 + 按下 X 键」触发，
     * 客户端只发包（{@code PerceptionWaltzPacket}），起手逻辑全部在 {@link #tryStartWaltz(Player, LivingEntity)}。
     */
    @Override
    public @NotNull InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    /**
     * 求出玩家准星正对着、且落在 Forge 触及距离（forge:reach_distance，默认 4.5，可被饰品/词条修饰）内的生物。
     * 只考虑活的、可被选中的生物（是否允许作为目标由调用方判定），且必须位于视线上第一个方块遮挡点之前，避免隔墙锁定。
     * 客户端用它确定目标，服务端用 {@link #isLookTarget(Player, LivingEntity)} 复核，两边距离口径一致。
     */
    public static @Nullable LivingEntity findLookTarget(Player player) {
        Level level = player.level;
        Vec3 eye = player.getEyePosition(1.0F);
        Vec3 end = eye.add(player.getViewVector(1.0F).scale(player.getReachDistance()));
        // 视线先被方块挡住的话，生物必须在那之前
        BlockHitResult blockHit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (blockHit.getType() != HitResult.Type.MISS) {
            end = blockHit.getLocation();
        }
        LivingEntity best = null;
        double bestDistSqr = eye.distanceToSqr(end);
        for (Entity entity : level.getEntities(player, new AABB(eye, end).inflate(1.0D), e -> e instanceof LivingEntity && e.isAlive() && e.isPickable())) {
            var hit = entity.getBoundingBox().inflate(entity.getPickRadius()).clip(eye, end);
            if (hit.isEmpty()) continue;
            double distSqr = eye.distanceToSqr(hit.get());
            if (distSqr <= bestDistSqr) {
                bestDistSqr = distSqr;
                best = (LivingEntity) entity;
            }
        }
        return best;
    }

    /**
     * 服务端复核：该生物是否正被玩家准星锁定。
     * 视线射线（长度取 Forge 触及距离）必须命中它的碰撞箱，且中间没有方块遮挡。
     */
    public static boolean isLookTarget(Player player, LivingEntity target) {
        Vec3 eye = player.getEyePosition(1.0F);
        Vec3 end = eye.add(player.getViewVector(1.0F).scale(player.getReachDistance()));
        var hit = target.getBoundingBox().inflate(target.getPickRadius()).clip(eye, end);
        if (hit.isEmpty()) return false;
        BlockHitResult blockHit = player.level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        return blockHit.getType() == HitResult.Type.MISS
                || eye.distanceToSqr(blockHit.getLocation()) >= eye.distanceToSqr(hit.get());
    }

    /**
     * 尝试起手一次斩击（服务端执行）。
     * 会重新校验：主手是感知刺剑、目标是合法生物、准星确实锁在该目标上、没有隔着方块、冷却已好。
     * 校验通过后启动 Waltz 会话、派发一次掣电（{@link #dispatchToolUse}）并写入冷却。
     */
    public static void tryStartWaltz(Player player, LivingEntity target) {
        if (player.level.isClientSide) return;
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof PerceptionRapier)) return;
        if (target == player || target instanceof Player || !target.isAlive() || !target.isPickable()) return;
        // 服务端复核：准星必须确实对着这只生物，且没有隔着方块
        if (!isLookTarget(player, target)) return;

        ToolStack tool = ToolStack.from(stack);
        var data = tool.getPersistentData();
        int currentCooldown = data.getInt(ToolDataNBTCache.COOL_DOWN);
        int shouldCooldownTick = tool.getStats().get(SolidarytinkerToolstats.PERCEPTION_COOLDOWN).intValue() * 2;
        int shouldAttackCount = tool.getStats().get(SolidarytinkerToolstats.PERCEPTION_COUNT).intValue();
        int perStage = 8;
        boolean hasVerdict = ModifierUtil.getModifierLevel(stack, SolidarytinkerModifiers.VERDICT.getId()) > 0;
        boolean hasAfsl = ModifierUtil.getModifierLevel(stack, SolidarytinkerModifiers.comfortablehold.getId()) > 0;

        if (hasVerdict) {
            shouldCooldownTick += 58;
            shouldAttackCount += 8;
        }
        if (hasAfsl) {
            perStage = 5;
        }
        if (currentCooldown > 0) {
            player.displayClientMessage(Component.translatable("text.solidarytinker.perceptionrapier.slash_cooldown", currentCooldown / 2).withStyle(style -> style.withColor(0xffaaff)), true);
            return;
        }
        WaltzManager.start(player, target, shouldAttackCount, perStage);
        // 斩击真正起手成功后才允许掣电积累；冷却分支不会走到这里
        dispatchToolUse(tool, player, InteractionHand.MAIN_HAND);
        // 起手挥砍动作：广播给附近玩家（执行者本人的客户端已在按下 X 时本地挥过）
        player.swing(InteractionHand.MAIN_HAND, true);

        Vec3 sight = player.getViewVector(1.0F).reverse().scale(1.5f);
        player.setDeltaMovement(new Vec3(sight.x, 0, sight.z));
        player.hasImpulse = true;
        // 后撤步是服务端算的：玩家的位移由客户端自己预测，只改 deltaMovement 不会被同步回客户端，
        // 必须额外把速度包直接发给该玩家，否则后撤效果会被吃掉。
        player.hurtMarked = true;
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(serverPlayer));
        }

        if (ModifierLevel.curioModifierLevel(player, new ModifierId("solidarytinker:bha")) > 0) {
            shouldCooldownTick = 0;
        }
        data.putInt(ToolDataNBTCache.COOL_DOWN, shouldCooldownTick);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
        super.inventoryTick(stack, worldIn, entityIn, itemSlot, isSelected);
        if (worldIn.isClientSide || !(entityIn instanceof Player player)) return;
        if (player.tickCount % 10 == 0) {
            var tool = ToolStack.from(stack);
            var data = tool.getPersistentData();
            int currentCooldown = data.getInt(ToolDataNBTCache.COOL_DOWN);
            if (currentCooldown > 0) {
                data.putInt(ToolDataNBTCache.COOL_DOWN, currentCooldown - 1);
            }
        }
        WaltzSession session = WaltzManager.getSession(player);
        if (session == null) return;
        if (player.getMainHandItem() != stack) {
            WaltzManager.terminate(player);
            return;
        }
        ToolStack tool = ToolStack.from(stack);
        session.tick(player, (ServerLevel) worldIn, tool);
        if (session.isFinished()) {
            player.heal(player.getMaxHealth() * 0.05f * session.attackCount);
            WaltzManager.terminate(player);
        }
    }

    @Override
    public @NotNull List<Component> getStatInformation(IToolStackView tool, @Nullable Player player, List<Component> tooltips, TooltipKey key, TooltipFlag tooltipFlag) {
        int[] StatsColor = new int[]{0xbdbeff, 0xb7fff1, 0xceffb7};
        int[] levelColor = new int[]{0x2a00ff, 0x067eff, 0x580bff};
        int[] injectColor = new int[]{0x78ffeb, 0xdca4ff, 0xffa9de};
        int textSpeed = 20;
        int textStep = 20;
        var persistentData = tool.getPersistentData();

        TooltipBuilder builder = new TooltipBuilder(tool, tooltips);
        if (tool.hasTag(TinkerTags.Items.DURABILITY)) {
            builder.addDurability();
        }
        if (tool.hasTag(TinkerTags.Items.MELEE)) {
            builder.add(ToolStats.ATTACK_DAMAGE);
            builder.add(ToolStats.ATTACK_SPEED);
            builder.add(SolidarytinkerToolstats.PERCEPTION_COUNT);
            builder.add(SolidarytinkerToolstats.PERCEPTION_COOLDOWN);
        }
        int currentInjects = persistentData.getInt(ToolDataNBTCache.INJECT_COUNT);
        int currentExp = persistentData.getInt(ToolDataNBTCache.total_exp);
        int currentLevel=ToolDataNBTCache.getRepairLevel(tool);
        int maxChance = tool.getStats().get(SolidarytinkerToolstats.MAX_LEVEL).intValue();

        tooltips.add(DynamicComponentUtil.scrollColorfulText.getColorfulText(Component.translatable("text.solidarytinker.perceptionrapier.perception_level").getString(), ": [" + currentLevel+"]"+" "+currentExp%100+"/"+"100", levelColor, textStep, textSpeed, false));
        tooltips.add(DynamicComponentUtil.scrollColorfulText.getColorfulText(Component.translatable("text.solidarytinker.perceptionrapier.upgrade_progress").getString(), ": " + currentInjects + " / " + maxChance, injectColor, textStep, textSpeed, false));

        for (RapierAffixes affix : RapierAffixes.values()) {
            ResourceLocation loc = affix.getLocation();
            if (persistentData.contains(loc, Tag.TAG_ANY_NUMERIC)) {
                float value = persistentData.getFloat(loc);
                if (value > 0) {
                    String formattedValue = affix.formatValue(value);
                    String displayName = Component.translatable(affix.getBack()).getString();
                    tooltips.add(DynamicComponentUtil.scrollColorfulText.getColorfulText(displayName, ": +" + formattedValue, StatsColor, textStep, textSpeed, false));
                }
            }
        }
        builder.addAllFreeSlots();
        for (ModifierEntry entry : tool.getModifierList()) {
            entry.getHook(ModifierHooks.TOOLTIP).addTooltip(tool, entry, player, tooltips, key, tooltipFlag);
        }
        return tooltips;
    }
}
