package com.marth7th.solidarytinker.client.Particle.ParticleType;

import com.marth7th.solidarytinker.register.SolidarytinkerParticle;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import lombok.Getter;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

@Getter
public class MikastarExplosionParticleType extends ParticleType<MikastarExplosionParticleType> implements ParticleOptions{
    private final float speed;
    private final float size;
    private final float maxRadius;
    private final Vec3 origin;

    public MikastarExplosionParticleType(float speed, float size, float maxRadius, Vec3 origin) {
        super(false, DESERIALIZER);
        this.speed = speed;
        this.size = size;
        this.maxRadius = maxRadius;
        this.origin = origin;
    }

    @Override
    public @NotNull ParticleType<MikastarExplosionParticleType> getType() {
        return SolidarytinkerParticle.MIKA_STAR_EXPLOSION_WAVE.get();
    }
    @Override
    public void writeToNetwork(@NotNull FriendlyByteBuf pBuffer) {
        pBuffer.writeFloat(this.speed);
        pBuffer.writeFloat(this.size);
        pBuffer.writeFloat(this.maxRadius);
        pBuffer.writeDouble(this.origin.x);
        pBuffer.writeDouble(this.origin.y);
        pBuffer.writeDouble(this.origin.z);
    }
    @Override
    public @NotNull String writeToString() {
        return String.format(Locale.ROOT, "%s %.2f %.2f %.2f %.2f %.2f %.2f",
                ForgeRegistries.PARTICLE_TYPES.getKey(this.getType()),
                speed, size, maxRadius, origin.x, origin.y, origin.z);
    }

    public static final ParticleOptions.Deserializer<MikastarExplosionParticleType> DESERIALIZER = new ParticleOptions.Deserializer<>() {
        @Override
        public @NotNull MikastarExplosionParticleType fromCommand(@NotNull ParticleType<MikastarExplosionParticleType> pParticleType, StringReader pReader) throws CommandSyntaxException {
            pReader.expect(' ');
            float speed = pReader.readFloat();
            pReader.expect(' ');
            float size = pReader.readFloat();
            pReader.expect(' ');
            float maxRadius = pReader.readFloat();
            pReader.expect(' ');
            double x = pReader.readDouble();
            pReader.expect(' ');
            double y = pReader.readDouble();
            pReader.expect(' ');
            double z = pReader.readDouble();
            return new MikastarExplosionParticleType(speed, size, maxRadius, new Vec3(x, y, z));
        }

        @Override
        public @NotNull MikastarExplosionParticleType fromNetwork(@NotNull ParticleType<MikastarExplosionParticleType> pParticleType, FriendlyByteBuf pBuffer) {
            float speed = pBuffer.readFloat();
            float size = pBuffer.readFloat();
            float maxRadius = pBuffer.readFloat();
            double x = pBuffer.readDouble();
            double y = pBuffer.readDouble();
            double z = pBuffer.readDouble();

            return new MikastarExplosionParticleType(speed, size, maxRadius, new Vec3(x, y, z));
        }
    };

    public static Codec<MikastarExplosionParticleType> codec(ParticleType<MikastarExplosionParticleType> type) {
        return RecordCodecBuilder.create(instance -> instance.group(
                Codec.FLOAT.fieldOf("speed").forGetter(p -> p.speed),
                Codec.FLOAT.fieldOf("size").forGetter(p -> p.size),
                Codec.FLOAT.fieldOf("maxRadius").forGetter(p -> p.maxRadius),
                Vec3.CODEC.fieldOf("origin").forGetter(p -> p.origin)
        ).apply(instance, MikastarExplosionParticleType::new));
    }

    @Override
    public @NotNull Codec<MikastarExplosionParticleType> codec() {
        return codec(this.getType());
    }
}
