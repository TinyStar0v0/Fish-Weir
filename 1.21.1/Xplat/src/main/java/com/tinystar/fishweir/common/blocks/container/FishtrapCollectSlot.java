package com.tinystar.fishweir.common.blocks.container;

import com.tinystar.fishweir.FishWeir;
import com.tinystar.fishweir.common.blocks.FishtrapBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class FishtrapCollectSlot extends Slot {

    public FishtrapCollectSlot(Container container, int slot, int x, int y) {
        super(container, slot, x, y);
    }

    /**
     * The container decides: the sturdy fishtrap always allows full stacks (it only
     * has one output row), the base fishtrap follows the config flag.
     */
    @Override
    public int getMaxStackSize(ItemStack stack) {
        boolean fullStack = this.container instanceof FishtrapBlockEntity fishtrap
                ? fishtrap.allowsFullStackCatch()
                : FishWeir.CONFIG.fullStackCatch();
        return fullStack ? stack.getMaxStackSize() : 1;
    }
}
