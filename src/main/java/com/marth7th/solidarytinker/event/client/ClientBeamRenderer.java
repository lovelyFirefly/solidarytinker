package com.marth7th.solidarytinker.event.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Matrix4f;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.opengl.GL14;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;


@Mod.EventBusSubscriber(value = Dist.CLIENT)
public class ClientBeamRenderer {
    private static final RenderType BEAM_RENDER_TYPE = RenderType.create(
            "solidarytinker_cylinder_beam",
            DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS,
            256,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getPositionColorShader))
                    .setTransparencyState(new RenderStateShard.TransparencyStateShard("translucent_transparency",
                            () -> {
                                RenderSystem.enableBlend();
                                RenderSystem.blendFuncSeparate(
                                        GL14.GL_SRC_ALPHA, GL14.GL_ONE_MINUS_SRC_ALPHA,
                                        GL14.GL_ONE, GL14.GL_ONE_MINUS_SRC_ALPHA
                                );
                            },
                            () -> {
                                RenderSystem.disableBlend();
                                RenderSystem.defaultBlendFunc();
                            }
                    ))
                    .setCullState(new RenderStateShard.CullStateShard(false))
                    .setWriteMaskState(new RenderStateShard.WriteMaskStateShard(true, false))
                    .createCompositeState(false)
    );

    private static final List<BeamData> ACTIVE_BEAMS = new ArrayList<>();

    public static void addBeam(Vec3 start, Vec3 end, int r, int g, int b) {
        ACTIVE_BEAMS.add(new BeamData(start, end, r, g, b, 4));
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            if (ACTIVE_BEAMS.isEmpty()) return;

            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;

            PoseStack poseStack = event.getPoseStack();
            Camera camera = event.getCamera();
            Vec3 cameraPos = camera.getPosition();

            MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
            VertexConsumer buffer = bufferSource.getBuffer(BEAM_RENDER_TYPE);

            poseStack.pushPose();
            poseStack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

            Matrix4f matrix = poseStack.last().pose();

            Iterator<BeamData> iterator = ACTIVE_BEAMS.iterator();
            while (iterator.hasNext()) {
                BeamData beam = iterator.next();
                renderCylinderBeam(buffer, matrix, beam.start, beam.end, beam.r, beam.g, beam.b);
                beam.ticksLeft--;
                if (beam.ticksLeft <= 0) {
                    iterator.remove();
                }
            }

            poseStack.popPose();
            bufferSource.endBatch(BEAM_RENDER_TYPE);
        }
    }

    private static void renderCylinderBeam(VertexConsumer buffer, Matrix4f matrix, Vec3 start, Vec3 end, int r, int g, int b) {
        Vec3 dir = end.subtract(start);
        double length = dir.length();
        if (length < 0.0001) return;
        Vec3 normDir = dir.normalize();

        Vec3 up = Math.abs(normDir.y) > 0.99 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 perp1 = normDir.cross(up).normalize();
        Vec3 perp2 = normDir.cross(perp1).normalize();

        double radius = 0.035;
        int sides = 6;
        int alpha = 180;

        for (int i = 0; i < sides; i++) {
            double angle1 = (i / (double) sides) * Math.PI * 2;
            double angle2 = ((i + 1) / (double) sides) * Math.PI * 2;

            Vec3 offset1 = perp1.scale(Math.cos(angle1) * radius).add(perp2.scale(Math.sin(angle1) * radius));
            Vec3 offset2 = perp1.scale(Math.cos(angle2) * radius).add(perp2.scale(Math.sin(angle2) * radius));

            Vec3 p1 = start.add(offset1);
            Vec3 p2 = start.add(offset2);
            Vec3 p3 = end.add(offset2);
            Vec3 p4 = end.add(offset1);

            buffer.vertex(matrix, (float) p1.x, (float) p1.y, (float) p1.z).color(r, g, b, alpha).endVertex();
            buffer.vertex(matrix, (float) p2.x, (float) p2.y, (float) p2.z).color(r, g, b, alpha).endVertex();
            buffer.vertex(matrix, (float) p3.x, (float) p3.y, (float) p3.z).color(r, g, b, alpha).endVertex();
            buffer.vertex(matrix, (float) p4.x, (float) p4.y, (float) p4.z).color(r, g, b, alpha).endVertex();
        }
    }

    private static class BeamData {
        Vec3 start, end;
        int r, g, b;
        int ticksLeft;

        public BeamData(Vec3 start, Vec3 end, int r, int g, int b, int ticksLeft) {
            this.start = start;
            this.end = end;
            this.r = r;
            this.g = g;
            this.b = b;
            this.ticksLeft = ticksLeft;
        }
    }
}