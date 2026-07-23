package com.marth7th.solidarytinker.Modifiers.battle.mme;

import com.marth7th.solidarytinker.Solidarytinker;
import net.minecraft.resources.ResourceLocation;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class MikaKeyCache {
    private static final ResourceLocation MIKA_COMMON_ATTACK = Solidarytinker.getResource("mika_common_attack");
    private static final ResourceLocation MIKA_FIRE_BALL = Solidarytinker.getResource("mika_fire_ball");
    public static int getMikaCommonAttack(IToolStackView view){
        return view.getPersistentData().getInt(MIKA_COMMON_ATTACK);
    }
    public static int getMikaFireBall(IToolStackView view){
        return view.getPersistentData().getInt(MIKA_FIRE_BALL);
    }
    public static void setMikaCommonAttack(IToolStackView view, int count){
        view.getPersistentData().putInt(MIKA_COMMON_ATTACK,count);
    }
    public static void setMikaFireBall(IToolStackView view, int count){
        view.getPersistentData().putInt(MIKA_FIRE_BALL,count);
    }
    public static boolean checkAndCostCommon(IToolStackView view){
        var currentCount=getMikaCommonAttack(view);
        var currentFCount=getMikaFireBall(view);
        if(currentCount<5){
            setMikaCommonAttack(view,currentCount+1);
            return false;
        }
        else {
            setMikaCommonAttack(view,0);
            setMikaFireBall(view,Math.min(currentFCount+1,3));
            return true;
        }
    }
}
