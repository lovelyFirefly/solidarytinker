package com.marth7th.solidarytinker.Modifiers.battle.common;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerEvent;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.ProcessLootModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.mining.BreakSpeedModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.mining.RemoveBlockModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolHarvestContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;

public class VoidTouch extends Modifier implements BreakSpeedModifierHook , ProcessLootModifierHook, RemoveBlockModifierHook {
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.BREAK_SPEED,ModifierHooks.PROCESS_LOOT,ModifierHooks.REMOVE_BLOCK);
    }

    @Override
    public void onBreakSpeed(IToolStackView tool, ModifierEntry modifier, PlayerEvent.BreakSpeed event, Direction sideHit, boolean isEffective, float miningSpeedModifier) {
        BlockPos pos = event.getPosition().orElse(new BlockPos(0, -1, 0));
        Level world = event.getEntity().level;
        if (event.getState().getDestroySpeed(world, pos) < 0) {
            event.setNewSpeed(Math.max(event.getNewSpeed(), 3.0F));
        }
    }
    @Override
    public void processLoot(IToolStackView tool, ModifierEntry modifier, List<ItemStack> generatedLoot, LootContext context) {
        BlockState state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
        Vec3 origin = context.getParamOrNull(LootContextParams.ORIGIN);

        if (state != null && origin != null) {
            BlockPos pos = new BlockPos(origin);
            Level world = context.getLevel();

            if (state.getDestroySpeed(world, pos) < 0) {
                ItemStack stack = new ItemStack(state.getBlock().asItem());
                if (!stack.isEmpty()) {
                    generatedLoot.add(stack);
                }
            }
        }
    }

    @Override
    public @Nullable Boolean removeBlock(IToolStackView tool, ModifierEntry modifier, ToolHarvestContext context) {
        BlockState state = context.getState();
        Level world = context.getWorld();
        BlockPos pos = context.getPos();
        if (state.getDestroySpeed(world, pos) < 0) {
            return true;
        }
        return null;
    }
}
