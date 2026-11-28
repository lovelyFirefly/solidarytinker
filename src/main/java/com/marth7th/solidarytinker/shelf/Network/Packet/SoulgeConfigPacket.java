package com.marth7th.solidarytinker.shelf.Network.Packet;

import com.marth7th.solidarytinker.tools.tinkeritem.Soulge.SoulgeHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.function.Supplier;

public class SoulgeConfigPacket {
    private final int mode;
    private final boolean isSmogMode;
    private final int scale;

    public SoulgeConfigPacket(int mode, boolean isSmogMode, int scale) {
        this.mode = mode;
        this.isSmogMode = isSmogMode;
        this.scale = scale;
    }

    /**
     * 兼容旧调用（只有单头/多头两种状态时使用）。
     */
    public SoulgeConfigPacket(boolean isSingleMode, boolean isSmogMode, int scale) {
        this(isSingleMode ? 1 : 0, isSmogMode, scale);
    }

    public SoulgeConfigPacket(FriendlyByteBuf buf) {
        this.mode = buf.readInt();
        this.isSmogMode = buf.readBoolean();
        this.scale = buf.readInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeInt(mode);
        buf.writeBoolean(isSmogMode);
        buf.writeInt(scale);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender != null) {
                IToolStackView tool = ToolStack.from(sender.getMainHandItem());
                SoulgeHelper.setMode(tool, mode);
                SoulgeHelper.setSmogMode(tool, isSmogMode);
                SoulgeHelper.setExtraBurnScale(tool, scale);
            }
        });
        context.setPacketHandled(true);
    }
}
