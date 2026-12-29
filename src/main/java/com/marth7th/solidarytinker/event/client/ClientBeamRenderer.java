package com.marth7th.solidarytinker.event.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Matrix4f;
import com.marth7th.solidarytinker.shelf.Network.Packet.SyncBeamPacket;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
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

    /**
     * 奔流水柱穿过方块时使用的 RenderType：关闭深度测试，保证被墙挡住的部分也能看见。
     */
    private static final RenderType BEAM_THROUGH_RENDER_TYPE = RenderType.create(
            "solidarytinker_cylinder_beam_through",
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
                    .setDepthTestState(new RenderStateShard.DepthTestStateShard("always", GL11.GL_ALWAYS))
                    .createCompositeState(false)
    );

    /**
     * 奔流水柱的半径，约 1 格。
     */
    private static final double TORRENT_RADIUS = 1.0D;

    /**
     * 手部起点相对眼睛的偏移：略微向下、向前，再横向偏到持武器的那只手。
     */
    private static final double HAND_DOWN = 0.30D;
    private static final double HAND_FORWARD = 2.30D;
    private static final double HAND_SIDE = 1.50D;

    private static final Map<BeamKey, BeamData> ACTIVE_BEAMS = new ConcurrentHashMap<>();


    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;

            PoseStack poseStack = event.getPoseStack();
            Camera camera = event.getCamera();
            Vec3 cameraPos = camera.getPosition();

            MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
            VertexConsumer buffer = bufferSource.getBuffer(BEAM_RENDER_TYPE);
            VertexConsumer throughBuffer = bufferSource.getBuffer(BEAM_THROUGH_RENDER_TYPE);

            poseStack.pushPose();
            poseStack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

            Matrix4f matrix = poseStack.last().pose();
            long currentTime = System.currentTimeMillis();

            Iterator<Map.Entry<BeamKey, BeamData>> iterator = ACTIVE_BEAMS.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<BeamKey, BeamData> entry = iterator.next();
                BeamKey key = entry.getKey();
                BeamData beam = entry.getValue();

                boolean isLocalOwner = key.attackerUuid().equals(mc.player.getUUID());

                long elapsed = currentTime - beam.lastUpdateTime;
                long fadeDuration = 300;

                int beamAlpha = 180;
                if (elapsed > 100) {
                    long fadeElapsed = elapsed - 100;
                    if (fadeElapsed >= fadeDuration) {
                        iterator.remove();
                        continue;
                    }
                    beamAlpha = (int) (180 * (1.0f - (float) fadeElapsed / fadeDuration));
                }
                if (beamAlpha <= 0) {
                    continue;
                }

                if (beam.style == SyncBeamPacket.STYLE_TORRENT) {
                    // 奔流模式：独立渲染，起点在武器手前方，落点按当前瞄准方向重新裁剪
                    Vec3 torrentStart = beam.start;
                    Vec3 torrentEnd = beam.end;
                    boolean pierce = beam.pierce;
                    if (isLocalOwner) {
                        float partialTick = mc.getPartialTick();
                        Vec3 eyePos = mc.player.getEyePosition(partialTick);
                        Vec3 look = mc.player.getViewVector(partialTick);
                        Vec3 side = sideVector(look);
                        Vec3 aimOrigin = eyePos
                                .add(look.scale(0.35))
                                .add(side.scale(beam.isMainHand ? -0.25 : 0.25))
                                .add(0, 0.05, 0);

                        double beamLength = beam.end.distanceTo(beam.start);
                        // zywooplay 词条下水柱无视方块，长度直接取服务端同步的全长
                        torrentEnd = pierce
                                ? aimOrigin.add(look.scale(Math.max(0.0D, beamLength)))
                                : projectEnd(mc, aimOrigin, look, beamLength);
                        torrentStart = handPosition(mc.player, look, side, beam.isMainHand, partialTick);
                        // 落点很近时把起点沿视线收回来，避免柱体反向
                        double startAlong = torrentStart.subtract(aimOrigin).dot(look);
                        double maxStartAlong = torrentEnd.subtract(aimOrigin).dot(look) - 0.35D;
                        if (startAlong > maxStartAlong) {
                            torrentStart = torrentStart.add(look.scale(startAlong - maxStartAlong));
                        }
                    }
                    renderTorrentBeam(buffer, matrix, torrentStart, torrentEnd, beam.r, beam.g, beam.b, beamAlpha, currentTime);
                    if (pierce) {
                        // 穿透时额外画一层关闭深度的虚影，让被方块挡住的部分也能看见
                        renderTorrentBeam(throughBuffer, matrix, torrentStart, torrentEnd, beam.r, beam.g, beam.b,
                                Math.max(40, beamAlpha * 55 / 100), currentTime);
                    }
                } else {
                    // 单头 / 多头射线：保持最初的渲染逻辑，起点只从眼睛前方一点点出发
                    Vec3 rayStart = beam.start;
                    if (isLocalOwner) {
                        float partialTick = mc.getPartialTick();
                        Vec3 eyePos = mc.player.getEyePosition(partialTick);
                        Vec3 look = mc.player.getViewVector(partialTick);
                        Vec3 right = new Vec3(0, 1, 0).cross(look).normalize();
                        double sideOffset = beam.isMainHand ? -0.25 : 0.25;
                        rayStart = eyePos
                                .add(look.scale(0.35))
                                .add(right.scale(sideOffset))
                                .add(0, 0.05, 0);
                    }
                    renderCylinderBeam(buffer, matrix, rayStart, beam.end, beam.r, beam.g, beam.b, beamAlpha);
                }
            }
            poseStack.popPose();
            bufferSource.endBatch(BEAM_RENDER_TYPE);
            bufferSource.endBatch(BEAM_THROUGH_RENDER_TYPE);
        }
    }

    /**
     * 水平方向向量，指向玩家左侧（与原有射线偏移的约定保持一致）。
     */
    private static Vec3 sideVector(Vec3 look) {
        Vec3 side = new Vec3(0, 1, 0).cross(look);
        if (side.lengthSqr() < 1.0E-4D) {
            return new Vec3(1, 0, 0);
        }
        return side.normalize();
    }

    /**
     * 持武器那只手的近似位置：主手在右侧，副手在左侧。
     */
    private static Vec3 handPosition(LocalPlayer player, Vec3 look, Vec3 side, boolean mainHand, float partialTick) {
        return player.getEyePosition(partialTick)
                .add(0, -HAND_DOWN, 0)
                .add(look.scale(HAND_FORWARD))
                .add(side.scale(mainHand ? -HAND_SIDE : HAND_SIDE));
    }

    /**
     * 把射线终点裁剪到方块上，长度不超过服务端同步过来的柱体长度。
     */
    private static Vec3 projectEnd(Minecraft mc, Vec3 start, Vec3 look, double length) {
        Vec3 desired = start.add(look.scale(Math.max(0.0D, length)));
        if (mc.level == null) return desired;
        HitResult hit = mc.level.clip(new ClipContext(start, desired, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
        return hit.getType() == HitResult.Type.MISS ? desired : hit.getLocation();
    }

    private static void renderCylinderBeam(VertexConsumer buffer, Matrix4f matrix, Vec3 start, Vec3 end, int r, int g, int b, int alpha) {
        Vec3 dir = end.subtract(start);
        double length = dir.length();
        if (length < 0.0001) return;
        Vec3 normDir = dir.normalize();

        Vec3 up = Math.abs(normDir.y) > 0.99 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 perp1 = normDir.cross(up).normalize();
        Vec3 perp2 = normDir.cross(perp1).normalize();

        renderTube(buffer, matrix, start, end, perp1, perp2, 0.02, BEAM, r, g, b, alpha);
    }

    private static final Circle BEAM = new Circle(6);
    private static final Circle CORE = new Circle(16);
    private static final Circle OUTER = new Circle(24);
    private static final Circle DISK = new Circle(32);

    private static final class Circle {
        private final double[] cos, sin;

        Circle(int sides) {
            cos = new double[sides + 1];
            sin = new double[sides + 1];
            for (int i = 0; i <= sides; i++) {
                double angle = (i / (double) sides) * Math.PI * 2;
                cos[i] = Math.cos(angle);
                sin[i] = Math.sin(angle);
            }
        }

        Vec3 offset(int i, Vec3 x, Vec3 y, double radius) {
            return x.scale(cos[i] * radius).add(y.scale(sin[i] * radius));
        }
    }

    /**
     * 奔流水柱：外层半透明粗柱 + 内层亮芯 + 旋转的螺旋水带。
     */
    private static void renderTorrentBeam(VertexConsumer buffer, Matrix4f matrix, Vec3 start, Vec3 end, int r, int g, int b, int alpha, long time) {
        Vec3 dir = end.subtract(start);
        double length = dir.length();
        if (length < 0.0001) return;
        Vec3 normDir = dir.normalize();

        Vec3 up = Math.abs(normDir.y) > 0.99 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 perp1 = normDir.cross(up).normalize();
        Vec3 perp2 = normDir.cross(perp1).normalize();

        // 外层：半透明水体，营造有体积的柱状观感
        renderTube(buffer, matrix, start, end, perp1, perp2, TORRENT_RADIUS, OUTER, r, g, b, (int) (alpha * 0.35F));
        // 中层：更亮的水流
        renderTube(buffer, matrix, start, end, perp1, perp2, TORRENT_RADIUS * 0.62D, CORE,
                Math.min(255, r + 40), Math.min(255, g + 40), Math.min(255, b + 40), (int) (alpha * 0.45F));

        // 旋转角度随时间推进，持续释放时整根柱子会转起来
        float spin = (time % 60000L) / 1000.0F * 7.5F;
        renderHelix(buffer, matrix, start, end, normDir, perp1, perp2, TORRENT_RADIUS * 0.95D, spin, length, r, g, b, alpha);
        renderHelix(buffer, matrix, start, end, normDir, perp1, perp2, TORRENT_RADIUS * 0.80D, -spin * 1.25F + 2.1F, length,
                Math.min(255, r + 30), Math.min(255, g + 30), Math.min(255, b + 30), (int) (alpha * 0.9F));

        // 发射口切面：比柱体剖面更大的圆盘，纹路反向旋转
        renderLaunchDisk(buffer, matrix, start, perp1, perp2, r, g, b, alpha, time);
    }

    private static void renderTube(VertexConsumer buffer, Matrix4f matrix, Vec3 start, Vec3 end, Vec3 perp1, Vec3 perp2,
                                   double radius, Circle circle, int r, int g, int b, int alpha) {
        Vec3 offset = circle.offset(0, perp1, perp2, radius);
        Vec3 p2 = start.add(offset);
        Vec3 p3 = end.add(offset);
        for (int i = 1; i < circle.cos.length; i++) {
            Vec3 p1 = p2;
            Vec3 p4 = p3;
            offset = circle.offset(i, perp1, perp2, radius);
            p2 = start.add(offset);
            p3 = end.add(offset);

            buffer.vertex(matrix, (float) p1.x, (float) p1.y, (float) p1.z).color(r, g, b, alpha).endVertex();
            buffer.vertex(matrix, (float) p2.x, (float) p2.y, (float) p2.z).color(r, g, b, alpha).endVertex();
            buffer.vertex(matrix, (float) p3.x, (float) p3.y, (float) p3.z).color(r, g, b, alpha).endVertex();
            buffer.vertex(matrix, (float) p4.x, (float) p4.y, (float) p4.z).color(r, g, b, alpha).endVertex();
        }
    }

    /**
     * 沿柱体盘旋的水带，twist 让水带沿长度方向绕 2 圈。
     */
    private static void renderHelix(VertexConsumer buffer, Matrix4f matrix, Vec3 start, Vec3 end, Vec3 normDir, Vec3 perp1, Vec3 perp2,
                                    double radius, float spin, double length, int r, int g, int b, int alpha) {
        int segments = Math.max(6, (int) (length * 2.0D));
        double twists = 2.0D * Math.PI * 2.0D;
        double ribbonHalfWidth = 0.12D;

        Vec3 p3 = null, p4 = null;
        for (int i = 0; i <= segments; i++) {
            double t = i / (double) segments;
            double angle = spin + t * twists;
            double cos = Math.cos(angle), sin = Math.sin(angle);
            Vec3 center = start.add(normDir.scale(length * t));
            Vec3 radial = perp1.scale(cos).add(perp2.scale(sin));
            Vec3 tangent = perp1.scale(-sin).add(perp2.scale(cos));
            Vec3 middle = center.add(radial.scale(radius));
            Vec3 half = tangent.scale(ribbonHalfWidth);
            Vec3 p1 = p4, p2 = p3;
            p3 = middle.add(half);
            p4 = middle.subtract(half);
            if (i == 0) continue;
            double t1 = (i - 1) / (double) segments;

            // 柱体两端稍微收窄，避免生硬的切面
            int a1Color = (int) (alpha * Math.min(1.0D, Math.min(t1, 1.0D - t1) * 6.0D + 0.35D));

            buffer.vertex(matrix, (float) p1.x, (float) p1.y, (float) p1.z).color(r, g, b, a1Color).endVertex();
            buffer.vertex(matrix, (float) p2.x, (float) p2.y, (float) p2.z).color(r, g, b, a1Color).endVertex();
            buffer.vertex(matrix, (float) p3.x, (float) p3.y, (float) p3.z).color(r, g, b, a1Color).endVertex();
            buffer.vertex(matrix, (float) p4.x, (float) p4.y, (float) p4.z).color(r, g, b, a1Color).endVertex();
        }
    }


    /**
     * 发射口切面：面积略大于柱体剖面的圆盘。
     * 盘面纹路由“内接等边三角形 + 三条边向外伸出的瘦等腰三角形”组成三叶形，
     * 并且朝柱体旋转的反方向转动。
     */
    private static void renderLaunchDisk(VertexConsumer buffer, Matrix4f matrix, Vec3 center, Vec3 perp1, Vec3 perp2,
                                         int r, int g, int b, int alpha, long time) {
        double diskRadius = TORRENT_RADIUS * 1.45D;
        double patternSpin = -((time % 60000L) / 1000.0D) * 6.0D;

        // 盘面：靠近圆心更淡，外圈略亮一点，看起来像一层薄水膜
        renderDiskRing(buffer, matrix, center, perp1, perp2, 0.0D, diskRadius * 0.86D, r, g, b, (int) (alpha * 0.12F));
        renderDiskRing(buffer, matrix, center, perp1, perp2, diskRadius * 0.86D, diskRadius, r, g, b, (int) (alpha * 0.22F));

        int patternR = Math.min(255, r + 70);
        int patternG = Math.min(255, g + 55);
        int patternB = Math.min(255, b + 35);
        double triRadius = diskRadius * 0.52D;

        Vec3[] tri = new Vec3[3];
        for (int i = 0; i < 3; i++) {
            double angle = patternSpin + i * (Math.PI * 2.0D / 3.0D);
            tri[i] = center.add(perp1.scale(Math.cos(angle) * triRadius)).add(perp2.scale(Math.sin(angle) * triRadius));
        }
        // 等边三角形本体
        fillTriangle(buffer, matrix, tri[0], tri[1], tri[2], patternR, patternG, patternB, (int) (alpha * 0.20F));

        // 三条边各自向外伸出的瘦等腰三角形
        for (int i = 0; i < 3; i++) {
            Vec3 a = tri[i];
            Vec3 c = tri[(i + 1) % 3];
            Vec3 mid = a.add(c).scale(0.5D);
            Vec3 outward = mid.subtract(center);
            if (outward.lengthSqr() < 1.0E-6D) {
                continue;
            }
            outward = outward.normalize();
            Vec3 baseA = mid.add(a.subtract(mid).scale(0.82D));
            Vec3 baseB = mid.add(c.subtract(mid).scale(0.82D));
            Vec3 apex = mid.add(outward.scale(diskRadius * 0.44D));
            fillTriangle(buffer, matrix, baseA, baseB, apex, patternR, patternG, patternB, (int) (alpha * 0.45F));
        }
    }

    private static void renderDiskRing(VertexConsumer buffer, Matrix4f matrix, Vec3 center, Vec3 perp1, Vec3 perp2,
                                       double innerRadius, double outerRadius,
                                       int r, int g, int b, int alpha) {
        Vec3 dir = DISK.offset(0, perp1, perp2, 1);
        Vec3 p2 = center.add(dir.scale(innerRadius));
        Vec3 p3 = center.add(dir.scale(outerRadius));
        for (int i = 1; i < DISK.cos.length; i++) {
            Vec3 p1 = p2;
            Vec3 p4 = p3;
            dir = DISK.offset(i, perp1, perp2, 1);
            p2 = center.add(dir.scale(innerRadius));
            p3 = center.add(dir.scale(outerRadius));

            buffer.vertex(matrix, (float) p1.x, (float) p1.y, (float) p1.z).color(r, g, b, alpha).endVertex();
            buffer.vertex(matrix, (float) p2.x, (float) p2.y, (float) p2.z).color(r, g, b, alpha).endVertex();
            buffer.vertex(matrix, (float) p3.x, (float) p3.y, (float) p3.z).color(r, g, b, alpha).endVertex();
            buffer.vertex(matrix, (float) p4.x, (float) p4.y, (float) p4.z).color(r, g, b, alpha).endVertex();
        }
    }

    private static void fillTriangle(VertexConsumer buffer, Matrix4f matrix, Vec3 a, Vec3 b, Vec3 c,
                                     int r, int g, int bl, int alpha) {
        buffer.vertex(matrix, (float) a.x, (float) a.y, (float) a.z).color(r, g, bl, alpha).endVertex();
        buffer.vertex(matrix, (float) b.x, (float) b.y, (float) b.z).color(r, g, bl, alpha).endVertex();
        buffer.vertex(matrix, (float) c.x, (float) c.y, (float) c.z).color(r, g, bl, alpha).endVertex();
    }

    private record BeamKey(UUID attackerUuid, UUID targetUuid) {
    }

    public static void updateBeam(UUID attackerUuid, UUID targetUuid, Vec3 start, Vec3 end, int r, int g, int b, boolean isMainHand) {
        updateBeam(attackerUuid, targetUuid, start, end, r, g, b, isMainHand, SyncBeamPacket.STYLE_BEAM, false);
    }

    public static void updateBeam(UUID attackerUuid, UUID targetUuid, Vec3 start, Vec3 end, int r, int g, int b, boolean isMainHand, byte style) {
        updateBeam(attackerUuid, targetUuid, start, end, r, g, b, isMainHand, style, false);
    }

    public static void updateBeam(UUID attackerUuid, UUID targetUuid, Vec3 start, Vec3 end, int r, int g, int b, boolean isMainHand, byte style, boolean pierce) {
        BeamKey key = new BeamKey(attackerUuid, targetUuid);
        BeamData beam = ACTIVE_BEAMS.get(key);
        long currentTime = System.currentTimeMillis();
        if (beam == null) {
            ACTIVE_BEAMS.put(key, new BeamData(start, end, r, g, b, isMainHand, style, pierce, currentTime));
        } else {
            beam.start = start;
            beam.end = end;
            beam.r = r;
            beam.g = g;
            beam.b = b;
            beam.isMainHand = isMainHand;
            beam.style = style;
            beam.pierce = pierce;
            beam.lastUpdateTime = currentTime;
        }
    }

    private static class BeamData {
        Vec3 start, end;
        int r, g, b;
        boolean isMainHand;
        byte style;
        boolean pierce;
        long lastUpdateTime;

        public BeamData(Vec3 start, Vec3 end, int r, int g, int b, boolean isMainHand, byte style, boolean pierce, long lastUpdateTime) {
            this.start = start;
            this.end = end;
            this.r = r;
            this.g = g;
            this.b = b;
            this.isMainHand = isMainHand;
            this.style = style;
            this.pierce = pierce;
            this.lastUpdateTime = lastUpdateTime;
        }
    }
}
