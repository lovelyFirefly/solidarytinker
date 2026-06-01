package com.marth7th.solidarytinker.client.Handler;

import com.marth7th.solidarytinker.client.Particle.ParticleType.ExtraDummyParticle;
import com.marth7th.solidarytinker.shelf.Network.Packet.Dummy.ClientBoundCustomDamageNumberMessage;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

public class ClientDummyPacketHandler {
    public static void handleCustomDamageNumber(ClientBoundCustomDamageNumberMessage msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Entity entity = mc.level.getEntity(msg.entityID);
        if (entity instanceof TargetDummyEntity dummy) {
            ExtraDummyParticle customParticle = new ExtraDummyParticle(
                    mc.level,
                    dummy.getX(),
                    dummy.getY() + 1.2D,
                    dummy.getZ(),
                    msg.damage,
                    dummy.tickCount,
                    msg.msgid
            );
            mc.particleEngine.add(customParticle);
        }
    }
}
