package com.tinystar.fishweir.common.blocks.container;

import com.tinystar.fishweir.common.blocks.FishtrapBlockEntity;
import com.tinystar.fishweir.common.registry.FTRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class FishtrapMenu extends AbstractContainerMenu {
    public final Container container;
    protected final ContainerLevelAccess access;
    /** GUI position of the upgrade slot, one cell right of the bait slot (81, 15). */
    public static final int UPGRADE_SLOT_X = 99;
    public static final int UPGRADE_SLOT_Y = 15;

    public FishtrapMenu(int windowId, Inventory playerInventory, FriendlyByteBuf data) {
        this(windowId, playerInventory, ContainerLevelAccess.NULL, new SimpleContainer(FishtrapBlockEntity.CONTAINER_SIZE));
    }

    public FishtrapMenu(int pContainerId, Inventory pPlayerInventory, final ContainerLevelAccess pAccess, Container container) {
        this(FTRegistries.FISHTRAP_MENU.get(), pContainerId, pPlayerInventory, pAccess, container);
    }

    /**
     * Constructs the shared fishtrap layout with an explicit menu type; the sturdy
     * fish weir reuses this layout (11 slots: bait, one catch row, upgrade).
     */
    protected FishtrapMenu(MenuType<?> menuType, int pContainerId, Inventory pPlayerInventory, final ContainerLevelAccess pAccess, Container container) {
        super(menuType, pContainerId);
        this.container = container;
        this.access = pAccess;
        checkContainerSize(container, container.getContainerSize());
        addFishtrapSlots(pPlayerInventory);
    }

    /** Adds bait + upgrade + one catch row + player inventory (base fishtrap layout). */
    protected final void addFishtrapSlots(Inventory pPlayerInventory) {
        this.addSlot(new FishtrapBaitSlot(container, FishtrapBlockEntity.BAIT_SLOT, 81, 15));
        // Menu index 1: container index 10 (upgrade slot); menu indices 0..containerSize always map 1:1 to container indices.
        this.addSlot(new FishtrapUpgradeSlot(container, FishtrapBlockEntity.UPGRADE_SLOT, UPGRADE_SLOT_X, UPGRADE_SLOT_Y));

        for(int i1 = 0; i1 < 9; ++i1) {
            this.addSlot(new FishtrapCollectSlot(container, i1 + 1, 8 + i1 * 18, 48));
        }

        for(int l = 0; l < 3; ++l) {
            for(int k = 0; k < 9; ++k) {
                this.addSlot(new Slot(pPlayerInventory, k + l * 9 + 9, 8 + k * 18, l * 18 + 84));
            }
        }

        for(int i1 = 0; i1 < 9; ++i1) {
            this.addSlot(new Slot(pPlayerInventory, i1, 8 + i1 * 18, 142));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player pPlayer, int pIndex) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(pIndex);
        if (slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();
            itemstack = itemstack1.copy();
            if (pIndex < this.container.getContainerSize()) {
                if (!this.moveItemStackTo(itemstack1, this.container.getContainerSize(), this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(itemstack1, 0, this.container.getContainerSize(), false)) {
                return ItemStack.EMPTY;
            }

            if (itemstack1.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return itemstack;
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        // The sturdy fish weir shares this menu, so either block may back it.
        return stillValid(this.access, pPlayer, FTRegistries.FISHTRAP_BLOCK.get())
                || stillValid(this.access, pPlayer, FTRegistries.STURDY_FISHTRAP_BLOCK.get());
    }
}
