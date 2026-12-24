package com.tinystar.fishweir;

import com.tinystar.fishweir.xplat.FTConfig;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Forge 1.21.1 COMMON config implementation. Keys match the upstream NeoForge/Fabric defaults.
 */
public class FTConfigForge implements FTConfig {
    private static final ForgeConfigSpec.ConfigValue<Integer> MIN_TICKS_TO_FISH;
    private static final ForgeConfigSpec.ConfigValue<Integer> MAX_TICKS_TO_FISH;
    private static final ForgeConfigSpec.DoubleValue FISH_BUCKET_CHANCE;
    private static final ForgeConfigSpec.BooleanValue FULL_STACK_CATCH;
    public static final ForgeConfigSpec SPEC;
    public static final FTConfigForge INSTANCE = new FTConfigForge();

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        MIN_TICKS_TO_FISH = builder
                .comment("The minimum amount of ticks that have to pass until the next item can be fished using the Fish Weir. Value must be below max value. (default = 4800)")
                .define("min_ticks", 4800);
        MAX_TICKS_TO_FISH = builder
                .comment("The maximum amount of ticks that may pass until the next item can be fished by the Fish Weir. Value must be above min value. (default = 8000)")
                .define("max_ticks", 8000);
        FISH_BUCKET_CHANCE = builder
                .comment("The chance with which a living fish is caught in a bucket if a water bucket is placed inside the Fish Weir. (default = 0.15)")
                .defineInRange("chance", 0.15, 0.0, 1.0);
        FULL_STACK_CATCH = builder
                .comment("Makes the fish trap able to catch up to a full stack of fish per slot (default = false)")
                .define("enable_full_stack_catch", false);
        SPEC = builder.build();
    }

    @Override
    public int minTicksToFish() {
        return MIN_TICKS_TO_FISH.get();
    }

    @Override
    public int maxTicksToFish() {
        return MAX_TICKS_TO_FISH.get();
    }

    @Override
    public double fishBucketChance() {
        return FISH_BUCKET_CHANCE.get();
    }

    @Override
    public boolean fullStackCatch() {
        return FULL_STACK_CATCH.get();
    }
}