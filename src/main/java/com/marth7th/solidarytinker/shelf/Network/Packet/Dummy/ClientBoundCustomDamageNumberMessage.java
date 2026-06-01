package com.marth7th.solidarytinker.shelf.Network.Packet.Dummy;

import com.marth7th.solidarytinker.client.Handler.ClientDummyPacketHandler;
import com.marth7th.solidarytinker.client.Particle.ParticleType.ExtraDummyParticle;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ClientBoundCustomDamageNumberMessage {
    public final int entityID;
    public final float damage;
    public final String msgid;

    public ClientBoundCustomDamageNumberMessage(FriendlyByteBuf buf) {
        this.entityID = buf.readInt();
        this.damage = buf.readFloat();
        this.msgid = buf.readUtf(32767);
    }

    public ClientBoundCustomDamageNumberMessage(int id, float damage, String msgid) {
        this.entityID = id;
        this.damage = damage;
        this.msgid = msgid;
    }

    public void ToByte(FriendlyByteBuf buf) {
        buf.writeInt(this.entityID);
        buf.writeFloat(this.damage);
        buf.writeUtf(this.msgid);
    }

    public static void handle(ClientBoundCustomDamageNumberMessage msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                ClientDummyPacketHandler.handleCustomDamageNumber(msg);
            });
        });
        ctx.get().setPacketHandled(true);
    }
}
