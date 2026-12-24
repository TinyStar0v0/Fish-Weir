package com.tinystar.fishweir.common.items;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Upgrade item for the fishtrap upgrade slot (slot 10).
 * When the bait slot is empty, tiers give a 7% / 9% / 12% chance to roll the vanilla
 * fishing treasure table instead of the junk table.
 */
public class LuckUpgradeItem extends Item {
    private static final String DESCRIPTION_KEY = "item.fishweir.luck_upgrade.desc";

    private final double treasureChance;

    public LuckUpgradeItem(double treasureChance, Properties pProperties) {
        super(pProperties);
        this.treasureChance = treasureChance;
    }

    public double treasureChance() {
        return this.treasureChance;
    }

    /** Treasure chance provided by the given upgrade stack, or 0 when it is not a luck upgrade. */
    public static double chanceOf(ItemStack stack) {
        return stack.getItem() instanceof LuckUpgradeItem item ? item.treasureChance() : 0.0;
    }

    /** Rolls the luck upgrade chance; always false without a luck upgrade. */
    public static boolean rollTreasure(ItemStack upgradeStack, float roll) {
        double chance = chanceOf(upgradeStack);
        return chance > 0.0 && roll < chance;
    }

    @Override
    public void appendHoverText(ItemStack pStack, TooltipContext pContext, List<Component> pTooltipComponents, TooltipFlag pTooltipFlag) {
        pTooltipComponents.add(Component.translatable(DESCRIPTION_KEY, Math.round(this.treasureChance * 100.0F)).withStyle(ChatFormatting.GRAY));
        super.appendHoverText(pStack, pContext, pTooltipComponents, pTooltipFlag);
    }
}
