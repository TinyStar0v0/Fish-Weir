package com.tinystar.fishweir.client.screen;

import com.tinystar.fishweir.FishWeir;
import com.tinystar.fishweir.common.blocks.container.FishtrapMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class FishtrapScreen extends AbstractContainerScreen<FishtrapMenu> {
    private static final ResourceLocation FISHTRAP_LOCATION = FishWeir.modPrefix("textures/gui/fishtrap.png");
    /**
     * Vanilla chest UI texture; the 18x18 region at (7, 17) is the standard slot cell
     * (16x16 + 1px border) used by the player inventory. Drawn pixel-perfect, so the
     * upgrade slot matches every other slot without adding mod texture assets.
     * Note: "minecraft:container/slot" only exists as a standalone sprite from 1.21.2+,
     * so on 1.21.1 the cell is blitted from an existing vanilla container texture instead.
     */
    private static final ResourceLocation VANILLA_SLOT_CELL_LOCATION = ResourceLocation.withDefaultNamespace("textures/gui/container/generic_54.png");

    public FishtrapScreen(FishtrapMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = this.imageHeight - 95;
    }

    @Override
    public void render(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        this.renderBackground(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
        this.renderTooltip(pGuiGraphics, pMouseX, pMouseY);
    }

    @Override
    protected void renderBg(GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        pGuiGraphics.blit(FISHTRAP_LOCATION, i, j, 0, 0, this.imageWidth, this.imageHeight);
        pGuiGraphics.blit(VANILLA_SLOT_CELL_LOCATION, i + FishtrapMenu.UPGRADE_SLOT_X - 1, j + FishtrapMenu.UPGRADE_SLOT_Y - 1, 7, 17, 18, 18);
    }
}