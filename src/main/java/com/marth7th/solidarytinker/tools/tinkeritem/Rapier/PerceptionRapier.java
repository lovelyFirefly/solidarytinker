package com.marth7th.solidarytinker.tools.tinkeritem.Rapier;

import com.marth7th.solidarytinker.register.solidarytinkerModifiers;
import com.marth7th.solidarytinker.register.solidarytinkerToolstats;
import com.marth7th.solidarytinker.util.compound.DynamicComponentUtil;
import com.marth7th.solidarytinker.util.method.ModifierLevel;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.ModifierId;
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

    @Override
    public @NotNull InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (hand == InteractionHand.OFF_HAND) return InteractionResult.FAIL;
        var tool = ToolStack.from(stack);
        var data = tool.getPersistentData();
        int currentCooldown = data.getInt(ToolDataNBTCache.COOL_DOWN);
        int shouldCooldownTick=tool.getStats().get(solidarytinkerToolstats.PERCEPTION_COOLDOWN).intValue()*2;
        int shouldAttackCount=tool.getStats().get(solidarytinkerToolstats.PERCEPTION_COUNT).intValue();
        int perStage=8;
        boolean hasVerdict=ModifierUtil.getModifierLevel(stack, solidarytinkerModifiers.VERDICT.getId())>0;
        boolean hasAfsl=ModifierUtil.getModifierLevel(stack, solidarytinkerModifiers.comfortablehold.getId())>0;

        if(hasVerdict){
            shouldCooldownTick+=58;
            shouldAttackCount+=8;
        }
        if(hasAfsl){
            perStage=5;
        }
        if(target instanceof Player)return InteractionResult.FAIL;
        if (currentCooldown > 0) {
            player.displayClientMessage(Component.literal("斩击冷却中,冷却时长" + currentCooldown / 2 + "秒").withStyle(style -> style.withColor(0xffaaff)), true);
            return InteractionResult.PASS;
        }
        if (target.isAlive()) {
            if (!player.level.isClientSide) {
                WaltzManager.start(player, target,shouldAttackCount,perStage);
            }
            var sight = player.getViewVector(1.0F).reverse().scale(1.5f);
            player.setDeltaMovement(new Vec3(sight.x, 0, sight.z));

            player.hasImpulse = true;

            if (ModifierLevel.curioModifierLevel(player, new ModifierId("solidarytinker:bha")) > 0) {
                shouldCooldownTick=0;
            }
            data.putInt(ToolDataNBTCache.COOL_DOWN, shouldCooldownTick);

            return InteractionResult.sidedSuccess(player.level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
        super.inventoryTick(stack, worldIn, entityIn, itemSlot, isSelected);
        if (worldIn.isClientSide || !(entityIn instanceof Player player)) return;
        WaltzSession session = WaltzManager.getSession(player);
        if (player.tickCount % 10 == 0) {
            var tool = ToolStack.from(stack);
            var data = tool.getPersistentData();
            int currentCooldown = data.getInt(ToolDataNBTCache.COOL_DOWN);
            if (currentCooldown > 0) {
                data.putInt(ToolDataNBTCache.COOL_DOWN, currentCooldown - 1);
            }
        }
        if (session == null) return;
        if (player.getMainHandItem() != stack) {
            if (isSelected) {
                ToolStack tool = ToolStack.from(stack);
                session.tick(player, (ServerLevel) worldIn, tool);
                if (session.isFinished()) {
                    player.heal(player.getMaxHealth() * 0.05f * session.attackCount);
                    WaltzManager.terminate(player);
                }
            }
        } else {
            ToolStack tool = ToolStack.from(stack);
            session.tick(player, (ServerLevel) worldIn, tool);
            if (session.isFinished()) {
                player.heal(player.getMaxHealth() * 0.05f * session.attackCount);
                WaltzManager.terminate(player);
            }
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
            builder.add(solidarytinkerToolstats.PERCEPTION_COUNT);
            builder.add(solidarytinkerToolstats.PERCEPTION_COOLDOWN);
        }
        int currentInjects = persistentData.getInt(ToolDataNBTCache.INJECT_COUNT);
        int currentExp = persistentData.getInt(ToolDataNBTCache.total_exp);
        int currentLevel=ToolDataNBTCache.getRepairLevel(tool);
        int maxChance = tool.getStats().get(solidarytinkerToolstats.MAX_LEVEL).intValue();

        tooltips.add(DynamicComponentUtil.scrollColorfulText.getColorfulText("当前感知等级", ": [" + currentLevel+"]"+" "+currentExp%100+"/"+"100", levelColor, textStep, textSpeed, false));
        tooltips.add(DynamicComponentUtil.scrollColorfulText.getColorfulText("当前强化进度", ": " + currentInjects + " / " + maxChance, injectColor, textStep, textSpeed, false));

        for (RapierAffixes affix : RapierAffixes.values()) {
            ResourceLocation loc = affix.getLocation();
            if (persistentData.contains(loc, Tag.TAG_ANY_NUMERIC)) {
                float value = persistentData.getFloat(loc);
                if (value > 0) {
                    String formattedValue = affix.formatValue(value);
                    String displayName = affix.getBack();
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
