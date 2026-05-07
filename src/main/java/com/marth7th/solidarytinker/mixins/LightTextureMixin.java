package com.marth7th.solidarytinker.mixins;

import com.marth7th.solidarytinker.client.Renderer.Halo.HaloClientCache;
import com.marth7th.solidarytinker.client.Renderer.Halo.HaloRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LightTexture.class)
public class LightTextureMixin {
    @Inject(method = "getBrightness", at = @At("RETURN"), cancellable = true)
    private static void boostBrightness(DimensionType p_109241_, int p_109242_, CallbackInfoReturnable<Float> cir) {
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            boolean hasAnyHalo = HaloRegistry.getAllHalos().stream().anyMatch(halo -> HaloClientCache.getHaloState(player.getUUID(), halo.getModifierId()));
            if (hasAnyHalo) {
                cir.setReturnValue(1.0f);
            }
        }
    }
}
