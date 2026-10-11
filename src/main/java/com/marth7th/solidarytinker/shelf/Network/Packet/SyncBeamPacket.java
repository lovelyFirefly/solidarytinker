package com.marth7th.solidarytinker.shelf.Network.Packet;

import com.marth7th.solidarytinker.event.client.ClientBeamRenderer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncBeamPacket {
    private final Vec3 startPos;
    private final Vec3 endPos;
    private final int red, green, blue;

    public SyncBeamPacket(Vec3 startPos, Vec3 endPos, int red, int green, int blue) {
        this.startPos = startPos;
        this.endPos = endPos;
        this.red = red;
        this.green = green;
        this.blue = blue;
    }

    public SyncBeamPacket(FriendlyByteBuf buf) {
        this.startPos = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
        this.endPos = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
        this.red = buf.readInt();
        this.green = buf.readInt();
        this.blue = buf.readInt();
    }

    public static void encode(SyncBeamPacket msg, FriendlyByteBuf buf) {
        buf.writeDouble(msg.startPos.x);
        buf.writeDouble(msg.startPos.y);
        buf.writeDouble(msg.startPos.z);
        buf.writeDouble(msg.endPos.x);
        buf.writeDouble(msg.endPos.y);
        buf.writeDouble(msg.endPos.z);
        buf.writeInt(msg.red);
        buf.writeInt(msg.green);
        buf.writeInt(msg.blue);
    }

    public static SyncBeamPacket decode(FriendlyByteBuf buf) {
        return new SyncBeamPacket(buf);
    }

    public static void handle(SyncBeamPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ClientBeamRenderer.addBeam(msg.startPos, msg.endPos, msg.red, msg.green, msg.blue);
        });
        ctx.get().setPacketHandled(true);
    }
}