package com.marth7th.solidarytinker.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.network.NetworkHooks;
import slimeknights.tconstruct.tables.block.TinkerStationBlock;

import javax.annotation.Nullable;

public class AdvancedTinkerStationBlock extends TinkerStationBlock {
    public AdvancedTinkerStationBlock(Properties builder, int slotCount) {
        super(builder, slotCount);
    }
    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new AdvancedTinkerStationBlockEntity(pPos, pState, getSlotCount());
    }

    @Override
    public boolean openGui(Player player, Level world, BlockPos pos) {
        BlockEntity te = world.getBlockEntity(pos);
        if (te instanceof AdvancedTinkerStationBlockEntity advancedTe && player instanceof ServerPlayer serverPlayer) {
            NetworkHooks.openScreen(serverPlayer, advancedTe, pos);
            return true;
        }
        return false;
    }
}
