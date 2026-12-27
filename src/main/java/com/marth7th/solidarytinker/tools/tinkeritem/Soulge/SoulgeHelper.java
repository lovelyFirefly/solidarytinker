package com.marth7th.solidarytinker.tools.tinkeritem.Soulge;

import net.minecraft.network.chat.Component;


import com.marth7th.solidarytinker.register.SolidarytinkerModifiers;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class SoulgeHelper {

    public static int getMode(IToolStackView tool) {
        int mode = tool.getPersistentData().getInt(SoulGe.SOULGE_MODE);
        if (mode != SoulGe.MODE_SINGLE && mode != SoulGe.MODE_TORRENT) {
            mode = tool.getPersistentData().getBoolean(SoulGe.IS_SINGLE_MODE) ? SoulGe.MODE_SINGLE : SoulGe.MODE_MULTIPLE;
        }
        // 词条被移除后不再允许停留在对应模式，读取时也回退到多头
        if (mode != SoulGe.MODE_MULTIPLE && !isModeUnlocked(tool, mode)) {
            return SoulGe.MODE_MULTIPLE;
        }
        return mode;
    }

    /**
     * 词条被移除后，如果当前保存的模式已经没有对应词条，则重置为默认的多头模式
     * (由 ModifierRemovalHook 触发，只在真正移除词条时执行一次)
     *
     * @return 是否发生了重置
     */
    public static boolean resetModeIfLocked(IToolStackView tool) {
        int stored = switch (tool.getPersistentData().getInt(SoulGe.SOULGE_MODE)) {
            case SoulGe.MODE_SINGLE -> SoulGe.MODE_SINGLE;
            case SoulGe.MODE_TORRENT -> SoulGe.MODE_TORRENT;
            default -> tool.getPersistentData().getBoolean(SoulGe.IS_SINGLE_MODE) ? SoulGe.MODE_SINGLE : SoulGe.MODE_MULTIPLE;
        };
        if (stored == SoulGe.MODE_MULTIPLE || isModeUnlocked(tool, stored)) {
            return false;
        }
        setMode(tool, SoulGe.MODE_MULTIPLE);
        return true;
    }

    public static void setMode(IToolStackView tool, int mode) {
        int clamped = Math.max(SoulGe.MODE_MULTIPLE, Math.min(SoulGe.MODE_TORRENT, mode));
        tool.getPersistentData().putInt(SoulGe.SOULGE_MODE, clamped);
        tool.getPersistentData().putBoolean(SoulGe.IS_SINGLE_MODE, clamped == SoulGe.MODE_SINGLE);
    }

    public static boolean isSingleMode(IToolStackView tool) {
        return getMode(tool) == SoulGe.MODE_SINGLE;
    }
    public static boolean isMultipleMode(IToolStackView tool) {
        return getMode(tool) == SoulGe.MODE_MULTIPLE;
    }

    public static boolean isTorrentMode(IToolStackView tool) {
        return getMode(tool) == SoulGe.MODE_TORRENT;
    }

    public static String getModeName(IToolStackView tool) {
        return switch (getMode(tool)) {
            case SoulGe.MODE_SINGLE -> Component.translatable("text.solidarytinker.soulgehelper.single").getString();
            case SoulGe.MODE_TORRENT -> Component.translatable("text.solidarytinker.soulgehelper.torrent").getString();
            default -> Component.translatable("text.solidarytinker.soulgehelper.multi").getString();
        };
    }

    /**
     * 单头模式解锁条件: 炼狱核心
     */
    public static boolean hasSingleModeUnlock(IToolStackView tool) {
        return tool.getModifierLevel(SolidarytinkerModifiers.INFERNO_CORE_STATIC_MODIFIER.getId()) > 0;
    }

    /**
     * 黑雾(生命形态瓦解射线)解锁条件
     */
    public static boolean hasSmogUnlock(IToolStackView tool) {
        return tool.getModifierLevel(SolidarytinkerModifiers.LIFE_FORM_COLLAPSE_RAY_STATIC_MODIFIER.getId()) > 0;
    }

    /**
     * 奔流(涌流)模式解锁条件: 左龙
     */
    public static boolean hasTorrentUnlock(IToolStackView tool) {
        return tool.getModifierLevel(SolidarytinkerModifiers.LEFT_DRAGON_STATIC_MODIFIER.getId()) > 0;
    }

    /**
     * 该模式当前是否可选(多头始终可选)
     */
    public static boolean isModeUnlocked(IToolStackView tool, int mode) {
        return switch (mode) {
            case SoulGe.MODE_SINGLE -> hasSingleModeUnlock(tool);
            case SoulGe.MODE_TORRENT -> hasTorrentUnlock(tool);
            default -> true;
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
