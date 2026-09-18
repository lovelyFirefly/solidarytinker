package com.marth7th.solidarytinker.client.Renderer.Halo;




import com.marth7th.solidarytinker.client.Renderer.HaloRenderLogic;
import com.marth7th.solidarytinker.register.SolidarytinkerModifiers;

import com.marth7th.solidarytinker.Solidarytinker;
import com.marth7th.solidarytinker.Util.Method.ModifierLevel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierId;

import java.util.function.Supplier;

public enum HaloRendererEnum implements HaloRendererUtil {
    HOSHINO(SolidarytinkerModifiers.ABSOLUTEJUSTICE_STATIC_MODIFIER, "hoshino"),
    AZUSA(SolidarytinkerModifiers.azusaHaloStaticModifier, "azusa"),
    REISA(SolidarytinkerModifiers.reisaHaloStaticModifier, "reisa"),
    NATSU(SolidarytinkerModifiers.natsuHaloStaticModifier, "natsu"),
    AL1S(SolidarytinkerModifiers.al1sHaloStaticModifier, "al1s"),
    MARI(SolidarytinkerModifiers.LITTLE_CAT_STATIC_MODIFIER, "mari");
    private final Supplier<Modifier> modifierSupplier;
    private final ResourceLocation texture;
    private Modifier cachedModifier;

    HaloRendererEnum(Supplier<Modifier> modifierSupplier, String textureName) {
        this.modifierSupplier = modifierSupplier;
        this.texture = Solidarytinker.getResource("textures/halo/" + textureName + ".png");
    }

    public Modifier getModifier() {
        if (cachedModifier == null) {
            cachedModifier = modifierSupplier.get();
        }
        return cachedModifier;
    }

    @Override
    public ResourceLocation getTexture() {
        return texture;
    }

    @Override
    public @Nullable ResourceLocation getModelLocation() {
        return null;
    }

    @Override
    public boolean checkClientRenderCondition(Player player) {
        return ModifierLevel.getAllSlotModifierLevel(player, this.getModifierId()) > 0;
    }

    @Override
    public void render(PoseStack poseStack, Player player, float partialTick, MultiBufferSource bufferSource) {
        HaloRenderLogic.renderCompleteDynamicHaloHorizontal(poseStack, player, partialTick, getTexture(), bufferSource);
    }


    @Override
    public ModifierId getModifierId() {
        return getModifier().getId();
    }
}
