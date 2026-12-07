package dev.meder.omf.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;

/** Draws the 20x20 pixel icon on top of a button, pixel by pixel (no texture needed). */
public class IconRenderable implements Renderable {

    private final AbstractWidget host;
    private final int x;
    private final int y;

    public IconRenderable(AbstractWidget host, int x, int y) {
        this.host = host;
        this.x = x;
        this.y = y;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int[] px = this.host.isHoveredOrFocused() ? IconData.HOVER : IconData.NORMAL;
        for (int row = 0; row < IconData.SIZE; row++) {
            int col = 0;
            while (col < IconData.SIZE) {
                int color = px[row * IconData.SIZE + col];
                if (color == 0) {
                    col++;
                    continue;
                }
                int start = col;
                while (col < IconData.SIZE && px[row * IconData.SIZE + col] == color) {
                    col++;
                }
                graphics.fill(this.x + start, this.y + row, this.x + col, this.y + row + 1, color);
            }
        }
    }

}
