package dev.meder.omf.gui;

import dev.meder.omf.config.OmfConfig;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.function.IntConsumer;

public class OmfConfigScreen extends Screen {

    private final Screen parent;

    public OmfConfigScreen(Screen parent) {
        super(Component.translatable("omf.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        OmfConfig cfg = OmfConfig.get();
        int w = 240;
        int x = this.width / 2 - w / 2;
        int y = this.height / 4 - 8;

        Button titleLabel = Button.builder(this.title, b -> { }).bounds(x, 12, w, 20).build();
        titleLabel.active = false;
        this.addRenderableWidget(titleLabel);

        this.addRenderableWidget(new OmfSlider(x, y, w, 20, "omf.hand_main", 25, 200, cfg.handScaleMain,
                v -> cfg.handScaleMain = v));
        this.addRenderableWidget(new OmfSlider(x, y + 24, w, 20, "omf.hand_off", 25, 200, cfg.handScaleOff,
                v -> cfg.handScaleOff = v));
        this.addRenderableWidget(new OmfSlider(x, y + 48, w, 20, "omf.fire_height", -60, 20, cfg.fireOffset,
                v -> cfg.fireOffset = v));

        this.addRenderableWidget(Button.builder(Component.translatable("omf.reset"), b -> {
            OmfConfig.get().resetToDefaults();
            this.rebuildWidgets();
        }).bounds(x, y + 84, w / 2 - 2, 20).build());

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose())
                .bounds(x + w / 2 + 2, y + 84, w / 2 - 2, 20).build());
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }

    @Override
    public void removed() {
        OmfConfig.get().clamp();
        OmfConfig.save();
    }

    private static class OmfSlider extends AbstractSliderButton {

        private final String key;
        private final int min;
        private final int max;
        private final IntConsumer setter;

        OmfSlider(int x, int y, int width, int height, String key, int min, int max, int current, IntConsumer setter) {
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

}
