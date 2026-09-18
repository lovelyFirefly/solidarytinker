package com.marth7th.solidarytinker.tools.tinkeritem.Rapier;

import com.marth7th.solidarytinker.Util.RandomReward;
import com.marth7th.solidarytinker.Util.Method.SearchTools;
import lombok.Getter;

@Getter
public enum DragonRewardCategory {
    lightning(new RandomReward[]{
            new RandomReward(SearchTools.findItem("iceandfire:lightning_dragon_flesh"), 7, 16),
            new RandomReward(SearchTools.findItem("iceandfire:lightning_dragon_heart"), 1, 2),
            new RandomReward(SearchTools.findItem("iceandfire:dragonscales_amythest"), 14, 20),
            new RandomReward(SearchTools.findItem("iceandfire:dragonbone"), 12, 40),
    }),
    fire(new RandomReward[]{
            new RandomReward(SearchTools.findItem("iceandfire:fire_dragon_flesh"), 7, 16),
            new RandomReward(SearchTools.findItem("iceandfire:fire_dragon_heart"), 1, 2),
            new RandomReward(SearchTools.findItem("iceandfire:dragonscales_red"), 14, 20),
            new RandomReward(SearchTools.findItem("iceandfire:dragonbone"), 12, 40),
    }),
    ice(new RandomReward[]{
            new RandomReward(SearchTools.findItem("iceandfire:ice_dragon_flesh"), 7, 16),
            new RandomReward(SearchTools.findItem("iceandfire:ice_dragon_heart"), 1, 2),
            new RandomReward(SearchTools.findItem("iceandfire:dragonscales_blue"), 14, 20),
            new RandomReward(SearchTools.findItem("iceandfire:dragonbone"), 12, 40),
    });
    private final RandomReward[] reward;

    DragonRewardCategory(RandomReward[] reward) {
        this.reward = reward;
    }
}
