package com.marth7th.solidarytinker.client.Particle.ParticleType;

import com.marth7th.solidarytinker.shelf.damagesource.DamageSourceColorEnum;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ExtraDummyParticle extends Particle {
    private static final List<Float> POSITIONS = new ArrayList<>(Arrays.asList(0.0F, -0.25F, 0.12F, -0.12F, 0.25F));
    private static final DecimalFormat DF = new DecimalFormat("#.##");

    private final Font fontRenderer;
    private final String text;
    private final int color;
    private final int darkColor;

    private float fadeout;
    private float prevFadeout;
    private float visualDY;
    private float prevVisualDY;
    private float visualDX;
    private float prevVisualDX;

    public ExtraDummyParticle(ClientLevel clientLevel, double x, double y, double z, double amount, double index, String damageSourceMsgID) {
        super(clientLevel, x, y, z);
        this.fontRenderer = Minecraft.getInstance().font;
        this.fadeout = -1.0F;
        this.prevFadeout = -1.0F;
        this.visualDY = 0.0F;
        this.prevVisualDY = 0.0F;
        this.visualDX = 0.0F;
        this.prevVisualDX = 0.0F;
        this.lifetime = 35;

        int calculatedColor = DamageSourceColorEnum.getHexColor(damageSourceMsgID);

        this.setColor(
                (float) FastColor.ARGB32.red(calculatedColor) / 255.0F,
                (float) FastColor.ARGB32.green(calculatedColor) / 255.0F,
                (float) FastColor.ARGB32.blue(calculatedColor) / 255.0F
        );

        this.color = calculatedColor;

        this.darkColor = FastColor.ARGB32.color(
                255,
                (int) (FastColor.ARGB32.red(calculatedColor) * 0.25F),
                (int) (FastColor.ARGB32.green(calculatedColor) * 0.25F),
                (int) (FastColor.ARGB32.blue(calculatedColor) * 0.25F)
        );

        this.text = DF.format(amount);
        this.yd = 1.0D;
        this.xd = POSITIONS.get((int) (index % (double) POSITIONS.size()));
    }

    @Override
    public void render(VertexConsumer consumer, Camera camera, float partialTicks) {
        Vec3 cameraPos = camera.getPosition();
        float particleX = (float) (Mth.lerp(partialTicks, this.xo, this.x) - cameraPos.x());
        float particleY = (float) (Mth.lerp(partialTicks, this.yo, this.y) - cameraPos.y());
        float particleZ = (float) (Mth.lerp(partialTicks, this.zo, this.z) - cameraPos.z());
        int light = 15728880;
        PoseStack poseStack = new PoseStack();
        poseStack.pushPose();
        poseStack.translate(particleX, particleY, particleZ);
        double distanceFromCam = (new Vec3(particleX, particleY, particleZ)).length();
        double inc = Mth.clamp(distanceFromCam / 32.0D, 0.0D, 5.0D);
        poseStack.translate(0.0D, (1.0D + inc / 4.0D) * Mth.lerp(partialTicks, this.prevVisualDY, this.visualDY), 0.0D);
        float currentFadeout = Mth.lerp(partialTicks, this.prevFadeout, this.fadeout);
        float defScale = 0.006F;
        float scale = defScale * (float) distanceFromCam;
        poseStack.mulPose(camera.rotation());
        poseStack.translate((1.0D + inc) * Mth.lerp(partialTicks, this.prevVisualDX, this.visualDX), 0.0D, 0.0D);
        poseStack.scale(-scale, -scale, scale);
        poseStack.translate(0.0D, 4.0D * (1.0F - currentFadeout), 0.0D);
        poseStack.scale(currentFadeout, currentFadeout, currentFadeout);
        poseStack.translate(0.0D, -distanceFromCam / 10.0D, 0.0D);
        MultiBufferSource.BufferSource buffer = Minecraft.getInstance().renderBuffers().bufferSource();
        RenderSystem.enableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        float xOffset = 0.5F - (float) this.fontRenderer.width(this.text) / 2.0F;
        this.fontRenderer.drawInBatch(this.text, xOffset, 0.0F, this.color, false, poseStack.last().pose(), buffer, false, 0, light);
        poseStack.translate(1.0D, 1.0D, 0.03D);
        this.fontRenderer.drawInBatch(this.text, xOffset, 0.0F, this.darkColor, false, poseStack.last().pose(), buffer, false, 0, light);
        buffer.endBatch();
        poseStack.popPose();
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.age++ >= this.lifetime) {
            this.remove();
        } else {
            float length = 6.0F;
            this.prevFadeout = this.fadeout;
            this.fadeout = (float) this.age > (float) this.lifetime - length ? ((float) this.lifetime - (float) this.age) / length : 1.0F;
            this.prevVisualDY = this.visualDY;
            this.visualDY = (float) ((double) this.visualDY + this.yd);
            this.prevVisualDX = this.visualDX;
            this.visualDX = (float) ((double) this.visualDX + this.xd);
            if (Math.sqrt(Math.pow((double) this.visualDX * 1.5D, 2.0D) + Math.pow((double) (this.visualDY - 1.0F), 2.0D)) < 0.9D) {
                this.yd /= 2.0D;
            } else {
                this.yd = 0.0D;
                this.xd = 0.0D;
            }
        }
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.CUSTOM;
    }
    public static class Factory implements ParticleProvider<SimpleParticleType> {
        public Factory(SpriteSet spriteSet) {
        }

        public Particle createParticle(SimpleParticleType typeIn, ClientLevel worldIn, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            return new ExtraDummyParticle(worldIn, x, y, z, xSpeed, ySpeed,"niko");
        }
    }
}
