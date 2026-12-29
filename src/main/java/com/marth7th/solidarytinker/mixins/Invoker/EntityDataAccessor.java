package com.marth7th.solidarytinker.mixins.Invoker;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Entity.class)
public interface EntityDataAccessor {
    // Forge's getter creates an empty tag even for entities with no active effects.
    @Nullable
    @Accessor(value = "persistentData", remap = false)
    CompoundTag solidarytinker$existingData();
}
