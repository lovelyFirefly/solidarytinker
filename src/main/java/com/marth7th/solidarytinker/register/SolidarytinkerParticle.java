package com.marth7th.solidarytinker.register;

import com.marth7th.solidarytinker.client.Particle.ParticleType.MikastarExplosionParticleType;
import com.marth7th.solidarytinker.client.Particle.ParticleType.FireworkTextParticleOption;
import com.marth7th.solidarytinker.Solidarytinker;
import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

public class SolidarytinkerParticle {
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, Solidarytinker.MOD_ID);
        public static final RegistryObject<SimpleParticleType> MIKA_STAR1 = PARTICLES.register("mika_star1", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> MIKA_STAR2 = PARTICLES.register("mika_star2", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> MIKA_STAR3 = PARTICLES.register("mika_star3", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> EXTRA_DUMMY_PARTICLE = PARTICLES.register("extra_dummy_particle", () -> new SimpleParticleType(false));
    public static final RegistryObject<ParticleType<MikastarExplosionParticleType>> MIKA_STAR_EXPLOSION_WAVE =
            PARTICLES.register("mika_star_explosion_wave", () -> new ParticleType<>(false, MikastarExplosionParticleType.DESERIALIZER) {
                @Override
                public @NotNull Codec<MikastarExplosionParticleType> codec() {
                    return MikastarExplosionParticleType.codec(this);
                }
            });
    public static final RegistryObject<ParticleType<FireworkTextParticleOption>> FIREWORK_TEXT =
            PARTICLES.register("firework_text", () -> new ParticleType<>(false, FireworkTextParticleOption.DESERIALIZER) {
                @Override
                public @NotNull Codec<FireworkTextParticleOption> codec() {
                    return FireworkTextParticleOption.CODEC;
                }
            });
    public static void register(IEventBus bus) {
        PARTICLES.register(bus);
    }

}
