package dev.meder.omf.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;
import java.util.function.BooleanSupplier;

/** Draws the content of a square tile (effect name, "none" symbol or "+") on top of a button. */
public class TileRenderable implements Renderable {

    public enum Kind { EFFECT, NONE, PLUS }

    private static final int WHITE = 0xFFFFFFFF;
    private static final int GREEN = 0xFF55FF55;
    private static final int GRAY = 0xFFAAAAAA;

    private final AbstractWidget host;
    private final Font font;
    private final Kind kind;
    private final Component label;
    private final BooleanSupplier active;

    public TileRenderable(AbstractWidget host, Font font, Kind kind, Component label, BooleanSupplier active) {
        this.host = host;
        this.font = font;
        this.kind = kind;
        this.label = label;
        this.active = active;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = this.host.getX();
        int y = this.host.getY();
        int w = this.host.getWidth();
        int h = this.host.getHeight();
        boolean on = this.active != null && this.active.getAsBoolean();

        if (on) {
            g.fill(x, y, x + w, y + 2, GREEN);
            g.fill(x, y + h - 2, x + w, y + h, GREEN);
            g.fill(x, y, x + 2, y + h, GREEN);
            g.fill(x + w - 2, y, x + w, y + h, GREEN);
        }

        int cx = x + w / 2;
        int cy = y + h / 2;
        switch (this.kind) {
            case EFFECT -> {
                List<FormattedCharSequence> lines = this.font.split(this.label, w - 8);
                int count = Math.min(lines.size(), 4);
                int startY = y + (h - count * 10) / 2 + 1;
                for (int i = 0; i < count; i++) {
                    FormattedCharSequence line = lines.get(i);
                    g.drawString(this.font, line, cx - this.font.width(line) / 2, startY + i * 10, on ? GREEN : GRAY);
                }
            }
            case NONE -> {
                double r = Math.min(w, h) * 0.28;
                for (int i = 0; i < 96; i++) {
                    double a = Math.PI * 2.0 * i / 96.0;
                    int px = cx + (int) Math.round(Math.cos(a) * r);
                    int py = cy + (int) Math.round(Math.sin(a) * r);
                    g.fill(px - 1, py - 1, px + 1, py + 1, WHITE);
                }
                int steps = (int) Math.round(r * 2.4);
                for (int i = 0; i <= steps; i++) {
                    double t = (double) i / steps;
                    int px = cx + (int) Math.round((0.75 - 1.5 * t) * r);
                    int py = cy + (int) Math.round((-0.75 + 1.5 * t) * r);
                    g.fill(px - 1, py - 1, px + 1, py + 1, WHITE);
                }
            }
            case PLUS -> {
                int arm = Math.min(w, h) / 4;
                g.fill(cx - arm, cy - 1, cx + arm, cy + 1, WHITE);
                g.fill(cx - 1, cy - arm, cx + 1, cy + arm, WHITE);
            }
        }
    }

}
