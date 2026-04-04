package com.marth7th.solidarytinker.client.Particle.ParticleType;

import com.marth7th.solidarytinker.client.Particle.MikaStarParticle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;

import javax.annotation.Nullable;

public class MikaStarParticleProvider implements ParticleProvider<SimpleParticleType> {
    private final SpriteSet spriteSet;

    public MikaStarParticleProvider(SpriteSet spriteSet) {
        this.spriteSet = spriteSet;
    }

    @Nullable
    @Override
    public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
        MikaStarParticle particle = new MikaStarParticle(level, x, y, z, dx, dy, dz);
        particle.pickSprite(this.spriteSet);
        return particle;
    }
}
