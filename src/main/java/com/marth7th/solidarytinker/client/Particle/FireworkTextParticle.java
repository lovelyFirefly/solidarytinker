package com.marth7th.solidarytinker.client.Particle;

import com.marth7th.solidarytinker.client.Particle.ParticleType.FireworkTextParticleOption;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A single particle that paints the whole "讲解师" banner out of vanilla firework
 * spark sprites. Every dot is a camera-facing billboard in the camera's local
 * space, so the text stays upright and readable from any viewing angle.
 * Dots burst outward from the banner centre, settle into the glyphs, twinkle,
 * and finally fade away. The effect is stationary in the world.
 */
public class FireworkTextParticle extends Particle {
    private static final int GLYPH_GAP = 3;
    private static final int ROWS = FireworkTextGlyphs.SIZE;
    private static final int GLYPH_COUNT = FireworkTextGlyphs.GLYPHS.length;
    private static final int TOTAL_COLUMNS = ROWS * GLYPH_COUNT + GLYPH_GAP * (GLYPH_COUNT - 1);
    private static final float CELL = FireworkTextParticleOption.DOT_SPACING;
    /** Half extent of one spark quad, in blocks (the full quad is 0.1 blocks wide). */
    private static final float DOT_HALF_SIZE = 0.05F;
    private static final int LIFETIME = 90;
    private static final float FADE_IN_TICKS = 4.0F;
    private static final float FADE_OUT_TICKS = 16.0F;
    private static final float FORM_TICKS = 8.0F;
    /**
     * firework_text.json lists only the largest vanilla firework spark frame
     * (spark_0), so the sprite set always contains exactly one entry.
     */
    private static final int SPARK_FRAME = 0;

    private static final int DOT_COUNT;
    private static final float[] BASE_X;
    private static final float[] BASE_Y;
    private static final float[] COLOR_R;
    private static final float[] COLOR_G;
    private static final float[] COLOR_B;

    static {
        List<int[]> litPixels = new ArrayList<>();
        for (int glyph = 0; glyph < GLYPH_COUNT; glyph++) {
            String[] rows = FireworkTextGlyphs.GLYPHS[glyph];
            for (int row = 0; row < ROWS; row++) {
                String pixels = rows[row];
                for (int col = 0; col < ROWS; col++) {
                    if (pixels.charAt(col) == '#') {
                        litPixels.add(new int[]{glyph * (ROWS + GLYPH_GAP) + col, row});
                    }
                }
            }
        }
        DOT_COUNT = litPixels.size();
        BASE_X = new float[DOT_COUNT];
        BASE_Y = new float[DOT_COUNT];
        COLOR_R = new float[DOT_COUNT];
        COLOR_G = new float[DOT_COUNT];
        COLOR_B = new float[DOT_COUNT];

        Random palette = new Random(0x5A4A594CL);
        for (int i = 0; i < DOT_COUNT; i++) {
            int[] pixel = litPixels.get(i);
            int col = pixel[0];
            int row = pixel[1];
            BASE_X[i] = ((col + 0.5F) - TOTAL_COLUMNS / 2.0F) * CELL;
            BASE_Y[i] = ((ROWS / 2.0F) - row - 0.5F) * CELL;

            // Firework gradient from bright gold on the left to orange-red on the right,
            // with a few icy-white glints scattered in like real firework stars.
            float t = col / (float)(TOTAL_COLUMNS - 1);
            float red = 1.0F;
            float green = Mth.lerp(t, 0.86F, 0.38F);
            float blue = Mth.lerp(t, 0.36F, 0.10F);
            if (palette.nextFloat() < 0.16F) {
                red = 0.80F;
                green = 0.93F;
                blue = 1.0F;
            }
            float brightness = 0.82F + palette.nextFloat() * 0.18F;
            COLOR_R[i] = red * brightness;
            COLOR_G[i] = green * brightness;
            COLOR_B[i] = blue * brightness;
        }
    }

    private final TextureAtlasSprite sprite;
    private final float[] scatterX;
    private final float[] scatterY;
    private final float[] twinklePhase;
    private final float[] twinkleSpeed;

