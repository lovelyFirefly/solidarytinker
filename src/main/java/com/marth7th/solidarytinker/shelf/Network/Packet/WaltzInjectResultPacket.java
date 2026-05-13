package com.marth7th.solidarytinker.shelf.Network.Packet;

import com.marth7th.solidarytinker.client.Screen.WaltzMainScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class WaltzInjectResultPacket {
    private final ResourceLocation attrKey;
    private final float value;

    public WaltzInjectResultPacket(ResourceLocation attrKey, float value) {
        this.attrKey = attrKey;
        this.value = value;
    }

    public WaltzInjectResultPacket(FriendlyByteBuf buf) {
        this.attrKey = buf.readResourceLocation();
        this.value = buf.readFloat();
    }

    public void ToByte(FriendlyByteBuf buf) {
        buf.writeResourceLocation(this.attrKey);
        buf.writeFloat(this.value);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                if (Minecraft.getInstance().screen instanceof WaltzMainScreen mainScreen) {
                    mainScreen.receiveResult(attrKey, value);
                }
            });
        });
        return true;
    }
}
