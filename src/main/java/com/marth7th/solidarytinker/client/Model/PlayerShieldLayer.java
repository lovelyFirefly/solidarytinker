package com.marth7th.solidarytinker.client.Model;

import com.marth7th.solidarytinker.register.SolidarytinkerModelLayers;
import com.marth7th.solidarytinker.Solidarytinker;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public class PlayerShieldLayer<T extends Player, M extends PlayerModel<T>> extends RenderLayer<T, M> {
    private final ShieldModel<T> model;
    private static final ResourceLocation WITHER_ARMOR_LOCATION = Solidarytinker.getResource("textures/entity/shield.png");

    public PlayerShieldLayer(RenderLayerParent<T, M> pRenderer, EntityModelSet pModelSet) {
        super(pRenderer);
        this.model = new ShieldModel<>(pModelSet.bakeLayer(SolidarytinkerModelLayers.SHIELD_LAYER));
    }

    @Override
    public void render(PoseStack pMatrixStack, MultiBufferSource pBuffer, int pPackedLight, T pLivingEntity, float pLimbSwing, float pLimbSwingAmount, float pPartialTicks, float pAgeInTicks, float pNetHeadYaw, float pHeadPitch) {
//        if (pLivingEntity.getMainHandItem().is(solidarytinkerItem.soulge.get())) {
//            float f = (float)pLivingEntity.tickCount + pPartialTicks;
//            this.getParentModel().copyPropertiesTo(this.model);
//            VertexConsumer vertexconsumer = pBuffer.getBuffer(
//                    RenderType.energySwirl(WITHER_ARMOR_LOCATION, f * 0.01F % 1.0F, f * 0.01F % 1.0F)
//            );
//            pMatrixStack.pushPose();
//
//            pMatrixStack.translate(0.0D, 0.5D, 0.0D);
//            pMatrixStack.scale(1.5F, 1.5F, 1.5F);
//            this.model.setupAnim(pLivingEntity, pLimbSwing, pLimbSwingAmount, pAgeInTicks, pNetHeadYaw, pHeadPitch);
//            this.model.renderToBuffer(pMatrixStack, vertexconsumer, pPackedLight, OverlayTexture.NO_OVERLAY, 0.5F, 0.5F, 1.0F, 1.0F);
//
//            pMatrixStack.popPose();
//        }
    }
}
