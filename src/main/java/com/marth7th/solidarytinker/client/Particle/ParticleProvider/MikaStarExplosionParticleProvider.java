package com.marth7th.solidarytinker.client.Particle.ParticleProvider;

import com.marth7th.solidarytinker.client.Particle.MikaStarExplosionParticle;
import com.marth7th.solidarytinker.client.Particle.ParticleType.MikastarExplosionParticleType;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import org.jetbrains.annotations.Nullable;

public class MikaStarExplosionParticleProvider implements ParticleProvider<MikastarExplosionParticleType> {
    private final SpriteSet spriteSet;

    public MikaStarExplosionParticleProvider(SpriteSet spriteSet) {
        this.spriteSet = spriteSet;
    }

    @Override
    public @Nullable Particle createParticle(MikastarExplosionParticleType pType, ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed) {
        var starfall = new MikaStarExplosionParticle(pLevel, pX, pY, pZ, pType.getSpeed(), pType.getSize(), pType.getMaxRadius(), pType.getOrigin(),spriteSet);
        starfall.pickSprite(this.spriteSet);
        return starfall;
    }
}
