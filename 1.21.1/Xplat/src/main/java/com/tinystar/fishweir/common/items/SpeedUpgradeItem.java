package com.tinystar.fishweir.common.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Upgrade item for the fishtrap upgrade slot (slot 10).
 * Tiers reduce the fishing wait threshold by 10% / 15% / 20%.
 */
public class SpeedUpgradeItem extends Item {
    private static final String DESCRIPTION_KEY = "item.fishweir.speed_upgrade.desc";

    private final double timeReduction;

    public SpeedUpgradeItem(double timeReduction, Properties pProperties) {
        super(pProperties);
        this.timeReduction = timeReduction;
    }

    public double timeReduction() {
        return this.timeReduction;
    }

    /** Time reduction provided by the given upgrade stack, or 0 when it is not a speed upgrade. */
    public static double reductionOf(ItemStack stack) {
        return stack.getItem() instanceof SpeedUpgradeItem item ? item.timeReduction() : 0.0;
    }

    /** Scales a wait threshold by the speed upgrade; never below 1 tick, unchanged without a speed upgrade. */
    public static int adjustWaitTicks(ItemStack upgradeStack, int baseTicks) {
        double reduction = reductionOf(upgradeStack);
        if (reduction <= 0.0) {
            return baseTicks;
        }
        return Math.max(1, (int) Math.ceil(baseTicks * (1.0 - reduction)));
    }

    @Override
    public void appendHoverText(ItemStack pStack, TooltipContext pContext, List<Component> pTooltipComponents, TooltipFlag pTooltipFlag) {
        pTooltipComponents.add(Component.translatable(DESCRIPTION_KEY, Math.round(this.timeReduction * 100.0F)).withStyle(ChatFormatting.GRAY));
        super.appendHoverText(pStack, pContext, pTooltipComponents, pTooltipFlag);
    }
}
