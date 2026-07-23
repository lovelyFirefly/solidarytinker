package com.marth7th.solidarytinker.tools.tinkeritem.Rapier;


import com.marth7th.solidarytinker.register.SolidarytinkerToolstats;
import com.marth7th.solidarytinker.Solidarytinker;
import net.minecraft.resources.ResourceLocation;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class ToolDataNBTCache {
    public static final ResourceLocation total_exp = Solidarytinker.getResource("total_exp");
    public static final ResourceLocation COOL_DOWN = Solidarytinker.getResource("cool_down");
    public static final ResourceLocation kill_stats = Solidarytinker.getResource("kill_stats");

    public static final ResourceLocation extra_p = Solidarytinker.getResource("extra_p");
    public static final ResourceLocation extra_d = Solidarytinker.getResource("extra_d");
    public static final ResourceLocation statDamage1 = Solidarytinker.getResource("statdamage1");
    public static final ResourceLocation statDamage2 = Solidarytinker.getResource("statdamage2");
    public static final ResourceLocation vp = Solidarytinker.getResource("vp");
    public static final ResourceLocation damage1 = Solidarytinker.getResource("damage1");
    public static final ResourceLocation damage2 = Solidarytinker.getResource("damage2");
    public static final ResourceLocation instantkill = Solidarytinker.getResource("instantkill");
    public static final ResourceLocation INJECT_COUNT = Solidarytinker.getResource("inject_count");

    public static int getRepairLevel(IToolStackView view) {
        var point=view.getPersistentData().getInt(total_exp);
        var maxLevel=view.getStats().getInt(SolidarytinkerToolstats.MAX_LEVEL);
        int level = point / 100;
        return Math.min(level, maxLevel);
    }
    public static float getStatDamage1(IToolContext view){
        return view.getPersistentData().getFloat(statDamage1);
    }
    public static float getStatDamage2(IToolContext view){
        return view.getPersistentData().getFloat(statDamage2);
    }
    public static float getStatExtra_p(IToolStackView view){
        return view.getPersistentData().getFloat(extra_p);
    }
    public static float getStatExtra_d(IToolStackView view){
        return view.getPersistentData().getFloat(extra_d);
    }
    public static float getVP(IToolStackView view){
        return view.getPersistentData().getFloat(vp);
    }
    public static float getDamage1(IToolStackView view){
        return view.getPersistentData().getFloat(damage1);
    }
    public static float getDamage2(IToolStackView view){
        return view.getPersistentData().getFloat(damage2);
    }
    public static float getInstantKill(IToolStackView view){
        return view.getPersistentData().getFloat(instantkill);
    }
}
