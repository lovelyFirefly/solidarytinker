package com.marth7th.solidarytinker.shelf.Network.Packet;

import com.marth7th.solidarytinker.client.Cache.MikaStarRegistry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class MikaSwordSyncPacket extends BasePacket {
    private final int entityId;
    private final long startTime;

    public MikaSwordSyncPacket(int entityId, long startTime) {
        this.entityId = entityId;
        this.startTime = startTime;
    }

    public MikaSwordSyncPacket(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
        this.startTime = buf.readLong();
    }

    @Override
    public void ToByte(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeLong(startTime);
    }
    @Override
    public void ClientPacketHandler(Supplier<NetworkEvent.Context> supplier, NetworkEvent.Context context) {
        MikaStarRegistry.CLIENT_RENDER_MAP.put(this.entityId, this.startTime);
    }
}
