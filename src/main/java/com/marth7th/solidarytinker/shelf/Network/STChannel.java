package com.marth7th.solidarytinker.shelf.Network;

import com.marth7th.solidarytinker.shelf.Network.Packet.*;
import com.marth7th.solidarytinker.shelf.Network.Packet.Dummy.ClientBoundCustomDamageNumberMessage;
import com.marth7th.solidarytinker.Solidarytinker;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class STChannel {
    public static int packetID = 0;
    private static SimpleChannel INSTANCE;

    public static int id() {
        return packetID++;
    }

    public static void register() {
        SimpleChannel net = NetworkRegistry.ChannelBuilder
                .named(new ResourceLocation(Solidarytinker.MOD_ID, "messages"))
                .networkProtocolVersion(() -> "1.0")
                .clientAcceptedVersions(s -> true)
                .serverAcceptedVersions(s -> true)
                .simpleChannel();
        //mekatool
        net.messageBuilder(MekaKeyBoardPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(MekaKeyBoardPacket::new)
                .encoder(MekaKeyBoardPacket::ToByte)
                .consumerMainThread(MekaKeyBoardPacket::handle)
                .add();
        //魂戈
        net.messageBuilder(SoulGeAttackPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(SoulGeAttackPacket::new)
                .encoder(SoulGeAttackPacket::ToByte)
                .consumerMainThread(SoulGeAttackPacket::handle)
                .add();
        //能量
        net.messageBuilder(EnergyChangePacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(EnergyChangePacket::new)
                .encoder(EnergyChangePacket::ToByte)
                .consumerMainThread(EnergyChangePacket::handle)
                .add();
        net.messageBuilder(NumberBlockChangePacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(NumberBlockChangePacket::new)
                .encoder(NumberBlockChangePacket::ToByte)
                .consumerMainThread(NumberBlockChangePacket::handle)
                .add();
        net.messageBuilder(StagnationUpdatePacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(StagnationUpdatePacket::new)
                .encoder(StagnationUpdatePacket::ToByte)
                .consumerMainThread(StagnationUpdatePacket::handle)
                .add();
        net.messageBuilder(RunItemActivationPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(RunItemActivationPacket::new)
                .encoder(RunItemActivationPacket::ToByte)
                .consumerMainThread(RunItemActivationPacket::handle)
                .add();
        net.messageBuilder(HaloUpdatePacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(HaloUpdatePacket::new)
                .encoder(HaloUpdatePacket::toByte)
                .consumerMainThread(HaloUpdatePacket::handle)
                .add();
        net.messageBuilder(SoulgeConfigPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(SoulgeConfigPacket::new)
                .encoder(SoulgeConfigPacket::toBytes)
                .consumerMainThread(SoulgeConfigPacket::handle)
                .add();
        net.messageBuilder(MikaSwordSyncPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(MikaSwordSyncPacket::new)
                .encoder(MikaSwordSyncPacket::ToByte)
                .consumerMainThread(MikaSwordSyncPacket::handle)
                .add();
        net.messageBuilder(ADTinkerStationSelectionPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(ADTinkerStationSelectionPacket::new)
                .encoder(ADTinkerStationSelectionPacket::encode)
                .consumerMainThread(ADTinkerStationSelectionPacket::handle)
                .add();
        net.messageBuilder(WaltzInjectMagicPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(WaltzInjectMagicPacket::new)
                .encoder(WaltzInjectMagicPacket::ToByte)
                .consumerMainThread(WaltzInjectMagicPacket::handle)
                .add();
        net.messageBuilder(WaltzInjectResultPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(WaltzInjectResultPacket::new)
                .encoder(WaltzInjectResultPacket::ToByte)
                .consumerMainThread(WaltzInjectResultPacket::handle)
                .add();
        net.messageBuilder(ClientBoundCustomDamageNumberMessage.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(ClientBoundCustomDamageNumberMessage::new)
                .encoder(ClientBoundCustomDamageNumberMessage::ToByte)
                .consumerMainThread(ClientBoundCustomDamageNumberMessage::handle)
                .add();
        net.messageBuilder(SyncBeamPacket.class, id(), NetworkDirection.PLAY_TO_CLIENT)
                .decoder(SyncBeamPacket::new)
                .encoder(SyncBeamPacket::encode)
                .consumerMainThread(SyncBeamPacket::handle)
                .add();
        INSTANCE = net;
    }

    public static <MSG> void SendToServer(MSG msg) {
        INSTANCE.sendToServer(msg);
    }

    public static <MSG> void SendToPlayer(MSG msg, ServerPlayer player) {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), msg);
    }

    public static <MSG> void sendToClient(MSG msg) {
        INSTANCE.send(PacketDistributor.ALL.noArg(), msg);
    }

    public static <MSG> void sendToTrackingAndSelf(MSG msg, ServerPlayer player) {
        INSTANCE.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), msg);
    }
    public static <MSG> void sendToTracking(MSG msg, Entity entity) {
        INSTANCE.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), msg);
    }

    public STChannel() {
    }
}
