package com.marth7th.solidarytinker.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public class KeyBinding {
    private static final String KEY_CATEGORY_SOLIDARYTINKER = "key.category.solidarytinker";
    private static final String KEY_ADJUST_DIGGING_SPEED = "key.solidarytinker.digging_speed";
    private static final String KEY_SOULGE_CONFIG = "key.solidarytinker.soulge_config";
    private static final String KEY_WALTZ_KILL = "key.solidarytinker.waltz_config";
    public static final KeyMapping DIGGING_SPEED_KEY = new KeyMapping(KEY_ADJUST_DIGGING_SPEED, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Y, KEY_CATEGORY_SOLIDARYTINKER);
    public static final KeyMapping SOULGE_CONFIG = new KeyMapping(KEY_SOULGE_CONFIG, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, KEY_CATEGORY_SOLIDARYTINKER);
    public static final KeyMapping WALTZ_KILL_DETAIL = new KeyMapping(KEY_WALTZ_KILL, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Z, KEY_CATEGORY_SOLIDARYTINKER);
}
