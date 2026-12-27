package com.marth7th.solidarytinker.client.Particle.ParticleType;

import com.marth7th.solidarytinker.register.SolidarytinkerParticle;
import com.mojang.brigadier.StringReader;
import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

/**
 * Network payload of the firework text particle. One particle renders the whole
 * three-character banner, so there is nothing to send except its type.
 * The layout constants live here because both the server (placement) and the
 * client (rendering) need them.
 */
public class FireworkTextParticleOption implements ParticleOptions {
    /** Horizontal distance between two neighbouring firework dots, in blocks. */
    public static final float DOT_SPACING = 0.036F;
    /** Half of the full glyph height (16 grid rows) in blocks. */
    public static final float TEXT_HALF_HEIGHT = 16.0F * DOT_SPACING;
    /** Gap between the top of the target's hitbox and the bottom of the banner. */
    public static final double HEAD_CLEARANCE = 0.35D;

    public static final Codec<FireworkTextParticleOption> CODEC = Codec.unit(FireworkTextParticleOption::new);

    public static final ParticleOptions.Deserializer<FireworkTextParticleOption> DESERIALIZER =
            new ParticleOptions.Deserializer<>() {
                @Override
                public @NotNull FireworkTextParticleOption fromCommand(@NotNull ParticleType<FireworkTextParticleOption> type,
                                                                       @NotNull StringReader reader) {
                    return new FireworkTextParticleOption();
                }

                @Override
                public @NotNull FireworkTextParticleOption fromNetwork(@NotNull ParticleType<FireworkTextParticleOption> type,
                                                                       @NotNull FriendlyByteBuf buffer) {
                    return new FireworkTextParticleOption();
                }
            };

    @Override
    public @NotNull ParticleType<FireworkTextParticleOption> getType() {
        return SolidarytinkerParticle.FIREWORK_TEXT.get();
    }

    @Override
    public void writeToNetwork(@NotNull FriendlyByteBuf buffer) {
        // No payload: the particle type alone fully describes the effect.
    }

    @Override
    public @NotNull String writeToString() {
        return String.valueOf(ForgeRegistries.PARTICLE_TYPES.getKey(this.getType()));
    }
}
