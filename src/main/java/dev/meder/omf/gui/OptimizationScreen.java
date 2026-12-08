package dev.meder.omf.gui;

import dev.meder.omf.config.OmfConfig;
import dev.meder.omf.opt.FpsPreset;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class OptimizationScreen extends Screen {

    private final Screen parent;

    public OptimizationScreen(Screen parent) {
        super(Component.translatable("omf.opt_title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        OmfConfig cfg = OmfConfig.get();
        int w = 260;
        int x = this.width / 2 - w / 2;
        int y = 34;

        Button titleLabel = Button.builder(this.title, b -> { }).bounds(x, 6, w, 20).build();
        titleLabel.active = false;
        this.addRenderableWidget(titleLabel);

        this.addRenderableWidget(new OmfSlider(x, y, w, 20, "omf.opt_particles", 0, 64, cfg.particleDistance,
                v -> cfg.particleDistance = v));
        this.addRenderableWidget(new OmfSlider(x, y + 22, w, 20, "omf.opt_entities", 0, 128, cfg.entityDistance,
                v -> cfg.entityDistance = v));
        this.addRenderableWidget(new OmfSlider(x, y + 44, w, 20, "omf.opt_fps", 0, 60, cfg.backgroundFps,
                v -> cfg.backgroundFps = v));

        this.addRenderableWidget(Button.builder(Component.translatable("omf.opt_preset"), b -> {
                    FpsPreset.apply();
                    b.setMessage(Component.translatable("omf.opt_preset_done"));
                })
                .bounds(x, y + 76, w, 20)
                .tooltip(Tooltip.create(Component.translatable("omf.opt_preset_tip")))
                .build());

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose())
                .bounds(this.width / 2 - 50, this.height - 28, 100, 20).build());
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

}
