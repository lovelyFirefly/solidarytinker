package com.marth7th.solidarytinker.register;

import com.marth7th.solidarytinker.Solidarytinker;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Supplier;

public class SolidarytinkerSound {
    private static final DeferredRegister<SoundEvent> sound = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Solidarytinker.MOD_ID);
    public static final Supplier<SoundEvent> electric_hit = sound.register("electric_hit", () -> new SoundEvent(Solidarytinker.getResource("electric_hit")));
    public static final Supplier<SoundEvent> electric_not_full = sound.register("electric_not_full", () -> new SoundEvent(Solidarytinker.getResource("electric_not_full")));
    public static final Supplier<SoundEvent> electric_cooldown = sound.register("electric_cooldown", () -> new SoundEvent(Solidarytinker.getResource("electric_cooldown")));
    public static final Supplier<SoundEvent> beam_up = sound.register("beam_up", () -> new SoundEvent(Solidarytinker.getResource("beam_up")));
    public static final Supplier<SoundEvent> mika_gather = sound.register("mika_gather", () -> new SoundEvent(Solidarytinker.getResource("mika_gather")));
    public static final Supplier<SoundEvent> mika_star_explosion = sound.register("mika_star_explosion", () -> new SoundEvent(Solidarytinker.getResource("mika_star_explosion")));
    public static final Supplier<SoundEvent> lurk = sound.register("lurk", () -> new SoundEvent(Solidarytinker.getResource("lurk")));
    public static final Supplier<SoundEvent> delta_die = sound.register("delta_die", () -> new SoundEvent(Solidarytinker.getResource("delta_die")));
    public static final Supplier<SoundEvent> head_shot = sound.register("head_shot", () -> new SoundEvent(Solidarytinker.getResource("head_shot")));
    public static final Supplier<SoundEvent> full_charged = sound.register("full_charged", () -> new SoundEvent(Solidarytinker.getResource("full_charged")));
    public static final Supplier<SoundEvent> ice = sound.register("ice", () -> new SoundEvent(Solidarytinker.getResource("ice")));
    public static void register(IEventBus bus){
        sound.register(bus);
    }
}
