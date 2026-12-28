package br.injogavel;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;

/** Count-aware 14-slot fabrication interface using the MCP 1.16.5 screen hooks. */
public final class FabricatorScreen extends ContainerScreen<FabricatorMenu> {
    public FabricatorScreen(FabricatorMenu menu, PlayerInventory inventory, ITextComponent title) {
        super(menu, inventory, title);
        this.xSize = 238;
        this.ySize = 224;
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(MatrixStack stack, float partialTicks, int mouseX, int mouseY) {
        int left = (width - xSize) / 2;
        int top = (height - ySize) / 2;
        fill(stack, left, top, left + xSize, top + ySize, 0xFF171B22);
        fill(stack, left + 4, top + 4, left + xSize - 4, top + 112, 0xFF252D38);
        fill(stack, left + 184, top + 45, left + 232, top + 94, 0xFF10141B);
        fill(stack, left + 4, top + 122, left + xSize - 4, top + 218, 0xFF202833);
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                if (row * 4 + col >= FabricatorMenu.INPUT_SLOTS) continue;
                int x = left + 7 + col * 18;
                int y = top + 17 + row * 18;
                fill(stack, x, y, x + 18, y + 18, 0xFF606B7B);
                fill(stack, x + 1, y + 1, x + 17, y + 17, 0xFF151B23);
            }
        }
        fill(stack, left + 190, top + 52, left + 226, top + 88, 0xFF596B78);
        fill(stack, left + 191, top + 53, left + 225, top + 87, 0xFF151B23);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(MatrixStack stack, int mouseX, int mouseY) {
        font.drawString(stack, "FABRICATOR TIER " + container.getTier(), 8, 6, 0xE8EDF5);
        font.drawString(stack, "14 entradas", 8, 96, 0xAAB8C9);
        font.drawString(stack, "SAÍDA", 190, 38, 0xE8EDF5);
        font.drawString(stack, "Inventário", 8, 120, 0xE8EDF5);
    }
}
