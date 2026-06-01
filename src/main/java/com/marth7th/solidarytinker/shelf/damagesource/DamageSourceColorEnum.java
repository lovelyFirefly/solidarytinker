package com.marth7th.solidarytinker.shelf.damagesource;

import lombok.Getter;

public enum DamageSourceColorEnum {
    BLADE(0xFF7f7bff, "blade"),
    EXTRA_RAPIER(0XFFffc4f0,"extra_rapier"),
    RAPIER(0xFFd1ff8b, "rapier"),
    MIKA_SWORD(0xFFd79dff, "mika_sword"),
    MIKA(0xFFd79dff, "mika_fire_ball"),
    STAR_DRAGON(0x1100ff, "star_dragon_hit");

    @Getter
    private final int color;
    private final String msgid;

    DamageSourceColorEnum(int color, String msgid) {
        this.color = color;
        this.msgid = msgid;
    }

    public String getMsgId() {
        return this.msgid;
    }

    public static int getHexColor(String msgid) {
        if (msgid == null || msgid.isEmpty()) {
            return 0xFFFFFFFF;
        }
        for (DamageSourceColorEnum type : values()) {
            if (type.getMsgId().equalsIgnoreCase(msgid)) {
                return type.getColor();
            }
        }

        return 0xFFFFFFFF;
    }
}
