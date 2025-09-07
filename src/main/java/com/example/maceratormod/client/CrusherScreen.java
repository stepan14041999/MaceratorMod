package com.example.maceratormod.client;

import com.example.maceratormod.MaceratorMod;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class CrusherScreen extends AbstractContainerScreen<CrusherMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(MaceratorMod.MODID, "textures/gui/container/crusher.png");
    private static final ResourceLocation JEI_HANDLER_TEXTURE = ResourceLocation.fromNamespaceAndPath(MaceratorMod.MODID, "textures/gui/jei_handler.png");

    public CrusherScreen(CrusherMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);

        this.titleLabelX = 27;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        guiGraphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);

        guiGraphics.blit(JEI_HANDLER_TEXTURE, x + 75, y + 35, 223, 128, 16, 16);

        // Render progress arrow
        if (menu.isCrafting()) {
            int progress = menu.getScaledProgress();
            guiGraphics.blit(JEI_HANDLER_TEXTURE, x + 75, y + 35, 239, 128, progress, 16);
        }

        // Render energy bar
        // First render the dark red background (empty energy)
        guiGraphics.blit(JEI_HANDLER_TEXTURE, x + 9, y + 8, 0, 144, 14, 42);
        
        // Then render the light red fill (full energy) based on current energy level
        int energyStored = menu.getScaledEnergy();
        if (energyStored > 0) {
            guiGraphics.blit(JEI_HANDLER_TEXTURE, x + 9, y + 50 - energyStored, 16, 186 - energyStored, 14, energyStored);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0x404040, false);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0x404040, false);

        // Render energy tooltip
        if (mouseX >= this.leftPos + 9 && mouseX <= this.leftPos + 23 &&
                mouseY >= this.topPos + 8 && mouseY <= this.topPos + 50) {
            Component energyText = Component.literal(menu.getEnergyStored() + " / " + menu.getMaxEnergy() + " FE");
            guiGraphics.renderTooltip(this.font, energyText, mouseX - this.leftPos, mouseY - this.topPos);
        }
    }
}