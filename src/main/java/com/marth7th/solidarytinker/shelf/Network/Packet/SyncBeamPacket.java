package com.marth7th.solidarytinker.shelf.Network.Packet;

import com.marth7th.solidarytinker.event.client.ClientBeamRenderer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class SyncBeamPacket {
    /**
     * 普通射线（无体积，细线渲染）。
     */
    public static final byte STYLE_BEAM = 0;
    /**
     * 奔流水柱（有体积，粗壮且旋转渲染）。
     */
    public static final byte STYLE_TORRENT = 1;

    private final UUID attackerUuid;
    private final UUID targetUuid;
    private final Vec3 startPos;
    private final Vec3 endPos;
    private final int red, green, blue;
    private final boolean isMainHand;
    private final byte style;
    /**
     * 是否无视方块遮挡（zywooplay 词条），服务端已完成不裁剪计算
     */
    private final boolean pierce;

    public SyncBeamPacket(UUID attackerUuid, UUID targetUuid, Vec3 startPos, Vec3 endPos, int red, int green, int blue, boolean isMainHand) {
        this(attackerUuid, targetUuid, startPos, endPos, red, green, blue, isMainHand, STYLE_BEAM, false);
    }

    public SyncBeamPacket(UUID attackerUuid, UUID targetUuid, Vec3 startPos, Vec3 endPos, int red, int green, int blue, boolean isMainHand, byte style) {
        this(attackerUuid, targetUuid, startPos, endPos, red, green, blue, isMainHand, style, false);
    }

    public SyncBeamPacket(UUID attackerUuid, UUID targetUuid, Vec3 startPos, Vec3 endPos, int red, int green, int blue, boolean isMainHand, byte style, boolean pierce) {
        this.attackerUuid = attackerUuid;
        this.targetUuid = targetUuid;
        this.startPos = startPos;
        this.endPos = endPos;
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.isMainHand = isMainHand;
        this.style = style;
        this.pierce = pierce;
    }

    public SyncBeamPacket(FriendlyByteBuf buf) {
        this.attackerUuid = buf.readUUID();
        this.targetUuid = buf.readUUID();
        this.startPos = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
        this.endPos = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
        this.red = buf.readInt();
        this.green = buf.readInt();
        this.blue = buf.readInt();
        this.isMainHand = buf.readBoolean();
        this.style = buf.readByte();
        this.pierce = buf.readBoolean();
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
        buf.writeByte(msg.style);
        buf.writeBoolean(msg.pierce);
    }

    public static SyncBeamPacket decode(FriendlyByteBuf buf) {
        return new SyncBeamPacket(buf);
    }

    public static void handle(SyncBeamPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> ClientBeamRenderer.updateBeam(
                msg.attackerUuid, msg.targetUuid, msg.startPos, msg.endPos,
                msg.red, msg.green, msg.blue, msg.isMainHand, msg.style, msg.pierce
        ));
        ctx.get().setPacketHandled(true);
    }

    public boolean isMainHand() {
        return isMainHand;
    }

    public byte getStyle() {
        return style;
    }

    public boolean isPierce() {
        return pierce;
    }
}