    protected FireworkTextParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z);
        this.lifetime = LIFETIME;
        this.hasPhysics = false;
        this.sprite = sprites.get(SPARK_FRAME, SPARK_FRAME + 1);

        this.scatterX = new float[DOT_COUNT];
        this.scatterY = new float[DOT_COUNT];
        this.twinklePhase = new float[DOT_COUNT];
        this.twinkleSpeed = new float[DOT_COUNT];
        for (int i = 0; i < DOT_COUNT; i++) {
            // Every dot starts somewhere in a loose burst ring, then rushes into its glyph cell.
            float angle = this.random.nextFloat() * Mth.TWO_PI;
            float radius = 0.45F + this.random.nextFloat() * 1.15F;
            this.scatterX[i] = Mth.cos(angle) * radius;
            this.scatterY[i] = Mth.sin(angle) * radius * 0.75F;
            this.twinklePhase[i] = this.random.nextFloat() * Mth.TWO_PI;
            this.twinkleSpeed[i] = 0.22F + this.random.nextFloat() * 0.45F;
        }
    }

    @Override
    public void tick() {
        // Stay exactly where the hit happened; only the visibility lifetime advances.
        if (this.age++ >= this.lifetime) {
            this.remove();
        }
    }

    @Override
    protected int getLightColor(float partialTick) {
        // Fireworks glow on their own, no matter how dark the night is.
        return LightTexture.FULL_BRIGHT;
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    @Override
    public AABB getBoundingBox() {
        // The engine frustum-culls particles by this box. Cover the whole banner and the
        // formation burst so the text does not pop out when its centre leaves the screen.
        return new AABB(this.x - 4.0D, this.y - 2.0D, this.z - 4.0D,
                this.x + 4.0D, this.y + 2.0D, this.z + 4.0D);
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        Vec3 cameraPos = camera.getPosition();
        // Same camera-space anchor math as SingleQuadParticle, shared by every dot.
        double rawX = Mth.lerp(partialTicks, this.xo, this.x) - cameraPos.x;
        double rawY = Mth.lerp(partialTicks, this.yo, this.y) - cameraPos.y;
        double rawZ = Mth.lerp(partialTicks, this.zo, this.z) - cameraPos.z;

        float time = this.age + partialTicks;
        float alpha = Mth.clamp(time / FADE_IN_TICKS, 0.0F, 1.0F)
                * Mth.clamp((this.lifetime - time) / FADE_OUT_TICKS, 0.0F, 1.0F);
        if (alpha <= 0.0F) {
            return;
        }

        float formT = Mth.clamp(time / FORM_TICKS, 0.0F, 1.0F);
        float inverted = 1.0F - formT;
        float settle = 1.0F - inverted * inverted * inverted;
        float scatterWeight = 1.0F - settle;

        float u0 = this.sprite.getU0();
        float u1 = this.sprite.getU1();
        float v0 = this.sprite.getV0();
        float v1 = this.sprite.getV1();
        int light = this.getLightColor(partialTicks);
        Quaternion rotation = camera.rotation();
        // Transformed local +X points to screen-left after camera rotation. Keep using
        // that basis for the quad corners (it has the winding vanilla renders), and
        // only negate dx for the dot centres to get normal left-to-right reading order.
        // Flipping the basis itself reverses the winding, so backface culling makes
        // every spark invisible.
        Vector3f right = new Vector3f(1.0F, 0.0F, 0.0F);
        right.transform(rotation);
        Vector3f up = new Vector3f(0.0F, 1.0F, 0.0F);
        up.transform(rotation);

        for (int i = 0; i < DOT_COUNT; i++) {
            float dx = BASE_X[i] * settle + this.scatterX[i] * scatterWeight;
            float dy = BASE_Y[i] * settle + this.scatterY[i] * scatterWeight;

            float wave = Mth.sin(time * this.twinkleSpeed[i] + this.twinklePhase[i]);
            float pulse = 0.5F + 0.5F * wave;
            float brightness = 0.68F + 0.32F * pulse;
            float size = DOT_HALF_SIZE * (0.90F + 0.10F * pulse);
            float red = COLOR_R[i] * brightness;
            float green = COLOR_G[i] * brightness;
            float blue = COLOR_B[i] * brightness;

            float centerX = (float)rawX - right.x() * dx + up.x() * dy;
            float centerY = (float)rawY - right.y() * dx + up.y() * dy;
            float centerZ = (float)rawZ - right.z() * dx + up.z() * dy;
            float rightX = right.x() * size;
            float rightY = right.y() * size;
            float rightZ = right.z() * size;
            float upX = up.x() * size;
            float upY = up.y() * size;
            float upZ = up.z() * size;

            // Same winding and UV layout as SingleQuadParticle.
            buffer.vertex(centerX - rightX - upX, centerY - rightY - upY, centerZ - rightZ - upZ)
                    .uv(u1, v1).color(red, green, blue, alpha).uv2(light).endVertex();
            buffer.vertex(centerX - rightX + upX, centerY - rightY + upY, centerZ - rightZ + upZ)
                    .uv(u1, v0).color(red, green, blue, alpha).uv2(light).endVertex();
            buffer.vertex(centerX + rightX + upX, centerY + rightY + upY, centerZ + rightZ + upZ)
                    .uv(u0, v0).color(red, green, blue, alpha).uv2(light).endVertex();
            buffer.vertex(centerX + rightX - upX, centerY + rightY - upY, centerZ + rightZ - upZ)
                    .uv(u0, v1).color(red, green, blue, alpha).uv2(light).endVertex();
        }
    }

    /** Creates the particle on the client and hands it the vanilla firework spark sprites. */
    public static class Provider implements ParticleProvider<FireworkTextParticleOption> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(@NotNull FireworkTextParticleOption type, @NotNull ClientLevel level,
                                       double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            return new FireworkTextParticle(level, x, y, z, this.sprites);
        }
    }
}
