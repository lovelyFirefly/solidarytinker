package com.marth7th.solidarytinker.mixins;

import com.marth7th.solidarytinker.tools.tinkeritem.Soulge.SoulGe;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {
    @Redirect(method = "useItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemCooldowns;isOnCooldown(Lnet/minecraft/world/item/Item;)Z"))
    private boolean solidarytinker$allowSoulGeUse(ItemCooldowns cooldowns, Item item) {
        return !(item instanceof SoulGe) && cooldowns.isOnCooldown(item);
    }
}
