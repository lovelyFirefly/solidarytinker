package com.marth7th.solidarytinker.event.common;

import com.marth7th.solidarytinker.Solidarytinker;
import com.marth7th.solidarytinker.register.SolidarytinkerItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.LinkedHashSet;
import java.util.Set;

@Mod.EventBusSubscriber(modid = Solidarytinker.MOD_ID)
public final class DwarfIngotTracker {
    private static final Set<ItemEntity> tracked = new LinkedHashSet<>();
    private static ItemEntity[] snapshot;

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void join(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ItemEntity item) update(item);
    }

    public static void update(ItemEntity item) {
        if (!(item.level instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
        boolean matches = item.getItem().is(SolidarytinkerItem.dwarf_ingot.get());
        if (matches ? tracked.add(item) : tracked.remove(item)) snapshot = null;
    }

    @SubscribeEvent
    public static void leave(EntityLeaveLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel && event.getEntity() instanceof ItemEntity item
                && tracked.remove(item)) snapshot = null;
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD) {
            tracked.clear();
            snapshot = null;
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (tracked.isEmpty()) return;
        ServerLevel level = event.getServer().overworld();
        // Keep both original tick phases. Explosions can synchronously add or remove entities.
        if (snapshot == null) snapshot = tracked.toArray(ItemEntity[]::new);
        for (ItemEntity item : snapshot) {
            if (item.level != level || item.isRemoved() || level.getEntity(item.getId()) != item
                    || !item.getItem().is(SolidarytinkerItem.dwarf_ingot.get())) {
                tracked.remove(item);
                snapshot = null;
                continue;
            }
            if (item.getBlockStateOn().is(Blocks.WATER)) {
                level.explode(null, item.getX(), item.getY(), item.getZ(), 4, Explosion.BlockInteraction.NONE);
            }
        }
    }
}
