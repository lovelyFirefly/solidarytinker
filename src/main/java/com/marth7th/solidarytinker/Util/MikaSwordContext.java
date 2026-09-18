package com.marth7th.solidarytinker.Util;

import lombok.Getter;

import java.util.UUID;
@Getter
public class MikaSwordContext {
    public final UUID attackerUUID;
    public int remainingTicks;
    public float baseDamage;

    public MikaSwordContext(UUID attackerUuid, int ticks,float baseDamage) {
        this.attackerUUID = attackerUuid;
        this.remainingTicks = ticks;
        this.baseDamage=baseDamage;
    }
}
