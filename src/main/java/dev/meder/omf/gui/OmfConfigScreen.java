package dev.meder.omf.gui;

import dev.meder.omf.config.OmfConfig;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class OmfConfigScreen extends Screen {

    private final Screen parent;

    public OmfConfigScreen(Screen parent) {
        super(Component.translatable("omf.title"));
        this.parent = parent;
    }

    private static Component onOff(String key, boolean value) {
        return Component.translatable(key, Component.translatable(value ? "omf.on" : "omf.off"));
    }

    private static Component heartsLabel(int mode) {
        return Component.translatable("omf.hearts", Component.translatable("omf.hearts.mode." + mode));
    }

    @Override
    protected void init() {
        OmfConfig cfg = OmfConfig.get();
        int w = 260;
        int x = this.width / 2 - w / 2;
        int y = 34;
        int half = w / 2 - 2;
        int right = x + w / 2 + 2;

        Button titleLabel = Button.builder(this.title, b -> { }).bounds(x, 6, w, 20).build();
        titleLabel.active = false;
        this.addRenderableWidget(titleLabel);

        this.addRenderableWidget(new OmfSlider(x, y, w, 20, "omf.hand_main", 25, 200, cfg.handScaleMain,
                v -> cfg.handScaleMain = v));
        this.addRenderableWidget(new OmfSlider(x, y + 22, w, 20, "omf.hand_off", 25, 200, cfg.handScaleOff,
                v -> cfg.handScaleOff = v));
        this.addRenderableWidget(new OmfSlider(x, y + 44, w, 20, "omf.fire_height", -60, 20, cfg.fireOffset,
                v -> cfg.fireOffset = v));
        this.addRenderableWidget(new OmfSlider(x, y + 66, w, 20, "omf.particles", 25, 500, cfg.particleMultiplier,
                v -> cfg.particleMultiplier = v));

        this.addRenderableWidget(Button.builder(onOff("omf.kill_enabled", cfg.killEffectEnabled), b -> {
            cfg.killEffectEnabled = !cfg.killEffectEnabled;
            b.setMessage(onOff("omf.kill_enabled", cfg.killEffectEnabled));
        }).bounds(x, y + 96, half, 20).build());

        this.addRenderableWidget(Button.builder(onOff("omf.kill_mobs", cfg.killEffectMobs), b -> {
            cfg.killEffectMobs = !cfg.killEffectMobs;
            b.setMessage(onOff("omf.kill_mobs", cfg.killEffectMobs));
        }).bounds(right, y + 96, half, 20).build());

        this.addRenderableWidget(Button.builder(onOff("omf.kill_random", cfg.killEffectRandom), b -> {
            cfg.killEffectRandom = !cfg.killEffectRandom;
            b.setMessage(onOff("omf.kill_random", cfg.killEffectRandom));
        }).bounds(x, y + 118, half, 20).build());

        this.addRenderableWidget(Button.builder(Component.translatable("omf.effects_list"),
                b -> this.minecraft.setScreen(new KillEffectsScreen(this)))
                .bounds(right, y + 118, half, 20).build());

        this.addRenderableWidget(Button.builder(Component.translatable("omf.sound_button"),
                b -> this.minecraft.setScreen(new KillSoundScreen(this)))
                .bounds(x, y + 140, half, 20).build());

        this.addRenderableWidget(Button.builder(heartsLabel(cfg.heartsMode), b -> {
            cfg.heartsMode = (cfg.heartsMode + 1) % 4;
            b.setMessage(heartsLabel(cfg.heartsMode));
        }).bounds(right, y + 140, half, 20).build());

        this.addRenderableWidget(Button.builder(Component.translatable("omf.opt_button"),
                b -> this.minecraft.setScreen(new OptimizationScreen(this)))
                .bounds(x, y + 162, w, 20).build());

        this.addRenderableWidget(Button.builder(Component.translatable("omf.reset"), b -> {
            OmfConfig.get().resetToDefaults();
            this.rebuildWidgets();
        }).bounds(x, y + 192, half, 20).build());

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> {
            if (OmfConfig.get().heartsMode == 3) {
                this.minecraft.setScreen(new HeartsScreen(this.parent, Component.translatable("omf.smart_hearts")));
            } else {
                this.onClose();
            }
        }).bounds(right, y + 192, half, 20).build());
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
