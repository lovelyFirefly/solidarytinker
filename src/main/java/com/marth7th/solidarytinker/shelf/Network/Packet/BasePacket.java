package com.marth7th.solidarytinker.shelf.Network.Packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class BasePacket {
    public BasePacket() {
    }

    public BasePacket(FriendlyByteBuf buf) {
    }

    public void ToByte(FriendlyByteBuf buf) {
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            if (context.getDirection().getReceptionSide().isClient()) {
                this.ClientPacketHandler(supplier, context);
            } else {
                ServerPlayer player = context.getSender();
                if (player != null) {
                    ServerLevel level = player.getLevel();
                    this.PacketHandler(supplier, context, player, level);
                }
            }
        });
        return true;
    }
    public void ClientPacketHandler(Supplier<NetworkEvent.Context> supplier, NetworkEvent.Context context) {
    }

    public void PacketHandler(Supplier<NetworkEvent.Context> supplier, NetworkEvent.Context context, ServerPlayer player, ServerLevel level) {
    }

}
