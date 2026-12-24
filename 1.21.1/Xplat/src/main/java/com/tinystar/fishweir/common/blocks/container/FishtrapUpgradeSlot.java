package com.tinystar.fishweir.common.blocks.container;

import com.tinystar.fishweir.common.tags.FTItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Upgrade slot of the fishtrap (slot 10). Only items in {@link FTItemTags#WEIR_UPGRADES}
 * may be placed here; the tag is intentionally empty until upgrade items are implemented,
 * so the slot is inert for now. It is never a catch/output slot and is protected from
 * hoppers and quick-move via the slot rules and {@code FishtrapBlockEntity} guards.
 */
public class FishtrapUpgradeSlot extends Slot {

    public FishtrapUpgradeSlot(Container container, int slot, int x, int y) {
        super(container, slot, x, y);
    }

    @Override
    public boolean mayPlace(ItemStack pStack) {
        return pStack.is(FTItemTags.WEIR_UPGRADES);
    }

    @Override
    public int getMaxStackSize(ItemStack pStack) {
        return 1;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }
}
