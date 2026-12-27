package com.marth7th.solidarytinker.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public class KeyBinding {
    private static final String KEY_CATEGORY_SOLIDARYTINKER = "key.category.solidarytinker";
    private static final String KEY_ADJUST_DIGGING_SPEED = "key.solidarytinker.digging_speed";
    private static final String KEY_WEAPON_CONFIG = "key.solidarytinker.weapon_config";
    private static final String KEY_PERCEPTION_WALTZ = "key.solidarytinker.perception_waltz";
    public static final KeyMapping DIGGING_SPEED_KEY = new KeyMapping(KEY_ADJUST_DIGGING_SPEED, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Y, KEY_CATEGORY_SOLIDARYTINKER);
    public static final KeyMapping WEAPON_CONFIG = new KeyMapping(KEY_WEAPON_CONFIG, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, KEY_CATEGORY_SOLIDARYTINKER);
    /** 感知刺剑：视线锁定生物时按此键起手斩击 */
    public static final KeyMapping PERCEPTION_WALTZ = new KeyMapping(KEY_PERCEPTION_WALTZ, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, KEY_CATEGORY_SOLIDARYTINKER);
}
