package com.tinystar.fishweir.xplat;

import com.tinystar.fishweir.FishWeir;

public interface FTConfig {
    int minTicksToFish();
    int maxTicksToFish();
    double fishBucketChance();
    boolean fullStackCatch();
}
