package com.marth7th.solidarytinker.tools.tinkeritem.Soulge;


import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class SoulgeHelper {
    /**
     * 当前魂戈主模式。
     * <p>0 = 多头, 1 = 单头, 2 = 奔流。</p>
     * <p>为了兼容旧存档（旧版只有 is_single_mode 布尔值），当 mode 标签不存在或为 0 时
     * 会回退读取旧布尔值。</p>
     */
    public static int getMode(IToolStackView tool) {
        int mode = tool.getPersistentData().getInt(SoulGe.SOULGE_MODE);
        if (mode == SoulGe.MODE_SINGLE) {
            return SoulGe.MODE_SINGLE;
        }
        if (mode == SoulGe.MODE_TORRENT) {
            return SoulGe.MODE_TORRENT;
        }
        return tool.getPersistentData().getBoolean(SoulGe.IS_SINGLE_MODE) ? SoulGe.MODE_SINGLE : SoulGe.MODE_MULTIPLE;
    }

    public static void setMode(IToolStackView tool, int mode) {
        int clamped = Math.max(SoulGe.MODE_MULTIPLE, Math.min(SoulGe.MODE_TORRENT, mode));
        tool.getPersistentData().putInt(SoulGe.SOULGE_MODE, clamped);
        // 同步旧标签，保证旧版逻辑（以及旧存档）仍然一致
        tool.getPersistentData().putBoolean(SoulGe.IS_SINGLE_MODE, clamped == SoulGe.MODE_SINGLE);
    }

    public static boolean isSingleMode(IToolStackView tool) {
        return getMode(tool) == SoulGe.MODE_SINGLE;
    }

    public static boolean isTorrentMode(IToolStackView tool) {
        return getMode(tool) == SoulGe.MODE_TORRENT;
    }

    public static String getModeName(IToolStackView tool) {
        return switch (getMode(tool)) {
            case SoulGe.MODE_SINGLE -> "单头";
            case SoulGe.MODE_TORRENT -> "奔流";
            default -> "多头";
        };
    }

    public static boolean isSmogMode(IToolStackView tool) {
        return tool.getPersistentData().getBoolean(SoulGe.IS_BLACK_SMOG_MODE);
    }
    public static void setSmogMode(IToolStackView tool, boolean enabled) {
        tool.getPersistentData().putBoolean(SoulGe.IS_BLACK_SMOG_MODE, enabled);
    }
    public static int getExtraBurnScale(IToolStackView tool) {
        return tool.getPersistentData().getInt(SoulGe.EXTRA_BURN_SCALE);
    }
    public static void setExtraBurnScale(IToolStackView tool, int scale) {
        tool.getPersistentData().putInt(SoulGe.EXTRA_BURN_SCALE, scale);
    }
}
