package com.marth7th.solidarytinker.mixins;

import com.marth7th.solidarytinker.tools.tinkeritem.Soulge.SoulGe;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
    @Redirect(method = "lambda$useItem$5(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/entity/player/Player;"
            + "Lorg/apache/commons/lang3/mutable/MutableObject;I)Lnet/minecraft/network/protocol/Packet;",
            at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemCooldowns;isOnCooldown(Lnet/minecraft/world/item/Item;)Z"))
    private boolean solidarytinker$allowSoulGeUse(ItemCooldowns cooldowns, Item item) {
        return !(item instanceof SoulGe) && cooldowns.isOnCooldown(item);
    }
}
