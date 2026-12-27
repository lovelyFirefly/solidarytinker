package com.marth7th.solidarytinker.shelf.Network.Packet;

import com.marth7th.solidarytinker.tools.tinkeritem.Rapier.PerceptionRapier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 感知刺剑「斩击」请求包（客户端 -> 服务端）。
 * 客户端只在按住感知刺剑、视线正对合法生物且按下 X 键时发送目标实体 id；
 * 服务端会重新做视线/距离/冷却校验，客户端数据不被信任。
 */
public class PerceptionWaltzPacket extends BasePacket {
    private final int targetId;

    public PerceptionWaltzPacket(int targetId) {
        this.targetId = targetId;
    }

    public PerceptionWaltzPacket(FriendlyByteBuf buf) {
        this.targetId = buf.readInt();
    }

    @Override
    public void ToByte(FriendlyByteBuf buf) {
        buf.writeInt(targetId);
    }

    @Override
    public void PacketHandler(Supplier<NetworkEvent.Context> supplier, NetworkEvent.Context context, ServerPlayer player, ServerLevel level) {
        if (!(player.getMainHandItem().getItem() instanceof PerceptionRapier)) return;
        if (!(level.getEntity(targetId) instanceof LivingEntity target)) return;
        if (target == player || !target.isAlive()) return;
        PerceptionRapier.tryStartWaltz(player, target);
    }
}
