package com.marth7th.solidarytinker.shelf.Network.Packet;

import com.marth7th.solidarytinker.event.client.ClientBeamRenderer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class SyncBeamPacket {
    private final UUID attackerUuid;
    private final UUID targetUuid;
    private final Vec3 startPos;
    private final Vec3 endPos;
    private final int red, green, blue;
    private final boolean isMainHand; // 新增字段

    // 构造函数增加参数
    public SyncBeamPacket(UUID attackerUuid, UUID targetUuid, Vec3 startPos, Vec3 endPos, int red, int green, int blue, boolean isMainHand) {
        this.attackerUuid = attackerUuid;
        this.targetUuid = targetUuid;
        this.startPos = startPos;
        this.endPos = endPos;
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.isMainHand = isMainHand;
    }

    public SyncBeamPacket(FriendlyByteBuf buf) {
        this.attackerUuid = buf.readUUID();
        this.targetUuid = buf.readUUID();
        this.startPos = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
        this.endPos = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
        this.red = buf.readInt();
        this.green = buf.readInt();
        this.blue = buf.readInt();
        this.isMainHand = buf.readBoolean(); // 读取 boolean
    }

    public static void encode(SyncBeamPacket msg, FriendlyByteBuf buf) {
        buf.writeUUID(msg.attackerUuid);
        buf.writeUUID(msg.targetUuid);
        buf.writeDouble(msg.startPos.x);
        buf.writeDouble(msg.startPos.y);
        buf.writeDouble(msg.startPos.z);
        buf.writeDouble(msg.endPos.x);
        buf.writeDouble(msg.endPos.y);
        buf.writeDouble(msg.endPos.z);
        buf.writeInt(msg.red);
        buf.writeInt(msg.green);
        buf.writeInt(msg.blue);
        buf.writeBoolean(msg.isMainHand);
    }

    public static SyncBeamPacket decode(FriendlyByteBuf buf) {
        return new SyncBeamPacket(buf);
    }

    public static void handle(SyncBeamPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> ClientBeamRenderer.updateBeam(
                msg.attackerUuid, msg.targetUuid, msg.startPos, msg.endPos,
                msg.red, msg.green, msg.blue, msg.isMainHand
        ));
        ctx.get().setPacketHandled(true);
    }

    // 提供 Getter 方法
    public boolean isMainHand() {
        return isMainHand;
    }
}