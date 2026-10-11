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

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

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
                                com.mojang.blaze3d.systems.RenderSystem.enableBlend();
                                com.mojang.blaze3d.systems.RenderSystem.blendFuncSeparate(
                                        GL14.GL_SRC_ALPHA, GL14.GL_ONE_MINUS_SRC_ALPHA,
                                        GL14.GL_ONE, GL14.GL_ONE_MINUS_SRC_ALPHA
                                );
                            },
                            () -> {
                                com.mojang.blaze3d.systems.RenderSystem.disableBlend();
                                com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
                            }
                    ))
                    .setCullState(new RenderStateShard.CullStateShard(false))
                    .setWriteMaskState(new RenderStateShard.WriteMaskStateShard(true, false))
                    .createCompositeState(false)
    );

    private static final Map<BeamKey, BeamData> ACTIVE_BEAMS = new ConcurrentHashMap<>();

    public static void updateBeam(UUID attackerUuid, UUID targetUuid, Vec3 start, Vec3 end, int r, int g, int b) {
        BeamKey key = new BeamKey(attackerUuid, targetUuid);
        BeamData beam = ACTIVE_BEAMS.get(key);
        long currentTime = System.currentTimeMillis();
        if (beam == null) {
            ACTIVE_BEAMS.put(key, new BeamData(start, end, r, g, b, currentTime));
        } else {
            beam.start = start;
            beam.end = end;
            beam.r = r;
            beam.g = g;
            beam.b = b;
            beam.lastUpdateTime = currentTime; // 刷新最后更新时间
        }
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
            long currentTime = System.currentTimeMillis();

            Iterator<Map.Entry<BeamKey, BeamData>> iterator = ACTIVE_BEAMS.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<BeamKey, BeamData> entry = iterator.next();
                BeamData beam = entry.getValue();

                // 计算距离上次收到服务端包过去了多少毫秒
                long elapsed = currentTime - beam.lastUpdateTime;

                // 规定：如果超过 100 毫秒（约 2 个 tick）没收到新包，开始进行持续 300 毫秒（约 6 ticks）的渐隐淡出
                long fadeDuration = 300;
                if (elapsed > 100) {
                    long fadeElapsed = elapsed - 100;
                    if (fadeElapsed >= fadeDuration) {
                        iterator.remove(); // 超过淡出时间，彻底移除
                        continue;
                    } else {
                        // 修复：补全了减号和乘号，线性计算透明度 (从 180 渐变到 0)
                        float progress = 1.0f - ((float) fadeElapsed / fadeDuration);
                        int currentAlpha = (int) (180 * progress);

                        if (currentAlpha > 0) {
                            renderCylinderBeam(buffer, matrix, beam.start, beam.end, beam.r, beam.g, beam.b, currentAlpha);
                        }
                    }
                } else {
                    // 正常状态：保持全满透明度渲染
                    renderCylinderBeam(buffer, matrix, beam.start, beam.end, beam.r, beam.g, beam.b, 180);
                }
            }

            poseStack.popPose();
            bufferSource.endBatch(BEAM_RENDER_TYPE);
        }
    }

    private static void renderCylinderBeam(VertexConsumer buffer, Matrix4f matrix, Vec3 start, Vec3 end, int r, int g, int b, int alpha) {
        Vec3 dir = end.subtract(start);
        double length = dir.length();
        if (length < 0.0001) return;
        Vec3 normDir = dir.normalize();

        Vec3 up = Math.abs(normDir.y) > 0.99 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 perp1 = normDir.cross(up).normalize();
        Vec3 perp2 = normDir.cross(perp1).normalize();

        double radius = 0.035;
        int sides = 6;

        for (int i = 0; i < sides; i++) {
            // 修复：补全了 * 2 乘法符号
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

    private record BeamKey(UUID attackerUuid, UUID targetUuid) {}

    private static class BeamData {
        Vec3 start, end;
        int r, g, b;
        long lastUpdateTime;

        public BeamData(Vec3 start, Vec3 end, int r, int g, int b, long lastUpdateTime) {
            this.start = start;
            this.end = end;
            this.r = r;
            this.g = g;
            this.b = b;
            this.lastUpdateTime = lastUpdateTime;
        }
    }
}