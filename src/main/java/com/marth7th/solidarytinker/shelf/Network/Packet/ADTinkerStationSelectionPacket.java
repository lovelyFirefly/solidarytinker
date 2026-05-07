package com.marth7th.solidarytinker.shelf.Network.Packet;

import com.marth7th.solidarytinker.entity.AdvancedTinkerStationContainerMenu;
import com.marth7th.solidarytinker.shelf.energy.Cache.ClientEnergyData;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;
import slimeknights.tconstruct.library.tools.layout.StationSlotLayout;
import slimeknights.tconstruct.library.tools.layout.StationSlotLayoutLoader;

import java.util.function.Supplier;
public class ADTinkerStationSelectionPacket {
    private final ResourceLocation layoutName;

    public ADTinkerStationSelectionPacket(ResourceLocation layoutName) {
        this.layoutName = layoutName;
    }

    public ADTinkerStationSelectionPacket(FriendlyByteBuf buf) {
        this.layoutName = buf.readResourceLocation();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeResourceLocation(layoutName);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            // 获取发送数据包的服务器玩家
            var player = context.getSender();
            if (player == null) return;

            // 检查玩家当前打开的容器是否是我们的 AdvancedTinkerStation
            if (player.containerMenu instanceof AdvancedTinkerStationContainerMenu menu) {
                // 1. 获取对应的布局数据
                StationSlotLayout layout = StationSlotLayoutLoader.getInstance().get(layoutName);

                if (layout != null) {
                    // 2. 调用服务器端 Container 的布局更新逻辑
                    // 这一步决定了服务器是否认为该位置有槽位，能否放入物品
                    menu.setToolSelection(layout);
                }
            }
        });
        context.setPacketHandled(true);
    }
}