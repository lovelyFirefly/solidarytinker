package com.marth7th.solidarytinker.extend.interfaces;

import net.minecraft.world.phys.Vec3;

public interface IPreciseHitArrow {
    Vec3 getRealHitPos();
    void setRealHitPos(Vec3 pos);
}