package com.marth7th.solidarytinker.mixins;

import com.marth7th.solidarytinker.event.common.DwarfIngotTracker;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    // In-place stack replacements do not fire a second EntityJoinLevelEvent.
    @Inject(method = "setItem", at = @At("RETURN"))
    private void solidarytinker$trackReplacement(ItemStack stack, CallbackInfo ci) {
        ItemEntity item = (ItemEntity) (Object) this;
        if (item.isAddedToWorld() && !item.level.isClientSide) DwarfIngotTracker.update(item);
    }
}
