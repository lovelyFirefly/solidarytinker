package com.marth7th.solidarytinker.client.Particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;

public class MikaStarParticle extends TextureSheetParticle {

    public MikaStarParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
        super(level, x, y, z, dx, dy, dz);
        this.lifetime = 60;
        this.gravity = 0F;
        this.hasPhysics = false;
        this.alpha = 0.0F;
        this.quadSize = 0.25F + (float)Math.random() * 0.2F;
        this.xd = dx;
        this.yd = dy;
        this.zd = dz;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }
        this.move(this.xd, this.yd, this.zd);

        if (this.age <= 18) {
            this.alpha = (float)this.age / 18.0F;
        } else {
            float fadeOutDuration = (float)this.lifetime - 18.0F;
            this.alpha = 1.0F - ((float)this.age - 18.0F) / fadeOutDuration;
            this.xd *= 0.85D;
            this.yd *= 0.85D;
            this.zd *= 0.85D;
        }
        this.alpha = Mth.clamp(this.alpha, 0.0F, 1.0F);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
