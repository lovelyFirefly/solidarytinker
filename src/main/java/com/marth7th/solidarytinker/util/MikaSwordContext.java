package com.marth7th.solidarytinker.util;

import java.util.UUID;

public class MikaSwordContext {
    public final UUID attackerUuid;
    public int remainingTicks;

    public MikaSwordContext(UUID attackerUuid, int ticks) {
        this.attackerUuid = attackerUuid;
        this.remainingTicks = ticks;
    }
}
