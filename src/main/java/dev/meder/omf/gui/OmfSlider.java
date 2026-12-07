package dev.meder.omf.gui;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.function.IntConsumer;

/** Integer slider with a translated label, e.g. "Volume: 100%". */
public class OmfSlider extends AbstractSliderButton {

    private final String key;
    private final int min;
    private final int max;
    private final IntConsumer setter;

    public OmfSlider(int x, int y, int width, int height, String key, int min, int max, int current, IntConsumer setter) {
        super(x, y, width, height, Component.empty(), (double) (current - min) / (double) (max - min));
        this.key = key;
        this.min = min;
        this.max = max;
        this.setter = setter;
        this.updateMessage();
    }

    private int currentValue() {
        return this.min + (int) Math.round(this.value * (this.max - this.min));
    }

    @Override
    protected void updateMessage() {
        if (this.key == null) return;
        this.setMessage(Component.translatable(this.key, this.currentValue()));
    }

    @Override
    protected void applyValue() {
        this.setter.accept(this.currentValue());
    }

}
