package com.marth7th.solidarytinker.register;

import slimeknights.tconstruct.library.tools.stat.FloatToolStat;
import slimeknights.tconstruct.library.tools.stat.ToolStatId;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import static com.marth7th.solidarytinker.Solidarytinker.MOD_ID;

public class SolidarytinkerToolstats {
    public static final FloatToolStat ENERGY_CAPACITY = ToolStats.register(new FloatToolStat(name("energy_capacity"), -16760319, 0.0F, 0.0F, Integer.MAX_VALUE));
    public static final FloatToolStat MANA_STORE = ToolStats.register(new FloatToolStat(name("mana_store"), -16760319, 0.0F, 0.0F, Integer.MAX_VALUE));
    public static final FloatToolStat DETECTION_RANGE = ToolStats.register(new FloatToolStat(name("detection_range"), 16755455, 0.0F, 1.0F, Integer.MAX_VALUE));
    public static final FloatToolStat EXERT_TIMES = ToolStats.register(new FloatToolStat(name("exert_times"), 16755455, 0.0F, 1.0F, Integer.MAX_VALUE));
    public static final FloatToolStat ATTACK_FREQUENCY = ToolStats.register(new FloatToolStat(name("attack_frequency"), 16755455, 0.0F, 1.0F,  Integer.MAX_VALUE));
    public static final FloatToolStat KILLTHRESHOLD = ToolStats.register(new FloatToolStat(name("kill_threshold"), 16755455, 0.0F, 0.0F,  Float.MAX_VALUE));
    public static final FloatToolStat BASE_CONSUMPTION = ToolStats.register(new FloatToolStat(name("base_consumption"), 16755455, 0.0F, 0.0F,  Float.MAX_VALUE));
    public static final FloatToolStat CONSUMPTION_MULTIPLIER = ToolStats.register(new FloatToolStat(name("consumption_multiplier"), 16755455, 0.0F, 0.0F,  Float.MAX_VALUE));
    public static final FloatToolStat DAMAGE_REDUCTION = ToolStats.register(new FloatToolStat(name("damage_reduction"), 16755455, 0.0F, 0.0F,  Float.MAX_VALUE));
    public static final FloatToolStat TARGET_AMOUNT = ToolStats.register(new FloatToolStat(name("target_amount"), 16755455, 0.0F, 0.0F,  Float.MAX_VALUE));
    public static final FloatToolStat PERCEPTION_COUNT = ToolStats.register(new FloatToolStat(name("perception_count"), 0xAEEAFF, 0.0F, 0.0F,  Integer.MAX_VALUE));
    public static final FloatToolStat MAX_LEVEL = ToolStats.register(new FloatToolStat(name("max_level"), 0xAEEAFF, 0.0F, 0.0F,  Integer.MAX_VALUE));
    public static final FloatToolStat PERCEPTION_COOLDOWN = ToolStats.register(new FloatToolStat(name("perception_cooldown"), 0xAEEAFF, 0.0F, 0.0F,  Integer.MAX_VALUE));

    private static ToolStatId name(String name) {
        return new ToolStatId(MOD_ID, name);
    }
}
